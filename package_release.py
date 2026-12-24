"""Package an already tested TrailStripe build. Only tracked files enter the source ZIP."""
from pathlib import Path
import hashlib
import json
import os
import re
import shutil
import subprocess
import zipfile

root = Path(__file__).resolve().parent
os.chdir(root)
meta = json.loads(Path("resources/fabric.mod.json").read_text(encoding="utf-8"))
version = meta["version"]
if not re.fullmatch(r"[0-9]+\.[0-9]+\.[0-9]+", version):
    raise SystemExit("Expected a numeric major.minor.patch version")
ref = os.getenv("GITHUB_REF", "")
if ref.startswith("refs/tags/") and ref != "refs/tags/v" + version:
    raise SystemExit("Tag does not match fabric.mod.json")
jar = Path(f"trailstripe-{version}-fabric.jar")
with zipfile.ZipFile(jar) as archive:
    if json.loads(archive.read("fabric.mod.json")) != meta or archive.testzip():
        raise SystemExit("Wrong or damaged JAR")
notes = Path("CHANGELOG.md").read_text(encoding="utf-8").split("\n## ")
if len(notes) < 2 or notes[1].splitlines()[0] != version:
    raise SystemExit("Add the current version at the top of CHANGELOG.md")
out = Path("dist")
out.mkdir(exist_ok=True)
if any(out.iterdir()):
    raise SystemExit("Use an empty dist directory")
shutil.copyfile(jar, out / jar.name)
source = out / f"TrailStripe-{version}-source.zip"
subprocess.run(["git", "archive", "--format=zip", f"--output={source}", "HEAD"], check=True)
(out / "CHANGELOG.md").write_text("## " + notes[1].strip() + "\n", encoding="utf-8", newline="\n")
checks = [f"{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}\n" for p in sorted(out.iterdir())]
(out / "SHA256SUMS.txt").write_text("".join(checks), encoding="ascii", newline="\n")
