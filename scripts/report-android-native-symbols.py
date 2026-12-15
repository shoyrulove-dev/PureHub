"""List native library Build IDs and symbol metadata shipped in an AAB."""

import argparse
import re
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile


METADATA_PREFIX = "BUNDLE-METADATA/com.android.tools.build.debugsymbols/"


def build_id(bundle, entry, path, readelf):
    path.write_bytes(bundle.read(entry))
    notes = subprocess.check_output([readelf, "-n", str(path)], text=True)
    match = re.search(r"Build ID:\s*([0-9a-fA-F]+)", notes)
    return match.group(1).lower() if match else None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", type=Path)
    parser.add_argument("--readelf", default="readelf")
    parser.add_argument("--require-complete", action="store_true")
    args = parser.parse_args()

    with ZipFile(args.bundle) as bundle, tempfile.TemporaryDirectory() as temporary:
        dex_bytes = sum(entry.file_size for entry in bundle.infolist() if entry.filename.endswith(".dex"))
        print(f"AAB DEX (uncompressed): {dex_bytes:,} bytes")
        entries = bundle.namelist()
        libraries = sorted(name for name in entries if re.fullmatch(r"[^/]+/lib/[^/]+/[^/]+\.so", name))
        symbol_entries = sorted(name for name in entries if name.startswith(METADATA_PREFIX) and not name.endswith("/"))
        print(f"{args.bundle.name}: {len(libraries)} native libraries, {len(symbol_entries)} native debug metadata files")
        path = Path(temporary) / "library.so"
        matched = set()
        problems = []
        for name in libraries:
            library_id = build_id(bundle, name, path, args.readelf)
            print(f"{name}\t{library_id or 'Build ID unavailable'}")
            if args.require_complete:
                abi_and_name = name.split("/", 2)[2]
                candidates = [entry for entry in symbol_entries if entry in (
                    f"{METADATA_PREFIX}{abi_and_name}.sym", f"{METADATA_PREFIX}{abi_and_name}.dbg",
                )]
                if len(candidates) != 1 or not library_id or build_id(bundle, candidates[0], path, args.readelf) != library_id:
                    problems.append(f"{name}: missing or mismatched symbols")
                else:
                    matched.add(candidates[0])
        for name in symbol_entries:
            print(f"metadata\t{name}")
        if libraries and not symbol_entries:
            print("Native debug metadata is absent. Obtain matching symbols from the library provider.")
        if args.require_complete:
            problems.extend(f"{entry}: unmatched metadata" for entry in set(symbol_entries) - matched)
            if problems or not libraries:
                raise SystemExit("\n".join(problems) or "No native libraries found in the release AAB")
            print(f"Verified Build IDs for all {len(libraries)} native libraries.")


if __name__ == "__main__":
    main()
