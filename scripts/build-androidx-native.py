"""Build AndroidX JNI libraries and replace only JNI entries in their Maven AARs."""

import argparse
import hashlib
import io
import json
import subprocess
import tarfile
import tempfile
import time
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import urlopen
from zipfile import ZipFile


SUPPORT = "https://android.googlesource.com/platform/frameworks/support"
MAVEN = "https://dl.google.com/dl/android/maven2"
ABIS = ("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
MODULES = (
    ("camera", "camera-core", "1.5.0", "bf14d325dfcbc73bf18b092f0435beaaf465e126", "main"),
    ("graphics", "graphics-path", "1.0.1", "8a05a22af450d589ef911d772a001a49dcb05b71", "main"),
    ("datastore", "datastore-core-android", "1.1.7", "420da5f291449f11801e378c6789a328a06ec6cb", "androidMain"),
)


def download(url):
    for attempt in range(1, 4):
        try:
            with urlopen(url, timeout=90) as response:
                return response.read()
        except (URLError, TimeoutError) as error:
            if isinstance(error, HTTPError) and error.code not in (408, 429, 500, 502, 503, 504):
                raise
            if attempt == 3:
                raise RuntimeError(f"Download failed: {url}") from error
            print(f"Retrying {url} after {error} (attempt {attempt}/3)", flush=True)
            time.sleep(2 ** attempt)()


def extract(url, directory):
    directory.mkdir(parents=True, exist_ok=True)
    with tarfile.open(fileobj=io.BytesIO(download(url))) as archive:
        archive.extractall(directory, filter="data")


def build_module(args, work, family, module, revision, source_set):
    upstream = "datastore-core" if family == "datastore" else module
    source = work / family
    extract(f"{SUPPORT}/+archive/{revision}/{family}/{upstream}/src/{source_set}/cpp.tar.gz", source)
    flags = []
    if family == "camera":
        yuv_revision = "daeff19e274f52902036ae141c56e946018bc4e8"
        extract(f"https://android.googlesource.com/platform/external/libyuv/+archive/{yuv_revision}.tar.gz", work / "libyuv")
        (work / "libyuvConfig.cmake").write_text(
            'add_subdirectory("${CMAKE_CURRENT_LIST_DIR}/libyuv" libyuv EXCLUDE_FROM_ALL)\n'
            'set_target_properties(yuv PROPERTIES POSITION_INDEPENDENT_CODE ON)\n'
            'target_include_directories(yuv INTERFACE "${CMAKE_CURRENT_LIST_DIR}/libyuv/include")\n'
            'add_library(libyuv::yuv ALIAS yuv)\n',
            encoding="utf-8",
        )
        flags = [
            f"-Dlibyuv_DIR={work.as_posix()}",
            "-DCMAKE_CXX_FLAGS=-std=c++17 -fno-exceptions -fno-rtti -fomit-frame-pointer -fdata-sections -ffunction-sections",
            f"-DCMAKE_SHARED_LINKER_FLAGS=-Wl,--gc-sections -Wl,--version-script={source.as_posix()}/jni.lds -Wl,--undefined-version",
        ]
    for abi in ABIS:
        build = work / "build" / family / abi
        subprocess.run([
            args.cmake, "-S", source, "-B", build, "-G", "Ninja",
            f"-DCMAKE_MAKE_PROGRAM={args.ninja}", f"-DCMAKE_TOOLCHAIN_FILE={args.toolchain}",
            f"-DANDROID_ABI={abi}", "-DANDROID_PLATFORM=android-21",
            "-DCMAKE_BUILD_TYPE=RelWithDebInfo", *flags,
        ], check=True)
        subprocess.run([args.cmake, "--build", build, "--parallel", "2"], check=True)


def publish_module(repository, work, family, module, version):
    relative = f"androidx/{family}/{module}/{version}"
    name = f"{module}-{version}"
    url = f"{MAVEN}/{relative}/{name}"
    destination = repository / relative
    destination.mkdir(parents=True, exist_ok=True)
    aar = destination / f"{name}.aar"
    (destination / f"{name}.pom").write_bytes(download(f"{url}.pom"))
    metadata = json.loads(download(f"{url}.module"))
    replaced = set()
    with ZipFile(io.BytesIO(download(f"{url}.aar"))) as upstream, ZipFile(aar, "w") as output:
        for entry in upstream.infolist():
            parts = entry.filename.split("/")
            if len(parts) == 3 and parts[0] == "jni" and parts[2].endswith(".so"):
                _, abi, library = parts
                data = (work / "build" / family / abi / library).read_bytes()
                replaced.add(abi)
            else:
                data = upstream.read(entry)
            output.writestr(entry, data)
    if replaced != set(ABIS):
        raise ValueError(f"{name}: incomplete JNI replacement")
    data = aar.read_bytes()
    hashes = {algo: hashlib.new(algo, data).hexdigest() for algo in ("sha512", "sha256", "sha1", "md5")}
    for variant in metadata["variants"]:
        for entry in variant.get("files", []):
            if entry["url"] == aar.name:
                entry.update(size=len(data), **hashes)
    (destination / f"{name}.module").write_text(json.dumps(metadata), encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("repository", type=Path)
    parser.add_argument("--cmake", required=True)
    parser.add_argument("--ninja", required=True)
    parser.add_argument("--toolchain", required=True)
    args = parser.parse_args()
    with tempfile.TemporaryDirectory(prefix="purehub-androidx-") as temp:
        work = Path(temp)
        for family, module, version, revision, source_set in MODULES:
            build_module(args, work, family, module, revision, source_set)
            publish_module(args.repository, work, family, module, version)


if __name__ == "__main__":
    main()
