"""Independent Python/NumPy reproduction of V0.4 metrics and exact-seed controls."""
import math,json
from pathlib import Path
import numpy as np
root=Path(__file__).resolve().parents[1]
class JavaRandom:
    def __init__(self,seed):self.s=(seed^0x5DEECE66D)&((1<<48)-1)
    def bits(self,n):self.s=(self.s*0x5DEECE66D+11)&((1<<48)-1);return self.s>>(48-n)
    def bounded(self,b):
        if b&(b-1)==0:return b*self.bits(31)>>31
        while True:
            x=self.bits(31);v=x%b
            if x-v+b-1<1<<31:return v
def close(a,b,tol=1e-8):
    assert math.isclose(a,b,abs_tol=tol,rel_tol=0),(a,b)
def entropy(count):
    p=np.asarray(count,dtype=float);p=p[p>0]
    if not len(p):return 0.
    p/=p.sum();return float(-np.sum(p*np.log2(p)))
def transitions(states):
    out=np.zeros((4,4),dtype=np.int64)
    np.add.at(out,(states[:-1],states[1:]),1)
    return out
def conditional(matrix):
    rows=matrix.sum(axis=1);total=rows.sum()
    return sum(int(rows[i])/total*entropy(matrix[i]) for i in range(4) if rows[i])
for stem in ("bol-frappe","bol-continu"):
    d=json.loads((root/f"reports/{stem}.json").read_text())
    old=json.loads((root/f"reports/baseline-v0.3.0/{stem}.json").read_text())
    for k in old:
        if k not in ("schemaVersion","engineVersion","osciStatus"):assert d[k]==old[k],f"regression {stem} {k}"
    p=d["perceptionInfo"];c=p["config"]
    scale=next(s for s in d["advanced"]["multiResolution"]["scales"] if s["fftSize"]==d["config"]["fftSize"])
    binw=scale["binWidthHz"];peaks=[(x["estimatedHz"],x["localPowerFraction"]) for x in scale["candidates"] if x["localPowerFraction"]>0]
    total=sum(w for _,w in peaks);freq=[f for f,_ in peaks]
    best=-1;best_grid=0;best_matches=[]
    for seed,_ in peaks:
        for n in range(1,c["maxHarmonic"]+1):
            grid=seed/n
            if not c["minimumGridHz"]<=grid<=c["maximumGridHz"]:continue
            groups={}
            for f,w in peaks:
                h=math.floor(f/grid+.5)
                if not 1<=h<=c["maxHarmonic"]:continue
                ideal=h*grid;err=1200*math.log2(f/ideal)
                tol=min(grid/4,max(binw,ideal*(2**(c["harmonicToleranceCents"]/1200)-1)))
                if abs(f-ideal)<=tol:
                    if h not in groups or (w,-abs(err))>(groups[h][1],-abs(groups[h][2])):groups[h]=(f,w,err)
            if len(groups)<2:continue
            power=sum(v[1] for v in groups.values())
            if power>best+1e-12 or abs(power-best)<=1e-12 and (len(groups)>len(best_matches) or len(groups)==len(best_matches) and grid>best_grid):
                best,best_grid,best_matches=power,grid,sorted(groups.items())
    h=p["harmonicity"];close(h["candidateCoverage"],total);close(h["gridHz"],best_grid);close(h["fractionOfCandidatePowerMatched"],best/total)
    close(h["fractionOfTotalPowerMatched"],best);assert h["matchedCount"]==len(best_matches)
    strongest=max(peaks,key=lambda x:x[1]);secondary=best-sum(w for _,(f,w,_) in best_matches if (f,w)==strongest)
    close(h["fractionOfOtherCandidatePowerMatched"],secondary/(total-strongest[1]))
    for stored,(n,(f,w,e)) in zip(h["matches"],best_matches):
        assert stored["harmonic"]==n;close(stored["frequencyHz"],f);close(stored["errorCents"],e);close(stored["powerFraction"],w)
    a,b=3.5,5.75;xmax=math.log(b/a)/(b-a);norm=math.exp(-a*xmax)-math.exp(-b*xmax)
    pair_values=[];beats=[]
    for i,(f,power) in enumerate(peaks):
        for g,q in peaks[i+1:]:
            delta=abs(f-g);x=.24*delta/(.0207*min(f,g)+18.96);weight=math.sqrt(power*q)
            k=(math.exp(-a*x)-math.exp(-b*x))/norm;pair_values.append((k,weight))
            if 2*binw<=delta<=c["beatMaxHz"]:beats.append(delta)
    r=p["roughness"];close(r["normalizedWeightedKernel"],sum(k*w for k,w in pair_values)/sum(w for _,w in pair_values))
    close(r["amplitudePairWeight"],sum(w for _,w in pair_values));assert r["pairCount"]==len(pair_values)
    assert len(beats)==len(p["beatingCandidates"])
    for delta,stored in zip(beats,p["beatingCandidates"]):close(delta,stored["differenceHz"])
    centroid=sum(f*w for f,w in peaks)/total;spread=math.sqrt(sum((f-centroid)**2*w for f,w in peaks)/total)
    close(p["balance"]["centroidHz"],centroid);close(p["balance"]["spreadHz"],spread);close(p["balance"]["coverage"],total)
    info=p["information"];t=d["advanced"]["temporal"];n=d["frames"]//t["blockFrames"]
    rms=np.array([f["rms"] for f in t["frames"][:n]])
    db=20*np.log10(np.maximum(rms,np.finfo(float).tiny)/max(rms));states=np.digitize(db,[c["lowDb"],c["mediumDb"],c["highDb"]])
    assert states.tolist()==info["states"];counts=np.bincount(states,minlength=4)
    assert counts.tolist()==info["graph"]["visitCounts"];close(entropy(counts),info["marginal"]["bits"])
    mat=transitions(states);assert mat.tolist()==info["graph"]["transitions"]
    close(conditional(mat),info["markov"]["conditionalEntropyBits"]);close(np.trace(mat)/mat.sum(),info["markov"]["selfTransitionFraction"])
    for i in range(4):
        for j in range(4):
            expected=mat[i,j]/mat[i].sum() if mat[i].sum() else None
            if expected is None:assert info["markov"]["probabilities"][i][j] is None
            else:close(expected,info["markov"]["probabilities"][i][j])
    reachable=(mat>0)|np.eye(4,dtype=bool)
    for k in range(4):reachable|=reachable[:,k,None]&reachable[None,k,:]
    visited=np.flatnonzero(counts)
    scc={tuple(j for j in visited if reachable[i,j] and reachable[j,i]) for i in visited}
    assert info["graph"]["stronglyConnectedComponents"]==len(scc)
    assert info["graph"]["directedEdges"]==int(np.count_nonzero(mat))
    controls=[];rng=JavaRandom(c["shuffleSeed"])
    for _ in range(c["shuffleTrials"]):
        v=states.copy()
        for i in range(len(v)-1,0,-1):
            j=rng.bounded(i+1);v[i],v[j]=v[j],v[i]
        controls.append(conditional(transitions(v)))
    controls.sort();cc=info["controls"];n=len(controls)
    close(sum(controls)/n,cc["meanConditionalBits"]);close(controls[math.floor((n-1)*.05)],cc["q05"]);close(controls[math.floor((n-1)*.95)],cc["q95"])
    close((1+sum(x<=conditional(mat)+1e-10 for x in controls))/(n+1),cc["lowerTailFraction"])
    print(f"PASS {stem}: legacy V0.3 identical, grid {best_grid:.6f} Hz, roughness {r['normalizedWeightedKernel']:.6f}, entropy {entropy(counts):.6f}, conditional {conditional(mat):.6f}, {n} exact-seed shuffles")
