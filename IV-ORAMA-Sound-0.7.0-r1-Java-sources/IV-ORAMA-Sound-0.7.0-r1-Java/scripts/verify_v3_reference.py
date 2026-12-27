"""Independent Python reference for V0.3: reproduce Java Random's specified 48-bit LCG."""
from pathlib import Path
import math
import json
from statistics import mean
from bisect import bisect_left

ROOT=Path(__file__).resolve().parents[1]
class JavaRandom:
    MASK=(1<<48)-1
    MULT=0x5DEECE66D
    def __init__(self,seed):
        self.state=(seed^self.MULT)&self.MASK
    def bits(self,n):
        self.state=(self.state*self.MULT+11)&self.MASK
        return self.state>>(48-n)
    def double(self):
        return ((self.bits(26)<<27)+self.bits(27))/(1<<53)
    def bounded(self,bound):
        if bound&(bound-1)==0:
            return (bound*self.bits(31))>>31
        while True:
            x=self.bits(31);v=x%bound
            if x-v+bound-1 < (1<<31):return v

def close(got,want,tol=1e-9):
    assert math.isclose(got,want,rel_tol=0,abs_tol=tol),(got,want)
def stats(a,observed,smaller):
    a=sorted(a);n=len(a)
    k=sum(v<=observed+1e-10 if smaller else v>=observed-1e-10 for v in a)
    return dict(validTrials=n,mean=mean(a),q05=a[math.floor((n-1)*.05)],q95=a[math.floor((n-1)*.95)],tailFraction=(k+1)/(n+1))
def check_stats(a,b):
    for k in a:close(a[k],b[k])
def mirror(v):
    pairs=list(zip(v,v[::-1]))[:len(v)//2]
    denom=sum(a+b for a,b in pairs)
    return None if denom==0 else max(0,min(1,1-sum(abs(a-b) for a,b in pairs)/denom))
def fibonacci(n):
    a,b=0,1
    for _ in range(n):a,b=b,a+b
    return a
def prime(n):
    return n>=2 and all(n%d for d in range(2,math.isqrt(n)+1))
def cents(r):return 1200*math.log2(r)

for stem in ("bol-frappe","bol-continu"):
    d=json.loads((ROOT/f"reports/{stem}.json").read_text())
    old=json.loads((ROOT/f"reports/baseline-v0.2.0/{stem}.json").read_text())
    legacy={k:v for k,v in old.items() if k not in ("schemaVersion","engineVersion","osciStatus")}
    assert all(d[k]==v for k,v in legacy.items()),"changed V0.2 result"
    p=d["pattern"];cfg=p["config"]
    phi=(1+math.sqrt(5))/2
    primes=[q for q in range(2,cfg["primeBound"]+1) if prime(q)]
    refs={
        "GOLDEN_RATIO":[phi],
        "FIBONACCI_CONSECUTIVE":sorted(set(fibonacci(n+1)/fibonacci(n) for n in range(2,cfg["fibonacciMaxIndex"]+1))),
        "DISTINCT_PRIME_RATIOS":sorted({a/b for b in primes for a in primes if b<a<=2*b})
    }
    observed=[r["ratioWithinOctave"] for r in d["advanced"]["peakRelations"]["relations"]]
    for study in p["ratioComparison"]["studies"]:
        model=study["model"];r=refs[model]
        assert study["referenceCount"]==len(r) and len(study["references"])==len(r)
        for actual,expected in zip(study["references"],r):close(actual,expected,1e-14)
        rc=[cents(x) for x in r]
        def nearest(x):
            k=min(range(len(rc)),key=lambda i:(abs(x-rc[i]),i))
            return r[k],abs(x-rc[k])
        errors=[]
        for ratio,hit in zip(observed,study["hits"]):
            ref,err=nearest(cents(ratio));close(ref,hit["nearestReference"]);close(err,hit["absoluteErrorCents"]);errors.append(err)
        obs=mean(errors);close(obs,study["meanErrorCents"])
        rng=JavaRandom(cfg["controlSeed"])
        controls=[mean(nearest(1200*rng.double())[1] for _ in observed) for _ in range(cfg["controlTrials"])]
        check_stats(stats(controls,obs,True),study["controls"])
        print(f"PASS {stem} {model}: {len(r)} references, observed={obs:.6f} cents, {len(controls)} exact-seed controls")
    t=d["advanced"]["temporal"];n=d["frames"]//t["blockFrames"]
    blocks=[f["rms"] for f in t["frames"][:n]]
    obs=mirror(blocks);s=p["temporalSymmetry"];close(obs,s["score"])
    close(1-min(blocks)/max(blocks),s["contrast"])
    rng=JavaRandom(cfg["controlSeed"]^0x5DEECE66D);controls=[]
    for _ in range(cfg["controlTrials"]):
        v=blocks.copy()
        for i in range(len(v)-1,0,-1):
            j=rng.bounded(i+1);v[i],v[j]=v[j],v[i]
        value=mirror(v)
        if value is not None:controls.append(value)
    check_stats(stats(controls,obs,False),s["controls"])
    z=p["zetaReference"];m=z["terms"];partial=math.fsum(1/n**2 for n in range(1,m+1));close(partial,z["partialSum"],1e-14)
    close(1/(m+1),z["theoreticalTailLower"],1e-14);close(1/m,z["theoreticalTailUpper"],1e-14)
    assert partial+z["theoreticalTailLower"]<=math.pi**2/6<=partial+z["theoreticalTailUpper"]
    print(f"PASS {stem} symmetry={obs:.8f}, {len(controls)} exact-seed shuffles, zeta(2) tail and V0.2 report preserved")
