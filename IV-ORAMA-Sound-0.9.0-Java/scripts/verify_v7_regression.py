"""Compare four saved V0.7 reports with exact baseline V0.6 JSON."""
from pathlib import Path
import json, hashlib
root=Path(__file__).resolve().parents[1]
for stem in ("bol-frappe","bol-continu","bol-frappe-sensitivity","bol-continu-sensitivity"):
    a=json.loads((root/f"reports/{stem}.json").read_text())
    b=json.loads((root/f"reports/baseline-v0.6.0/{stem}.json").read_text())
    assert set(a)==set(b) and a["engineVersion"]=="0.7.0"
    for k in a:
        if k!="engineVersion":assert a[k]==b[k],(stem,k)
    assert a["sha256"]==hashlib.sha256((root/"data/reference"/a["source"]).read_bytes()).hexdigest()
    print("PASS",stem,"all analytical data unchanged and WAV hash matched")
