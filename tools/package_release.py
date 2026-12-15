"""Copy release files with JAR manifest first for streaming signature readers."""
from pathlib import Path
from zipfile import ZipFile
from shutil import copyfile

root=Path("build/outputs")
out=Path("release")
out.mkdir(exist_ok=True)
apk=root/"apk/release/Slingwake-release.apk"
aab=root/"bundle/release/Slingwake-release.aab"
with ZipFile(aab) as src, ZipFile(out/"Slingwake.aab","w") as dest:
    signed=["META-INF/MANIFEST.MF","META-INF/UPLOAD.SF","META-INF/UPLOAD.RSA"]
    for name in signed+[x for x in src.namelist() if x not in signed]:
        dest.writestr(src.getinfo(name),src.read(name))
with ZipFile(aab) as src, ZipFile(out/"Slingwake.aab") as dest:
    assert sorted(src.namelist())==sorted(dest.namelist())
    assert all(src.read(x)==dest.read(x) for x in src.namelist())
copyfile(apk,out/"Slingwake.apk")
