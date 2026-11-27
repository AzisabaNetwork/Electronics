"""Reapply the Electronics GUI layout with Python 3 and no dependencies.

Run python scripts/update_gui_textures.py. This edits the checked-in PNGs
in place. Its PNG reader expects the unfiltered RGBA format written here.
"""

import json
from pathlib import Path
from struct import pack, unpack
from zlib import compress, crc32, decompress


PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
TEXTURES = (
    Path(__file__).resolve().parents[1]
    / "resource-pack/assets/electronics/textures/gui"
)

# Silhouettes from the idle and active vanilla furnace textures.
FURNACE_FLAME = (
    ".#.........#..",
    ".##...#...###.",
    "..#...#...#.#.",
    ".###..##..##..",
    ".###...#..##..",
    ".###..###.###.",
    "####..###.###.",
    "####.####.####",
    "###..####..###",
    "###..####.####",
    "####.###..####",
    ".###.###..###.",
    "####.####.###.",
    ".###..###..###",
)


def read_png(path):
    data = path.read_bytes()
    if not data.startswith(PNG_SIGNATURE):
        raise ValueError(f"{path.name} is not a PNG")

    width, height, depth, color, compression, filtering, interlace = unpack(
        ">IIBBBBB", data[16:29]
    )
    if (depth, color, compression, filtering, interlace) != (8, 6, 0, 0, 0):
        raise ValueError(f"{path.name} must be a non-interlaced 8-bit RGBA PNG")

    compressed = bytearray()
    cursor = len(PNG_SIGNATURE)
    while cursor < len(data):
        size, kind = unpack(">I4s", data[cursor:cursor + 8])
        if kind == b"IDAT":
            compressed.extend(data[cursor + 8:cursor + 8 + size])
        cursor += 12 + size

    pixels = decompress(compressed)
    stride = 1 + width * 4
    if len(pixels) != stride * height or any(pixels[::stride]):
        raise ValueError(f"{path.name} must contain unfiltered scanlines")
    return [
        bytearray(pixels[offset + 1:offset + stride])
        for offset in range(0, len(pixels), stride)
    ]


def png_chunk(kind, data):
    return pack(">I", len(data)) + kind + data + pack(">I", crc32(kind + data))


def write_png(path, rows):
    width, height = len(rows[0]) // 4, len(rows)
    header = pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0)
    pixels = b"".join(b"\x00" + row for row in rows)
    path.write_bytes(
        PNG_SIGNATURE
        + png_chunk(b"IHDR", header)
        + png_chunk(b"IDAT", compress(pixels))
        + png_chunk(b"IEND", b"")
    )


def paint(rows, x, y, width, height, color):
    span = bytes.fromhex(color) * width
    for row in rows[y:y + height]:
        row[x * 4:(x + width) * 4] = span


def cut_out(rows, x, y, silhouette):
    for dy, line in enumerate(silhouette):
        for dx, pixel in enumerate(line):
            if pixel == "#":
                paint(rows, x + dx, y + dy, 1, 1, "00000000")


def gauge_atlas(name, first_glyph, ascent, columns, row_count):
    fill = read_png(TEXTURES / f"{name}_energy_gauge_fill.png")
    width, height = len(fill[0]) // 4, len(fill)
    assert columns * row_count == width - 4
    atlas = [bytearray(width * columns * 4) for _ in range(height * row_count)]
    chars = []
    for row in range(row_count):
        glyphs = []
        for column in range(columns):
            index = row * columns + column
            glyphs.append(chr(first_glyph + index))
            left = column * width * 4
            right = left + (index + 3) * 4
            for y, scanline in enumerate(fill):
                atlas[row * height + y][left:right] = scanline[:right - left]
        chars.append("".join(glyphs))

    file = f"{name}_energy_gauge_steps.png"
    write_png(TEXTURES / file, atlas)
    return {
        "type": "bitmap",
        "file": f"electronics:gui/{file}",
        "ascent": ascent,
        "height": height,
        "chars": chars,
    }


def write_gauge_assets():
    assets = TEXTURES.parents[1]
    font_path = assets / "font/gui.json"
    font = json.loads(font_path.read_text(encoding="utf-8"))
    generated = (
        gauge_atlas("generator", 0xE100, -25, 10, 3),
        gauge_atlas("energy_cube", 0xE140, -7, 8, 7),
    )
    files = {provider["file"] for provider in generated}
    font["providers"] = [
        provider for provider in font["providers"] if provider.get("file") not in files
    ]
    font["providers"].extend(generated)
    font_path.write_text(json.dumps(font, indent=2) + "\n", encoding="utf-8")

    texture = assets / "textures/item/transparent.png"
    texture.parent.mkdir(parents=True, exist_ok=True)
    write_png(texture, [bytearray(16 * 4) for _ in range(16)])


def main():
    generator_path = TEXTURES / "generator.png"
    cube_path = TEXTURES / "energy_cube.png"
    generator = read_png(generator_path)
    cube = read_png(cube_path)
    gauge = read_png(TEXTURES / "generator_energy_gauge_empty.png")

    # Remove the gauge from its previous position and clear the output frame.
    paint(generator, 78, 23, 34, 8, "202a35ff")
    paint(generator, 115, 30, 26, 26, "202a35ff")

    # Place the gauge in the output area, clear of the vanilla progress arrow.
    gauge_x, gauge_y = 111, 39
    for y, gauge_row in enumerate(gauge, start=gauge_y):
        start = gauge_x * 4
        generator[y][start:start + len(gauge_row)] = gauge_row

    # Keep the burn-time flame and cover the arrow behind the custom energy gauge.
    paint(generator, 56, 34, 14, 16, "202a35ff")
    paint(generator, 79, 32, 24, 19, "202a35ff")
    cut_out(generator, 56, 36, FURNACE_FLAME)

    # Leave the inventory label to the vanilla container screen.
    paint(generator, 5, 76, 166, 1, "1a232eff")
    paint(generator, 8, 75, 36, 5, "1a232eff")
    paint(cube, 8, 58, 36, 5, "1a232eff")
    paint(generator, 48, 77, 16, 1, "1a232eff")
    paint(cube, 48, 60, 16, 1, "1a232eff")

    # Clear all nine frames in the second machine row, above the player inventory.
    paint(cube, 6, 35, 164, 18, "1a232eff")
    paint(cube, 15, 23, 51, 5, "202a35ff")

    write_png(generator_path, generator)
    write_png(cube_path, cube)
    write_gauge_assets()


if __name__ == "__main__":
    main()
