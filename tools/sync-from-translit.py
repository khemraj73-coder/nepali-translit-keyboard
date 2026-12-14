#!/usr/bin/env python3
import argparse,json,pathlib,shutil,subprocess,tempfile
ROOT=pathlib.Path(__file__).resolve().parents[1]
FILES=("mapping.json","dictionary.json","orthography_corrections.json")
p=argparse.ArgumentParser();p.add_argument("source");a=p.parse_args();source=a.source
if source.startswith(("https://","git@")):
 t=tempfile.TemporaryDirectory();subprocess.run(["git","clone","--depth","1",source,t.name],check=True);source=t.name
for name in FILES:
 src=pathlib.Path(source)/"data"/name;json.loads(src.read_text(encoding="utf-8"))
 dst=ROOT/"translit-core/src/main/resources"/name;dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(src,dst);print("synced",name)
