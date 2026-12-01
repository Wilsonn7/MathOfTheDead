import json
import struct

files = {
    "tree-large": "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/tree-large.glb",
    "tree-small": "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/tree-small.glb",
    "planter": "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/planter.glb",
    "fence-low": "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/fence-low.glb"
}

for name, glb_path in files.items():
    with open(glb_path, 'rb') as f:
        data = f.read()

    json_chunk_len, _ = struct.unpack('<II', data[12:20])
    json_bytes = data[20:20 + json_chunk_len]
    gltf = json.loads(json_bytes.decode('utf-8').rstrip(' \x00'))

    print(f"=== {name} ===")
    print("Materials:", json.dumps(gltf.get('materials', []), indent=2))
    print("Textures:", json.dumps(gltf.get('textures', []), indent=2))
    print("Images:", json.dumps(gltf.get('images', []), indent=2))
    print("Meshes:", json.dumps(gltf.get('meshes', []), indent=2))
    print()
