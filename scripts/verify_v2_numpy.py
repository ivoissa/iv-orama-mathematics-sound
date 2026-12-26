"""Independent NumPy reference for V0.2.0 (analysis only)."""
from pathlib import Path
import json,wave
import numpy as np
root=Path(__file__).resolve().parents[1]
for kind,stem in (("Frappe","bol-frappe"),("Continu","bol-continu")):
    with wave.open(str(root/f"data/reference/ORAMA-Bol-Tibetain-{kind}-IA.wav"),"rb") as w:
        rate=w.getframerate()
        data=np.frombuffer(w.readframes(w.getnframes()),dtype="<i2").reshape(-1,w.getnchannels()).astype(float)/32768
    report=json.loads((root/f"reports/{stem}.json").read_text())
    old=json.loads((root/f"reports/baseline-v0.1.0/{stem}.json").read_text())
    for key in ("sha256","sampleRateHz","channels","frames","durationSeconds","peakDbfs","rmsDbfs","fullScaleSampleCount","config","spectrum"):
        assert report[key]==old[key],f"Legacy regression: {kind} {key}"
    a=report["advanced"];c=a["config"];t=a["temporal"]
    block=t["blockFrames"]
    rms=np.array([np.sqrt(np.mean(data[i:i+block]**2)) for i in range(0,len(data),block)])
    np.testing.assert_allclose(rms,[f["rms"] for f in t["frames"]],atol=1e-14)
    peak=int(np.argmax(rms));assert peak==t["peakFrame"]
    end=peak
    while end<len(rms) and rms[end]>0 and rms[end]>=rms[peak]*10**(c["decayFloorDb"]/20) and (end+1)*block<=len(data):
        end+=1
    d=t["decay"];assert end-peak==d["pointCount"]
    x=(np.arange(peak,end)+.5)*block/rate; y=np.log(rms[peak:end])
    slope,intercept=np.polyfit(x,y,1);yhat=slope*x+intercept
    r2=1-np.sum((y-yhat)**2)/np.sum((y-y.mean())**2)
    decline=20*np.log10(rms[peak]/rms[end-1])
    np.testing.assert_allclose([-slope,r2,decline],[d["lambdaCandidatePerSecond"],d["rSquared"],d["declineDb"]],atol=1e-10)
    expected=(slope<0 and decline>=c["minimumDeclineDb"] and r2>=c["minimumRSquared"])
    assert expected==(d["acceptedLambdaPerSecond"] is not None)
    print(f"PASS {kind}: V0.1 base identical, RMS frames={len(rms)}, decay lambda={-slope:.9f}, R²={r2:.9f}")
    for s in a["multiResolution"]["scales"]:
        n,hop=s["fftSize"],s["hopSize"]
        win=.5-.5*np.cos(2*np.pi*np.arange(n)/n)
        accum=np.zeros(n//2+1);count=0
        for start in range(0,len(data)-n+1,hop):
            z=np.fft.rfft(data[start:start+n]*win[:,None],axis=0)
            power=np.abs(z)**2/(n*np.sum(win**2));power[1:-1]*=2
            accum+=power.mean(axis=1);count+=1
        power=accum/count;power[0]=0
        maxpower=power[2:-1].max()
        maxima=[k for k in range(2,len(power)-1) if power[k]>0 and power[k]>=maxpower*10**(c["peakThresholdDb"]/10) and power[k]>=power[k-1] and power[k]>power[k+1]]
        maxima.sort(key=lambda i:(-power[i],i))
        accepted=[]
        for k in maxima:
            if all(abs(k-x)>=c["minimumSeparationBins"] for x in accepted):
                accepted.append(k)
                if len(accepted)==report["config"]["peakCount"]:break
        assert accepted==[p["bin"] for p in s["candidates"]]
        for k,j in zip(accepted,s["candidates"]):
            if power[k-1]>0 and power[k+1]>0:
                l,m,r=np.log(power[k-1:k+2]);den=l-2*m+r
                offset=.5*(l-r)/den if den<0 else 0
                offset=offset if abs(offset)<=.5 else 0
            else:offset=0
            np.testing.assert_allclose((k+offset)*rate/n,j["estimatedHz"],atol=1e-8)
            np.testing.assert_allclose(power[max(1,k-2):k+3].sum()/power.sum(),j["localPowerFraction"],atol=1e-10)
        print(f"PASS {kind}: FFT={n}, bins={accepted}, dominant={s['candidates'][0]['estimatedHz']:.6f} Hz")
