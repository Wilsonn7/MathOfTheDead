import json
import struct
from pathlib import Path

base_dir = Path("D:/AOLMobileTechnologySolution/app/src/main/assets/models")

level_folders = {
    3: "warehouse",
    4: "forest",
    5: "metro",
    6: "lab",
    7: "graveyard",
    8: "harbor",
    9: "ruined_city",
    10: "bunker"
}

print("=== LANGKAH 1 AUDIT: LEVELS 3 - 10 ASSETS & TEXTURE URIs ===")

for lvl, folder in level_folders.items():
    fdir = base_dir / folder
    if not fdir.exists():
        print(f"Level {lvl} [{folder}]: FOLDER DOES NOT EXIST!")
        continue

    glb_files = sorted(list(fdir.glob("*.glb")))
    files_with_uris = []

    for fpath in glb_files:
        try:
            with open(fpath, 'rb') as f:
                data = f.read()
            if len(data) < 20:
                continue
            json_chunk_len, _ = struct.unpack('<II', data[12:20])
            gltf = json.loads(data[20:20 + json_chunk_len].decode('utf-8').rstrip(' \x00'))
            images = gltf.get('images', [])
            uris = [img.get('uri') for img in images if 'uri' in img]
            if uris:
                files_with_uris.append((fpath.name, uris))
        except Exception as e:
            print(f"Error reading {fpath.name}: {e}")

    print(f"\nLevel {lvl} [{folder}]:")
    print(f"  - Folder exists: True")
    print(f"  - Total .glb count: {len(glb_files)}")
    print(f"  - Files with external URIs: {len(files_with_uris)} / {len(glb_files)}")
    if files_with_uris:
        print(f"    Sample files with URIs: {files_with_uris[:3]}")
