from pathlib import Path

base_dir = Path("D:/AOLMobileTechnologySolution/app/src/main/assets/models")

specs = {
    1: ("suburban", ["tree-large.glb", "tree-small.glb", "planter.glb", "fence-low.glb", "fence-1x3.glb", "building-type-a.glb"]),
    2: ("hospital", ["bedSingle.glb", "desk.glb", "chair.glb", "cabinetBed.glb", "pottedPlant.glb", "trashcan.glb", "lampRoundFloor.glb", "cardboardBoxClosed.glb", "bench.glb"]),
    3: ("warehouse", ["box.glb", "box-large.glb", "barrel.glb", "workbench.glb", "resource-wood.glb", "resource-stone.glb", "chest.glb", "bucket.glb", "bottle.glb", "signpost.glb"]),
    4: ("forest", ["tree_fat.glb", "tree_oak.glb", "tree_tall.glb", "tree_thin.glb", "tree_small.glb", "log.glb", "log_large.glb", "stump_old.glb", "plant_bush.glb", "rock_tallA.glb", "fence_simple.glb"]),
    5: ("metro", ["track.glb", "railroad-straight.glb", "train-carriage-box.glb", "train-diesel-a.glb", "train-locomotive-a.glb", "spline-track-damaged.glb", "train-tram-modern.glb", "railroad-curve.glb"]),
    6: ("lab", ["bed-single.glb", "chair-armrest.glb", "chair-cushion.glb", "balcony-floor.glb", "balcony-rail.glb"]),
    7: ("graveyard", ["altar-stone.glb", "altar-wood.glb", "bench-damaged.glb", "bench.glb", "border-pillar.glb", "brick-wall.glb", "candle.glb", "candle-multiple.glb"]),
    8: ("harbor", ["barrel.glb", "boat-row-large.glb", "boat-row-small.glb", "cannon.glb", "cannon-mobile.glb", "chest.glb", "crate.glb", "crate-bottles.glb"]),
    9: ("ruined_city", ["building-a.glb", "building-b.glb", "building-c.glb", "building-d.glb", "building-e.glb", "detail-awning.glb", "detail-overhang.glb", "low-detail-building-a.glb"]),
    10: ("bunker", ["cables.glb", "corridor.glb", "corridor-corner.glb", "corridor-intersection.glb", "gate-door.glb", "gate-lasers.glb"])
}

all_ok = True
for lvl, (folder, files) in specs.items():
    fdir = base_dir / folder
    missing = [f for f in files if not (fdir / f).exists()]
    print(f"Level {lvl} [{folder}]: {len(files) - len(missing)}/{len(files)} files exist.")
    if missing:
        print(f"  MISSING: {missing}")
        all_ok = False

if all_ok:
    print("\n>>> ALL 10 LEVELS MODEL SPECS ARE 100% VERIFIED ON DISK! <<<")
else:
    print("\n>>> SOME SPECS ARE MISSING! <<<")
