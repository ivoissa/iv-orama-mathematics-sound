"""Independent Python/NumPy reproduction of dynamics and short-time spectral analysis."""
from pathlib import Path
import math,json,wave
from collections import Counter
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
def close(a,b,tol=1e-8):assert math.isclose(a,b,abs_tol=tol,rel_tol=0),(a,b)
def higuchi(v,kmax):
    v=np.asarray(v,dtype=float);v/=np.max(np.abs(v));n=len(v)
    ks=[];ls=[]
    for k in range(1,min(kmax,(n-1)//4)+1):
        lengths=[]
        for m in range(k):
            sl=v[m::k];count=len(sl)-1
            lengths.append(np.sum(np.abs(np.diff(sl)))*(n-1)/(count*k*k))
        avg=np.mean(lengths)
        if avg>0:ks.append(k);ls.append(avg)
    x=-np.log(ks);y=np.log(ls);slope,intercept=np.polyfit(x,y,1)
    r2=1-np.sum((y-(slope*x+intercept))**2)/np.sum((y-y.mean())**2)
    return slope,r2,ks,ls
def ordinal(v,d,tol):
    scale=max(abs(x) for x in v) or 1
    counts=Counter();ties=0
    for start in range(len(v)-d+1):
        w=v[start:start+d];order=tuple(sorted(range(d),key=lambda j:w[j]))
        if any(abs(w[order[i]]/scale-w[order[i-1]]/scale)<=tol for i in range(1,d)):ties+=1
        else:counts[order]+=1
    valid=sum(counts.values())
    h=-sum((v/valid)*math.log2(v/valid) for v in counts.values())
    return h,h/math.log2(math.factorial(d)),valid,ties
def logistic(r,x,b,n):
    for _ in range(b):x=r*x*(1-x)
    s=0
    for _ in range(n):
        s+=math.log(abs(r*(1-2*x)));x=r*x*(1-x)
    return s/n
def stats(v,observed):
    a=sorted(v);n=len(a)
    return dict(validTrials=n,mean=sum(a)/n,q05=a[math.floor((n-1)*.05)],q95=a[math.floor((n-1)*.95)],lowerTailFraction=(1+sum(x<=observed+1e-10 for x in a))/(n+1))
for stem,kind in (("bol-frappe","Frappe"),("bol-continu","Continu")):
    d=json.loads((root/f"reports/{stem}.json").read_text())
    old=json.loads((root/f"reports/baseline-v0.4.0/{stem}.json").read_text())
    for k in old:
        if k not in ("schemaVersion","engineVersion","osciStatus"):assert old[k]==d[k],f"regression {stem} {k}"
    a=d["dynamics"];c=a["config"];r=a["rmsDynamics"]
    t=d["advanced"]["temporal"];n=d["frames"]//t["blockFrames"]
    rms=[f["rms"] for f in t["frames"][:n]]
    slope,r2,ks,ls=higuchi(rms,c["higuchiMaxScale"])
    close(slope,r["higuchi"]["dimensionEstimate"]);close(r2,r["higuchi"]["rSquared"])
    assert ks==[s["k"] for s in r["higuchi"]["scales"]]
    np.testing.assert_allclose(ls,[s["meanLength"] for s in r["higuchi"]["scales"]],rtol=1e-10,atol=1e-12)
    bits,norm,valid,ties=ordinal(rms,c["ordinalDimension"],c["ordinalTieTolerance"])
    close(bits,r["ordinal"]["bits"]);close(norm,r["ordinal"]["normalized"])
    assert valid==r["ordinal"]["validWindows"] and ties==r["ordinal"]["tiedWindows"]
    x=np.asarray(rms);x=(x-x.min())/(x.max()-x.min());dim=c["recurrenceDimension"];lag=c["recurrenceLag"]
    v=np.stack([x[k*lag:k*lag+len(x)-(dim-1)*lag] for k in range(dim)],axis=1)
    eligible=rec=diag=0
    for offset in range(c["theilerWindow"]+1,len(v)):
        flags=np.sum((v[:-offset]-v[offset:])**2,axis=1)<=c["recurrenceRadius"]**2*dim
        eligible+=len(flags);rec+=int(np.sum(flags))
        runs=np.diff(np.flatnonzero(np.diff(np.r_[False,flags,False])).reshape(-1,2),axis=1).ravel()
        diag+=int(runs[runs>=2].sum())
    rr=r["recurrence"];assert (eligible,rec,diag)==(rr["eligiblePairs"],rr["recurrentPairs"],rr["diagonalLinePoints"])
    close(rec/eligible,rr["recurrenceRate"]);close(diag/rec,rr["diagonalFraction"])
    rng=JavaRandom(c["shuffleSeed"]);hs=[];os=[]
    for _ in range(c["shuffleTrials"]):
        v=rms.copy()
        for i in range(len(v)-1,0,-1):
            j=rng.bounded(i+1);v[i],v[j]=v[j],v[i]
        hs.append(higuchi(v,c["higuchiMaxScale"])[0]);os.append(ordinal(v,c["ordinalDimension"],c["ordinalTieTolerance"])[1])
    for key,vals,obs in (("higuchiShuffled",hs,slope),("ordinalShuffled",os,norm)):
        ref=stats(vals,obs)
        for k in ref:close(ref[k],r[key][k])
    for ref in a["logisticReferences"]:
        close(logistic(ref["parameter"],ref["initialState"],ref["burnIn"],ref["iterations"]),ref["lyapunovEstimate"])
    print(f"PASS {stem}: Higuchi={slope:.6f}, ordinal={norm:.6f}, recurrence={rec/eligible:.6f}, {len(hs)} paired shuffles, logistic references and V0.4 unchanged")
    with wave.open(str(root/f"data/reference/ORAMA-Bol-Tibetain-{kind}-IA.wav"),"rb") as wav:
        rate=wav.getframerate();pcm=np.frombuffer(wav.readframes(wav.getnframes()),dtype="<i2").reshape(-1,wav.getnchannels()).astype(float)/32768
    st=a["stft"];N=st["fftSize"];hop=st["hopSize"]
    win=.5-.5*np.cos(2*np.pi*np.arange(N)/N);powers=[];probs=[]
    for start in range(0,len(pcm)-N+1,hop):
        z=np.fft.rfft(pcm[start:start+N]*win[:,None],axis=0)
        power=(np.abs(z)**2/(N*np.sum(win**2))).mean(axis=1);power[1:-1]*=2;power[0]=0
        total=power.sum();powers.append(total);probs.append(power/total if total else power)
    floor=max(powers)*10**(c["activePowerFloorDb"]/10);active=np.array([p>0 and p>=floor for p in powers])
    assert len(powers)==st["totalFrames"] and int(active.sum())==st["activeFrames"]
    freqs=np.arange(N//2+1)*rate/N;dominants=[];centroids=[];entropies=[];fluxes=[]
    for idx,f in enumerate(st["frames"]):
        close(powers[idx],f["nonDcPower"],1e-10);assert bool(active[idx])==f["active"]
        assert abs(f["startSeconds"]-idx*hop/rate)<1e-12
        if not active[idx]:
            assert f["dominantBin"] is None and f["fluxFromPrevious"] is None
            continue
        p=probs[idx];k=int(np.argmax(p));centroid=float(np.sum(freqs*p));spread=float(np.sqrt(np.sum((freqs-centroid)**2*p)))
        entropy=float(-np.sum(p[p>0]*np.log(p[p>0]))/np.log(N//2))
        assert k==f["dominantBin"];close(freqs[k],f["dominantHz"]);close(centroid,f["centroidHz"],1e-7);close(spread,f["spreadHz"],1e-7);close(entropy,f["entropyNormalized"])
        dominants.append(freqs[k]);centroids.append(centroid);entropies.append(entropy)
        if idx and active[idx-1]:
            flux=float(np.sum(np.abs(p-probs[idx-1]))/2);close(flux,f["fluxFromPrevious"]);fluxes.append(flux)
        else:assert f["fluxFromPrevious"] is None
    close(float(np.mean(dominants)),st["dominantMeanHz"]);close(float(np.std(dominants)),st["dominantStdHz"],1e-7)
    close(float(np.mean(centroids)),st["centroidMeanHz"],1e-7);close(float(np.mean(entropies)),st["meanEntropy"])
    close(float(np.mean(fluxes)),st["meanFlux"]);close(max(fluxes),st["maxFlux"]);assert len(fluxes)==st["fluxPairs"]
    print(f"PASS {stem}: {len(powers)} STFT windows, {active.sum()} active, {len(fluxes)} flux pairs, all active features")
