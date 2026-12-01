import json
import os
import struct
import sys
from pathlib import Path

def embed_textures_in_glb(glb_path):
    print(f"Processing GLB: {glb_path}")
    with open(glb_path, 'rb') as f:
        data = f.read()

    if len(data) < 12:
        print(f"Error: File {glb_path} is too small to be a valid GLB")
        return False

    magic, version, total_length = struct.unpack('<4sII', data[0:12])
    if magic != b'glTF' or version != 2:
        print(f"Error: {glb_path} is not a valid glTF 2.0 GLB file (magic={magic}, version={version})")
        return False

    # Read Chunk 0 (JSON)
    json_chunk_len, json_chunk_type = struct.unpack('<II', data[12:20])
    if json_chunk_type != 0x4E4F534A: # 'JSON'
        print(f"Error: First chunk is not JSON in {glb_path}")
        return False

    json_bytes = data[20:20 + json_chunk_len]
    json_str = json_bytes.decode('utf-8').rstrip(' \x00')
    gltf = json.loads(json_str)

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
        print(f"No URI images found in {glb_path}, already embedded or has no texture URIs.")
        return True

    print(f"Found URIs to embed in {glb_path}: {uris_found}")

    buffer_views = gltf.get('bufferViews', [])
    gltf['bufferViews'] = buffer_views

    glb_dir = Path(glb_path).parent

    for img in images:
        if 'uri' in img:
            uri = img['uri']
            # Find PNG image file on disk relative to GLB directory
            png_path = glb_dir / uri
            if not png_path.exists():
                # Try in Textures/ subfolder if uri is simple filename
                png_path = glb_dir / 'Textures' / Path(uri).name
            if not png_path.exists():
                # Try direct filename in glb_dir
                png_path = glb_dir / Path(uri).name

            if not png_path.exists():
                print(f"Error: Texture file not found for URI '{uri}' in {glb_path}")
                return False

            print(f"Embedding texture from: {png_path}")
            with open(png_path, 'rb') as pf:
                png_data = pf.read()

            # Align bin_bytes to 4-byte boundary before appending
            while len(bin_bytes) % 4 != 0:
                bin_bytes.append(0)

            byte_offset = len(bin_bytes)
            byte_length = len(png_data)
            bin_bytes.extend(png_data)

            # Create new bufferView
            new_buffer_view_idx = len(buffer_views)
            buffer_views.append({
                "buffer": 0,
                "byteOffset": byte_offset,
                "byteLength": byte_length
            })

            # Update image dict
            del img['uri']
            img['bufferView'] = new_buffer_view_idx
            img['mimeType'] = 'image/png'

    # Update buffers list to match total BIN length
    buffers = gltf.get('buffers', [])
    if not buffers:
        buffers.append({"byteLength": len(bin_bytes)})
    else:
        buffers[0]["byteLength"] = len(bin_bytes)
    gltf['buffers'] = buffers

    # Re-serialize JSON
    new_json_str = json.dumps(gltf, separators=(',', ':'))
    new_json_bytes = new_json_str.encode('utf-8')

    # Pad JSON to 4-byte boundary with space (0x20)
    while len(new_json_bytes) % 4 != 0:
        new_json_bytes += b' '

    new_json_len = len(new_json_bytes)

    # Pad BIN to 4-byte boundary with null (0x00)
    while len(bin_bytes) % 4 != 0:
        bin_bytes.append(0)

    new_bin_len = len(bin_bytes)

    # Build Header + Chunks
    new_total_len = 12 + (8 + new_json_len) + (8 + new_bin_len)

    header = struct.pack('<4sII', b'glTF', 2, new_total_len)
    json_chunk_header = struct.pack('<II', new_json_len, 0x4E4F534A) # 'JSON'
    bin_chunk_header = struct.pack('<II', new_bin_len, 0x004E4942)  # 'BIN\x00'

    output_bytes = header + json_chunk_header + new_json_bytes + bin_chunk_header + bin_bytes

    with open(glb_path, 'wb') as f:
        f.write(output_bytes)

    print(f"Successfully embedded textures in {glb_path}! (New size: {new_total_len} bytes)")
    return True


if __name__ == '__main__':
    target_files = [
        "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/tree-large.glb",
        "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/tree-small.glb",
        "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/planter.glb",
        "D:/AOLMobileTechnologySolution/app/src/main/assets/models/suburban/fence-low.glb"
    ]

    success = True
    for glb in target_files:
        res = embed_textures_in_glb(glb)
        if not res:
            success = False

    if not success:
        sys.exit(1)
