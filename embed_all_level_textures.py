import json
import os
import struct
import sys
from pathlib import Path

def embed_textures_in_glb(glb_path):
    with open(glb_path, 'rb') as f:
        data = f.read()

    if len(data) < 12:
        return 'failed', 'File too small'

    magic, version, total_length = struct.unpack('<4sII', data[0:12])
    if magic != b'glTF' or version != 2:
        return 'failed', f'Invalid glTF magic={magic}'

    # Read Chunk 0 (JSON)
    json_chunk_len, json_chunk_type = struct.unpack('<II', data[12:20])
    if json_chunk_type != 0x4E4F534A: # 'JSON'
        return 'failed', 'Chunk 0 is not JSON'

    json_bytes = data[20:20 + json_chunk_len]
    try:
        json_str = json_bytes.decode('utf-8').rstrip(' \x00')
        gltf = json.loads(json_str)
    except Exception as e:
        return 'failed', f'JSON decode error: {e}'

    # Read Chunk 1 (BIN) if present
    bin_chunk_start = 20 + json_chunk_len
    bin_bytes = bytearray()
    if bin_chunk_start < len(data):
        bin_chunk_len, bin_chunk_type = struct.unpack('<II', data[bin_chunk_start:bin_chunk_start + 8])
        if bin_chunk_type == 0x004E4942: # 'BIN\x00'
            bin_bytes = bytearray(data[bin_chunk_start + 8 : bin_chunk_start + 8 + bin_chunk_len])

    images = gltf.get('images', [])
    uris_found = [img.get('uri') for img in images if 'uri' in img]

    if not uris_found:
        return 'skipped', 'No URIs found (already embedded)'

    buffer_views = gltf.get('bufferViews', [])
    gltf['bufferViews'] = buffer_views
    glb_dir = Path(glb_path).parent

    for img in images:
        if 'uri' in img:
            uri = img['uri']
            png_path = glb_dir / uri
            if not png_path.exists():
                png_path = glb_dir / 'Textures' / Path(uri).name
            if not png_path.exists():
                png_path = glb_dir / Path(uri).name

            if not png_path.exists():
                return 'failed', f'Texture file not found on disk: {uri}'

            with open(png_path, 'rb') as pf:
                png_data = pf.read()

            while len(bin_bytes) % 4 != 0:
                bin_bytes.append(0)

            byte_offset = len(bin_bytes)
            byte_length = len(png_data)
            bin_bytes.extend(png_data)

            new_buffer_view_idx = len(buffer_views)
            buffer_views.append({
                "buffer": 0,
                "byteOffset": byte_offset,
                "byteLength": byte_length
            })

            del img['uri']
            img['bufferView'] = new_buffer_view_idx
            img['mimeType'] = 'image/png' if png_path.suffix.lower() == '.png' else 'image/jpeg'

    buffers = gltf.get('buffers', [])
    if not buffers:
        buffers.append({"byteLength": len(bin_bytes)})
    else:
        buffers[0]["byteLength"] = len(bin_bytes)
    gltf['buffers'] = buffers

    new_json_str = json.dumps(gltf, separators=(',', ':'))
    new_json_bytes = new_json_str.encode('utf-8')

    while len(new_json_bytes) % 4 != 0:
        new_json_bytes += b' '

    new_json_len = len(new_json_bytes)

    while len(bin_bytes) % 4 != 0:
        bin_bytes.append(0)

    new_bin_len = len(bin_bytes)

    new_total_len = 12 + (8 + new_json_len) + (8 + new_bin_len)

    header = struct.pack('<4sII', b'glTF', 2, new_total_len)
    json_chunk_header = struct.pack('<II', new_json_len, 0x4E4F534A) # 'JSON'
    bin_chunk_header = struct.pack('<II', new_bin_len, 0x004E4942)  # 'BIN\x00'

    output_bytes = header + json_chunk_header + new_json_bytes + bin_chunk_header + bin_bytes

    with open(glb_path, 'wb') as f:
        f.write(output_bytes)

    return 'fixed', f'Embedded {len(uris_found)} textures'


if __name__ == '__main__':
    base_dir = Path("D:/AOLMobileTechnologySolution/app/src/main/assets/models")
    level_folders = ["warehouse", "forest", "metro", "lab", "graveyard", "harbor", "ruined_city", "bunker"]

    total_fixed = 0
    total_skipped = 0
    total_failed = 0

    print("=== EMBEDDING GLB TEXTURES FOR LEVELS 3 - 10 ===")

    for folder in level_folders:
        fdir = base_dir / folder
        if not fdir.exists():
            continue

        fixed = 0
        skipped = 0
        failed = 0

        for fpath in fdir.glob("*.glb"):
            status, msg = embed_textures_in_glb(str(fpath))
            if status == 'fixed':
                fixed += 1
            elif status == 'skipped':
                skipped += 1
            else:
                failed += 1
                print(f"FAILED [{fpath.name}]: {msg}")

        print(f"Folder '{folder}': fixed={fixed}, skipped={skipped}, failed={failed}")
        total_fixed += fixed
        total_skipped += skipped
        total_failed += failed

    print(f"\nTOTAL RESULT: fixed={total_fixed}, skipped={total_skipped}, failed={total_failed}")
