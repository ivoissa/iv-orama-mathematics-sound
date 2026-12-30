"""Independent reproduction of the hybrid calculation from prior spectral evidence."""
from pathlib import Path
import math,json,hashlib
root=Path(__file__).resolve().parents[1]
def read(path):return json.loads(path.read_text())
def close(a,b):
    if b is None:assert a is None,a
    else:assert a is not None and math.isclose(a,b,abs_tol=1e-10,rel_tol=0),(a,b)
results={}
for stem in ("bol-frappe","bol-continu"):
    d=read(root/f"reports/{stem}.json")
    old=read(root/f"reports/baseline-v0.5.0/{stem}.json")
    assert set(d)-set(old)=={"hybrid"}
    for k in old:
        if k not in ("schemaVersion","engineVersion","osciStatus"):assert old[k]==d[k],f"regression {stem} {k}"
    assert hashlib.sha256((root/"data/reference"/d["source"]).read_bytes()).hexdigest()==d["sha256"]
    assert d["schemaVersion"]==6 and d["osci"] is None
    h=old["perceptionInfo"]["harmonicity"];r=old["perceptionInfo"]["roughness"]
    # Find the exact primary spectrum by its FFT grid independently of the Java adapter.
    candidates=[s for s in old["advanced"]["multiResolution"]["scales"] if s["fftSize"]==old["config"]["fftSize"]]
    assert len(candidates)==1
    scale=candidates[0];powers=[p["localPowerFraction"] for p in scale["candidates"]]
    coverage=min(1.,sum(powers));secondary=max(0.,coverage-max(powers,default=0))
    for variant,threshold in (("",.01),("-sensitivity",.001)):
        x=read(root/f"reports/{stem}{variant}.json") if variant else d
        for k in d:
            if k!="hybrid":assert d[k]==x[k],(variant,k)
        a=x["hybrid"];p=a["profile"]
        assert p=={"harmonicityWeight":.5,"smoothnessWeight":.5,"minimumCandidateCoverage":.8,"minimumSecondaryPower":threshold}
        close(a["input"]["candidateCoverage"],coverage);close(a["input"]["secondaryPower"],secondary)
        assert a["input"]["zeroPadded"]==scale["zeroPadded"]
        hval=h["fractionOfOtherCandidatePowerMatched"];rval=r["normalizedWeightedKernel"]
        gate="NO_FULL_WINDOW" if scale["zeroPadded"] else "LOW_CANDIDATE_COVERAGE" if coverage<.8 else "LOW_SECONDARY_POWER" if secondary<threshold else "AVAILABLE"
        for key,raw,oriented in (("harmonicityOutsideDominant",hval,hval),("inverseRoughness",rval,1-rval)):
            c=a[key];close(c["raw"],raw);close(c["oriented"],oriented);close(c["weight"],.5)
            assert c["status"]==gate
            close(c["weightedPoints"],50*oriented if gate=="AVAILABLE" else None)
        valid=gate=="AVAILABLE";close(a["availableWeight"],1 if valid else 0)
        close(a["experimentalComposite"],50*(hval+1-rval) if valid else None)
        close(a["minimumAcrossWeights"],100*min(hval,1-rval) if valid else None)
        close(a["maximumAcrossWeights"],100*max(hval,1-rval) if valid else None)
        close(a["withoutHarmonicity"],100*(1-rval) if valid else None)
        close(a["withoutSmoothness"],100*hval if valid else None)
        results[(stem,variant)]=a
        print(f"PASS {stem}{variant}: coverage={coverage:.9f} secondary={secondary:.9f} gate={gate} composite={a['experimentalComposite']}")
    print(f"PASS {stem}: unchanged all V0.5 fields except metadata, WAV SHA256 intact")
print("PASS all hybrid arithmetic, coverage gates, sensitivity and leave-one-out endpoints")
