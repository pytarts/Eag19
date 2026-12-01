#!/usr/bin/env python3
"""Package a vanilla data ZIP as an Eaglercraft EPK resource pack."""

import argparse
import binascii
import struct
import zipfile
from pathlib import Path, PurePosixPath


EPK_HEADER = b"EAGPKG$$"
EPK_FOOTER = b":::YEE:>"
EPK_VERSION = b"ver2.0"
EPK_RESOURCE_TYPE = b"epk/resources"


def ascii_field(value: bytes) -> bytes:
    if len(value) > 255:
        raise ValueError(f"EPK name exceeds 255 bytes: {value!r}")
    return bytes((len(value),)) + value


def file_record(name: bytes, content: bytes) -> bytes:
    if not name or len(name) > 255:
        raise ValueError(f"Invalid EPK resource name: {name!r}")
    payload_length = len(content) + 5
    return b"".join(
        (
            b"FILE",
            ascii_field(name),
            struct.pack(">I", payload_length),
            struct.pack(">I", binascii.crc32(content) & 0xFFFFFFFF),
            content,
            b":>",
        )
    )


def package_data(source: Path, destination: Path) -> int:
    resources: list[tuple[bytes, bytes]] = []
    with zipfile.ZipFile(source) as archive:
        for item in archive.infolist():
            path = PurePosixPath(item.filename)
            if item.is_dir() or not item.filename.startswith("data/"):
                continue
            if path.is_absolute() or ".." in path.parts:
                raise ValueError(f"Unsafe resource path in ZIP: {item.filename}")
            name = item.filename.encode("ascii")
            resources.append((name, archive.read(item)))

    if not resources:
        raise ValueError(f"No data/ resources found in {source}")
    resources.sort(key=lambda entry: entry[0])

    comment = b"Generated from the Minecraft 1.19.4 vanilla data archive"
    if len(comment) > 0xFFFF:
        raise ValueError("EPK comment is too long")

    blocks = bytearray()
    blocks.extend(b"HEAD")
    blocks.extend(ascii_field(b"file-type"))
    blocks.extend(struct.pack(">I", len(EPK_RESOURCE_TYPE)))
    blocks.extend(EPK_RESOURCE_TYPE)
    blocks.extend(b">")
    for name, content in resources:
        blocks.extend(file_record(name, content))
    blocks.extend(b"END$")

    header = b"".join(
        (
            EPK_HEADER,
            ascii_field(EPK_VERSION),
            ascii_field(b"data.epk"),
            struct.pack(">H", len(comment)),
            comment,
            struct.pack(">Q", 0),
            struct.pack(">I", len(resources) + 1),
            b"0",
        )
    )
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_bytes(header + blocks + EPK_FOOTER)
    return len(resources)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path, help="Minecraft vanilla data ZIP")
    parser.add_argument("destination", type=Path, help="Output EPK file")
    args = parser.parse_args()
    count = package_data(args.source, args.destination)
    print(f"Packaged {count} data resources into {args.destination}")


if __name__ == "__main__":
    main()
