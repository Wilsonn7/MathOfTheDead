import json
import struct
from pathlib import Path

target_files = [
    "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/tree-large.glb",
    "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/tree-small.glb",
    "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/planter.glb",
    "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/fence-low.glb"
]

all_verified = True

for glb_path in target_files:
    filename = Path(glb_path).name
    with open(glb_path, 'rb') as f:
        data = f.read()

    magic, version, total_length = struct.unpack('<4sII', data[0:12])
    json_chunk_len, json_chunk_type = struct.unpack('<II', data[12:20])
    json_bytes = data[20:20 + json_chunk_len]
    gltf = json.loads(json_bytes.decode('utf-8').rstrip(' \x00'))

    images = gltf.get('images', [])
    uris = [img.get('uri') for img in images if 'uri' in img]
    buffer_views = [img.get('bufferView') for img in images if 'bufferView' in img]

    has_uris = len(uris) > 0
    has_buffer_views = len(images) > 0 and len(buffer_views) == len(images)

    print(f"[{filename}] total_bytes={len(data)}, magic={magic.decode()}, images_count={len(images)}, uris_remaining={len(uris)}, bufferViews_count={len(buffer_views)}")

    if has_uris or not has_buffer_views:
        print(f"VERIFICATION FAILED FOR {filename}: uris={uris}, bufferViews={buffer_views}")
        all_verified = False
    else:
        print(f"VERIFICATION PASSED FOR {filename}: 100% Embedded BufferView Image Data!")

if all_verified:
    print("\n>>> ALL 4 LEVEL 1 GLB FILES VERIFIED 100% EMBEDDED! NO URIs REMAINING! <<<")
else:
    print("\n>>> VERIFICATION FAILED! <<<")
    exit(1)
