#!/usr/bin/env python3
"""Stage original Eagler shaders and local vanilla skin fallbacks for packaging."""

import argparse
import shutil
from pathlib import Path


SKINS = (
    ("01.default_steve.png", "wide/steve.png"),
    ("02.default_alex.png", "slim/alex.png"),
    ("03.tennis_steve.png", "wide/steve.png"),
    ("04.tennis_alex.png", "slim/alex.png"),
    ("05.tuxedo_steve.png", "wide/steve.png"),
    ("06.tuxedo_alex.png", "slim/alex.png"),
    ("07.athlete_steve.png", "wide/steve.png"),
    ("08.athlete_alex.png", "slim/alex.png"),
    ("09.cyclist_steve.png", "wide/steve.png"),
    ("10.cyclist_alex.png", "slim/alex.png"),
    ("11.boxer_steve.png", "wide/steve.png"),
    ("12.boxer_alex.png", "slim/alex.png"),
    ("13.prisoner_steve.png", "wide/steve.png"),
    ("14.prisoner_alex.png", "slim/alex.png"),
    ("15.scottish_steve.png", "wide/steve.png"),
    ("16.scottish_alex.png", "slim/alex.png"),
    ("17.developer_steve.png", "wide/steve.png"),
    ("18.developer_alex.png", "slim/alex.png"),
    ("19.herobrine.png", "wide/steve.png"),
    ("20.notch.png", "wide/steve.png"),
    ("21.creeper.png", "wide/steve.png"),
    ("22.zombie.png", "wide/steve.png"),
    ("23.pig.png", "wide/steve.png"),
    ("24.mooshroom.png", "wide/steve.png"),
)


def copy_if_missing(source: Path, destination: Path) -> bool:
    if destination.exists():
        return False
    destination.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, destination)
    return True


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path, help="Tracked Eagler resource source directory")
    parser.add_argument("assets", type=Path, help="Local vanilla assets root")
    args = parser.parse_args()

    eagler_root = args.assets / "eagler"
    copied = 0
    for source in args.source.rglob("*"):
        if source.is_file():
            relative = source.relative_to(args.source)
            destination = eagler_root / relative
            destination.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(source, destination)
            copied += 1

    skins_root = eagler_root / "skins"
    vanilla_skins = args.assets / "minecraft" / "textures" / "entity" / "player"
    for filename, vanilla_skin in SKINS:
        source = vanilla_skins / vanilla_skin
        if not source.is_file():
            raise FileNotFoundError(f"Required local vanilla skin is missing: {source}")
        copied += copy_if_missing(source, skins_root / filename)

    print(f"Prepared {copied} local Eagler resources under {eagler_root}")


if __name__ == "__main__":
    main()
