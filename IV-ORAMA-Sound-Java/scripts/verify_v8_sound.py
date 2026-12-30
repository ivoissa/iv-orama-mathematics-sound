"""Independent checks for 0.8.0. Requires NumPy and scripts/validate.sh completed.
Creates all intermediate WAV/JSON files in a temporary directory.
"""
from pathlib import Path
import json
import subprocess
import tempfile
import wave
import numpy as np

ROOT = Path(__file__).resolve().parents[1]
MAIN = ["java", "-cp", str(ROOT / "target/offline-classes")]
CLI = MAIN + ["com.ivorama.sound.lab.SoundLabCli"]
ANA = MAIN + ["com.ivorama.sound.experiment.ExperimentRunner"]
CONFIG = ROOT / "config"
REFERENCE = ROOT / "data/reference"
def run(*args):
    subprocess.run([str(x) for x in args], cwd=ROOT, check=True, stdout=subprocess.DEVNULL)
def analyze(wav, path):
    run(*ANA, CONFIG/"experiment.yml", wav, path, CONFIG/"advanced.yml",
        CONFIG/"pattern.yml", CONFIG/"perception-info.yml", CONFIG/"dynamics.yml", CONFIG/"hybrid.yml")
def pcm(path):
    with wave.open(str(path), "rb") as w:
        assert w.getsampwidth() == 2
        rate, channels = w.getframerate(), w.getnchannels()
        return rate, np.frombuffer(w.readframes(w.getnframes()), dtype="<i2").reshape(-1,channels)
def verify(temp):
    frappe = REFERENCE/"ORAMA-Bol-Tibetain-Frappe-IA.wav"
    continu = REFERENCE/"ORAMA-Bol-Tibetain-Continu-IA.wav"
    run(*CLI,"synth",temp/"synth.wav","HARMONIC",250,1,4,1,0,0,0,0)
    run(*CLI,"full",frappe,temp/"reconstructed.wav",0,0)
    for old,wav in [("bol-frappe",frappe),("bol-continu",continu)]:
        path=temp/(old+".json")
        analyze(wav,path)
        a=json.loads((ROOT/"reports"/(old+".json")).read_text())
        b=json.loads(path.read_text())
        assert a.pop("engineVersion")=="0.7.0" and b.pop("engineVersion")=="0.15.0-candidate"
        assert a==b, old
        print("PASS unchanged analysis",old,"except engineVersion")
    r,x=pcm(frappe);s,y=pcm(temp/"reconstructed.wav")
    assert r==s and len(x)==len(y) and np.array_equal(x[:,0],y[:,0])
    print("PASS full-file inverse overlap-add: exact PCM16 samples",len(y))
    r,z=pcm(temp/"synth.wav");assert r==48000 and len(z)==48000
    t=np.arange(len(z))/r;rest=(len(z)-1-np.arange(len(z)))/r
    env=np.minimum(1,t/.02)*np.minimum(1,rest/.08)
    expected=.65*env*sum(np.sin(2*np.pi*250*k*t)/k for k in range(1,5))/sum(1/k for k in range(1,5))
    err=np.max(np.abs(z[:,0]/32768-expected))
    assert err<=.5/32768+1e-10
    print("PASS mathematical synthesis: max PCM quantization error",err)
    analyze(temp/"synth.wav",temp/"synth.json")
    assert json.loads((temp/"synth.json").read_text())["schemaVersion"]==6
    print("PASS reimport synthesized WAV; schema 6")
if __name__=="__main__":
    with tempfile.TemporaryDirectory(prefix="orama-v8-") as directory:
        verify(Path(directory))
