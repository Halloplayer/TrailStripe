"""Run after python rebuild.py with a JDK on PATH."""
import json
import os
from pathlib import Path
import subprocess
import tempfile
import zipfile

root = Path(__file__).resolve().parent
cache = root / "cache"
meta = json.loads((root / "resources/fabric.mod.json").read_text(encoding="utf-8"))
version = meta["version"]
gson = sorted((cache / "com/google/code/gson/gson").glob("*/*.jar"))[0]
jar = root / f"trailstripe-{version}-fabric.jar"
# All settings tabs must use the shared panel width, including Keybinds.
panel = (root / "src/Client.java.in").read_text(encoding="utf-8").split("var layout=UiLayout.panel(sw,sh,rows);", 1)[1]
assert panel.lstrip().startswith("block=layout.width();"), "Settings width varies by tab"
structures = set()
with zipfile.ZipFile(jar) as archive:
    assert json.loads(archive.read("dev-preset.json"))["version"] == version, "Review Dev's Preset for this release"
    assert archive.read("LICENSE") == (root / "LICENSE").read_bytes()
    assert archive.testzip() is None
    assert len(set(archive.namelist())) == len(archive.namelist())
    for file in (root / "resources").rglob("*"):
        if file.is_file():
            assert archive.read(file.relative_to(root / "resources").as_posix()) == file.read_bytes()
    for game in meta["depends"]["minecraft"]:
        name = "wayfinder/v" + game.replace(".", "_") + "/Client.class"
        assert int.from_bytes(archive.read(name)[6:8], "big") == 65, name
        with zipfile.ZipFile(cache / game / "client.jar") as vanilla:
            ids = {Path(n).stem for n in vanilla.namelist()
                   if n.startswith("data/minecraft/worldgen/structure/") and n.endswith(".json")}
            assert ids, game
            structures.update(ids)
        assert b"explore_v1" in archive.read(name.replace("/Client.", "/Relay$Explore."))
        assert b"entered_v1" in archive.read(name.replace("/Client.", "/Relay$Entered."))
        # Player list UI strings must survive the intermediary mapping pass.
        players = archive.read(name.replace("/Client.", "/Client$PlayersView."))
        assert b"No other players listed" in players and b"No other method_" not in players
        relay = archive.read(name.replace("/Client.", "/Relay."))
        assert b"net/minecraft/client/" not in relay and b"fabric/api/client/" not in relay
        assert b"/Client;" not in relay
    assert meta["entrypoints"]["server"] == ["wayfinder.Server"]
    assert all(mixin["environment"] == "client" for mixin in meta["mixins"])
    for locale in ("en_us", "de_de", "zh_cn"):
        data = json.loads(archive.read("assets/trailstripe/lang/" + locale + ".json"))
        keys = {k for k in data if k.startswith(("key.wayfinder.", "trailstripe."))}
        if locale == "en_us":
            expected = keys
        assert keys == expected and all(data[k].strip() for k in keys)
        assert sum(k.startswith("trailstripe.option.") for k in keys) == 129
        assert "trailstripe.option.pingrange" not in keys
        assert sum(k.startswith("key.wayfinder.") for k in keys) == 11
    print("JAR resources, locales and adapters verified", flush=True)

with tempfile.TemporaryDirectory() as test:
    deps = json.loads((root / "dependencies.json").read_text())["versions"]["1.21.4"]["deps"]
    netty = [cache / f for f in deps if f.startswith(("io/netty/netty-buffer/", "io/netty/netty-common/"))]
    cp = os.pathsep.join(map(str, (jar, gson, test, *netty)))
    subprocess.run(["javac", "-proc:none", "-encoding", "UTF-8", "-cp", cp, "-d", test,
                    root / "tests/CoreTest.java"], check=True)
    subprocess.run(["java", "-ea", "-Dtrailstripe.structures=" + ",".join(sorted(structures)), "-cp", cp, "wayfinder.CoreTest", *([os.environ["TRAILSTRIPE_DEV_PROFILE"]] if "TRAILSTRIPE_DEV_PROFILE" in os.environ else [])], cwd=test, check=True)
