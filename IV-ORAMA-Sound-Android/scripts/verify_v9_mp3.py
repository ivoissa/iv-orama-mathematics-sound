"""Requires Python 3, FFmpeg/ffprobe and completed Java offline compilation."""
from pathlib import Path
import tempfile, subprocess, hashlib, json, wave, struct
ROOT=Path(__file__).resolve().parents[1]
CLI=["java","-cp",str(ROOT/"target/offline-classes"),"com.ivorama.sound.lab.DesktopAudioCli"]
REF=ROOT/"data/reference"
def run(args,expect=True):
    p=subprocess.run([str(x) for x in args],cwd=ROOT,capture_output=True,text=True)
    if expect and p.returncode!=0: raise RuntimeError(p.stderr+p.stdout)
    if not expect and p.returncode==0: raise RuntimeError("Unexpected success "+str(args))
    return p
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def pcm(p):
    with wave.open(str(p),"rb") as w:return w.getframerate(),w.getnchannels(),w.readframes(w.getnframes())
with tempfile.TemporaryDirectory(prefix="orama-v9-") as directory:
    d=Path(directory); mp3=REF/"ORAMA-Test-250Hz.mp3"; wav=REF/"ORAMA-Test-250Hz.wav"
    digest=sha(mp3);r=d/"mp3.json";decoded=d/"decoded.wav"
    run(CLI+[mp3,r,decoded])
    a=json.loads(r.read_text())
    assert a["engineVersion"]=="0.15.1-candidate"
    assert a["inputAudio"]["originalSha256"]==digest==sha(mp3)
    assert a["sha256"]==sha(decoded) and not a["inputAudio"]["truncatedToFirst60DecodedSeconds"]
    assert a["sampleRateHz"]==44100 and a["channels"]==1 and abs(a["durationSeconds"]-2)<.05
    # Independent reference PCM produced by FFmpeg, exact bytes.
    direct=d/"direct.wav"
    run(["ffmpeg","-v","error","-i",mp3,"-c:a","pcm_s16le",direct])
    assert pcm(decoded)==pcm(direct)
    print("PASS real MP3 decode, exact PCM vs direct FFmpeg, original SHA preserved")
    # Read source WAV and verify original bytes are preserved; report has no MP3 provenance.
    run(CLI+[wav,d/"wav.json",d/"wav-copy.wav"])
    b=json.loads((d/"wav.json").read_text())
    assert "inputAudio" not in b and sha(wav)==sha(d/"wav-copy.wav")
    print("PASS WAV path byte-identical")
    # Actual 63s MP3 at low rate for economical bounded test.
    long=d/"long.mp3";run(["ffmpeg","-v","error","-f","lavfi","-i","sine=frequency=250:sample_rate=8000:duration=63","-c:a","libmp3lame","-b:a","24k",long])
    run(CLI+[long,d/"long.json",d/"long.wav"])
    c=json.loads((d/"long.json").read_text())
    assert c["inputAudio"]["truncatedToFirst60DecodedSeconds"] and c["frames"]==480000 and c["durationSeconds"]==60
    print("PASS actual 63-second MP3 truncated explicitly to 60 decoded seconds")
    fake=d/"corrupt.mp3";fake.write_bytes(b"not audio")
    run(CLI+[fake,d/"bad.json"],expect=False);assert not (d/"bad.json").exists()
    print("PASS invalid MP3 rejected")
    run(CLI+[mp3,r],expect=False);assert sha(mp3)==digest
    print("PASS existing report protected")
    # Other decodable formats must not silently masquerade as MP3.
    flac=d/"not.mp3";run(["ffmpeg","-v","error","-i",wav,"-f","flac",flac])
    run(CLI+[flac,d/"flac.json"]);assert json.loads((d/"flac.json").read_text())["inputAudio"]["format"]=="FLAC"
    print("PASS FLAC with .mp3 suffix recognized by content")
