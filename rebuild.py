"""Build the standalone TrailStripe JAR with Python 3.11+ and JDK 25."""
import os, json, zipfile, subprocess, hashlib, tempfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import gen
os.chdir(Path(__file__).resolve().parent)
root=Path.cwd()
index=json.loads(Path("dependencies.json").read_text())
cache=root/"cache"
cache.mkdir(exist_ok=True)
def fetch(key):
    url,digest=index["files"][key]
    path=cache/key
    if not path.exists():
        path.parent.mkdir(parents=True,exist_ok=True)
        tmp=path.with_suffix(".part")
        subprocess.run(["curl","-fsSL","--retry","3",url,"-o",tmp],check=True)
        if hashlib.sha256(tmp.read_bytes()).hexdigest()!=digest:raise ValueError("Unexpected content from "+url)
        tmp.replace(path)
    if hashlib.sha256(path.read_bytes()).hexdigest()!=digest:raise ValueError("Invalid cached file "+str(path))
    return path
def compile_java(files,libs,target):
    target.mkdir(exist_ok=True,parents=True)
    subprocess.run(["javac","-proc:none","-source","21","-target","21","-encoding","UTF-8","-cp",os.pathsep.join(map(str,libs)),"-d",target,*files],check=True)
if __name__=="__main__":
    with ThreadPoolExecutor(5) as pool:list(pool.map(fetch,index["files"]))
    build=tempfile.TemporaryDirectory(dir=cache)
    classes=Path(build.name)
    folders=[]
    for i,version in enumerate(gen.vs):
        print("Building",version,flush=True)
        meta=index["versions"][version]
        folder=cache/version
        folder.mkdir(exist_ok=True)
        game=cache/meta["client"]
        if "mapping" in meta:
            out=folder/"intermediary-client.jar"
            if not out.exists():
                with zipfile.ZipFile(cache/meta["mapping"]) as z:
                    mapping=z.extract("mappings/mappings.tiny",folder)
                tmp=folder/"remap-tmp.jar"
                subprocess.run(["java","-Xmx1500m","-jar",cache/"remapper.jar",game,tmp,mapping,"official","intermediary","--ignoreConflicts"],check=True)
                tmp.replace(out)
            game=out
        with zipfile.ZipFile(cache/meta["api"]) as z:
            api=[z.extract(f,folder) for f in z.namelist() if f.startswith("META-INF/jars/") and f.endswith(".jar")]
        cp=[game,*[cache/k for k in index["common"]+meta["deps"]],*api]
        if i==0:
            compile_java(list(Path("src").glob("*.java")),cp+[cache/"modmenu.jar"],classes/"core")
            folders.append(classes/"core")
        adapter=folder/"Client.java"
        adapter.write_text(gen.gen(version),encoding="utf-8")
        relay=folder/"Relay.java"
        relay.write_text(gen.gen(version,True),encoding="utf-8")
        compile_java([adapter,relay],cp+[classes/"core"],classes/version)
        folders.append(classes/version)
    version=json.loads((root/"resources/fabric.mod.json").read_text(encoding="utf-8"))["version"]
    jar=f"trailstripe-{version}-fabric.jar"
    with zipfile.ZipFile(jar,"w",zipfile.ZIP_DEFLATED) as z:
        z.write(root/"LICENSE", "LICENSE")
        for folder in folders+[root/"resources"]:
            for f in folder.rglob("*"):
                if f.is_file():z.write(f,f.relative_to(folder).as_posix())
    build.cleanup()
    print("Built",jar)
