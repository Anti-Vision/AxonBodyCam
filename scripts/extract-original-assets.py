#!/usr/bin/env python3
"""Restore the original Axon font and logo from the supplied Forge JAR.

Usage:
  python scripts/extract-original-assets.py path/to/bodycammod-1.20.1-1.0.0.jar
"""
from pathlib import Path
import sys
import zipfile

if len(sys.argv) != 2:
    raise SystemExit("Pass the original BodyCamMod JAR as the only argument.")

jar = Path(sys.argv[1])
if not jar.is_file():
    raise SystemExit(f"File not found: {jar}")

assets = {
    "assets/bodycammod/font/axon.ttf": Path("src/main/resources/assets/bodycammod/font/axon.ttf"),
    "assets/bodycammod/font/axon.json": Path("src/main/resources/assets/bodycammod/font/axon.json"),
    "assets/bodycammod/textures/axonlogo.png": Path("src/main/resources/assets/bodycammod/textures/axonlogo.png"),
}
with zipfile.ZipFile(jar) as archive:
    for source, destination in assets.items():
        destination.parent.mkdir(parents=True, exist_ok=True)
        destination.write_bytes(archive.read(source))
        print(f"Restored {destination}")
