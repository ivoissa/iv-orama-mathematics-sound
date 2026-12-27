"""Independent FFT reference on the existing two fixtures (optional NumPy tooling)."""
from pathlib import Path
import json
import wave
import numpy as np
root = Path(__file__).resolve().parents[1]
for kind, report_name in (("Frappe","bol-frappe"),("Continu","bol-continu")):
    with wave.open(str(root / f"data/reference/ORAMA-Bol-Tibetain-{kind}-IA.wav"),"rb") as wav:
        rate, channels, frames = wav.getframerate(),wav.getnchannels(),wav.getnframes()
        data = np.frombuffer(wav.readframes(frames),dtype="<i2").reshape(-1,channels).astype(np.float64)/32768
    report=json.loads((root / f"reports/{report_name}.json").read_text())
    n,hop=report["config"]["fftSize"],report["config"]["hopSize"]
    win=0.5-0.5*np.cos(2*np.pi*np.arange(n)/n)
    powers=[]
    for start in range(0,frames-n+1,hop):
        z=np.fft.rfft(data[start:start+n]*win[:,None],axis=0)
        power=np.abs(z)**2/(n*np.sum(win**2))
        power[1:-1]*=2
        powers.append(power.mean(axis=1))
    mean=np.mean(powers,axis=0)
    mean[0]=0
    total=mean.sum()
    peaks=[i for i in range(1,len(mean)) if mean[i]>0 and mean[i]>=mean[i-1] and mean[i]>(mean[i+1] if i+1<len(mean) else 0)]
    peaks=sorted(peaks,key=lambda i:(-mean[i],i))[:report["config"]["peakCount"]]
    java=report["spectrum"]
    assert peaks==[p["bin"] for p in java["peaks"]]
    np.testing.assert_allclose([mean[i]/total for i in peaks],[p["fractionOfNonDcPower"] for p in java["peaks"]],rtol=1e-9,atol=1e-12)
    np.testing.assert_allclose(total,java["totalNonDcPower"],rtol=1e-9)
    np.testing.assert_allclose(20*np.log10(np.max(np.abs(data))),report["peakDbfs"],atol=1e-9)
    np.testing.assert_allclose(20*np.log10(np.sqrt(np.mean(data**2))),report["rmsDbfs"],atol=1e-9)
    print(f"PASS NumPy {np.__version__} {kind}: bins={peaks}, windows={len(powers)}, power relative error={abs(total-java['totalNonDcPower'])/total:.3e}")
