from pathlib import Path

base_dir = Path("D:/AOLMobileTechnologySolution/app/src/main/assets/models")

folders = ["lab", "graveyard", "harbor", "ruined_city", "bunker"]

for f in folders:
    fdir = base_dir / f
    glbs = sorted([p.name for p in fdir.glob("*.glb")])
    print(f"=== {f} ({len(glbs)} files) ===")
    print(glbs[:15])
    print()
