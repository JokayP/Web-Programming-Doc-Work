"""Apply the configured threshold to OSV-Scanner v2 grouped CVSS scores."""
import json
import os
from pathlib import Path
import sys

threshold = {"HIGH": 7.0, "CRITICAL": 9.0}[os.environ.get("SECURITY_FAIL_ON", "HIGH")]
report = json.loads(Path(sys.argv[1]).read_text(encoding="utf-8"))
groups = []
for result in report["results"] or []:
    for package in result["packages"]:
        groups.extend(package.get("groups", []))
        if package.get("vulnerabilities") and not package.get("groups"):
            sys.exit("Missing severity groups for reported vulnerabilities")
if int(sys.argv[2]) and not groups:
    sys.exit("Scanner failed without classified findings")
blocking = []
for group in groups:
    score = group.get("max_severity")
    if not score or float(score) >= threshold:
        blocking.extend(group["ids"])
if blocking:
    sys.exit("Review required: " + ", ".join(sorted(set(blocking))))
print(f"Reviewed {len(groups)} OSV groups against CVSS {threshold:g}")
