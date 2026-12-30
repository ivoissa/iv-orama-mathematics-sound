"""Actual FFmpeg desktop codec/PCM provenance integration, using original test sine."""
from pathlib import Path
import tempfile, subprocess, hashlib, json, wave
root=Path(__file__).resolve().parents[1]
src=root/'data/reference/ORAMA-Test-250Hz.wav'
def run(*a): subprocess.run([str(x) for x in a],check=True,capture_output=True)
def pcm(p):
    with wave.open(str(p),'rb') as w: return w.getframerate(),w.getnchannels(),w.readframes(w.getnframes())
with tempfile.TemporaryDirectory() as tmp:
    d=Path(tmp)
    for codec,ext,expected in [('flac','flac','FLAC'),('aac','m4a','AAC'),('libvorbis','ogg','VORBIS'),('libopus','opus','OPUS')]:
        encoded=d/('test.'+ext); decoded=d/(expected+'.wav'); direct=d/(expected+'-direct.wav'); report=d/(expected+'.json')
        run('ffmpeg','-v','error','-i',src,'-c:a',codec,encoded)
        sha=hashlib.sha256(encoded.read_bytes()).hexdigest()
        run('java','-cp',root/'target/offline-classes','com.ivorama.sound.lab.DesktopAudioCli',encoded,report,decoded)
        run('ffmpeg','-v','error','-i',encoded,'-c:a','pcm_s16le',direct)
        j=json.loads(report.read_text())
        assert j['inputAudio']['format']==expected and j['inputAudio']['originalSha256']==sha
        assert hashlib.sha256(encoded.read_bytes()).hexdigest()==sha and pcm(decoded)==pcm(direct)
        print('PASS actual '+expected+': content routing, PCM exact vs FFmpeg, original SHA-256',flush=True)
