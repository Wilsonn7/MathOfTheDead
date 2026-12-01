from pathlib import Path

base_dir = Path("D:/AOLMobileTechnologySolution/app/src/main/assets/models")

specs = {
    3: ("warehouse", ["box.glb", "box-large.glb", "barrel.glb", "workbench.glb", "resource-wood.glb", "resource-stone.glb", "chest.glb", "bucket.glb", "bottle.glb", "signpost.glb"]),
    4: ("forest", ["tree_fat.glb", "tree_oak.glb", "tree_tall.glb", "tree_thin.glb", "tree_small.glb", "log.glb", "log_large.glb", "stump_old.glb", "plant_bush.glb", "rock_tallA.glb", "fence_simple.glb"]),
    5: ("metro", ["track.glb", "railroad-straight.glb", "train-carriage-box.glb", "train-diesel-a.glb", "train-locomotive-a.glb", "spline-track-damaged.glb", "train-tram-modern.glb", "railroad-curve.glb"]),
    6: ("lab", ["vessel.glb", "vat.glb", "console.glb", "computer.glb", "doorway.glb", "wall.glb", "floor.glb", "table.glb", "chair.glb", "screen.glb"]),
    7: ("graveyard", ["tombstone-cross.glb", "tombstone-flat.glb", "torch.glb", "fence-iron.glb", "crypt.glb", "altar-stone.glb", "bench-damaged.glb", "coffin.glb"]),
    8: ("harbor", ["crate-military.glb", "barrel.glb", "container.glb", "anchor.glb", "cargo-pallet.glb", "boat-row-large.glb", "crane.glb", "cannon.glb"]),
    9: ("ruined_city", ["building-a.glb", "building-b.glb", "building-c.glb", "detail-awning.glb", "detail-overhang.glb", "low-detail-building-a.glb", "road-damaged.glb"]),
    10: ("bunker", ["bunker-wall.glb", "console.glb", "blast-door.glb", "corridor-corner.glb", "corridor-end.glb", "cables.glb", "terminal.glb"])
}

print("=== VERIFYING MODEL SPECS SAAT INI ===")
for lvl, (folder, files) in specs.items():
    fdir = base_dir / folder
    missing = [f for f in files if not (fdir / f).exists()]
    print(f"Level {lvl} [{folder}]: {len(files) - len(missing)}/{len(files)} files exist. Missing: {missing}")
