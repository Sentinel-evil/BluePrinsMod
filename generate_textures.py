import os
import struct
import zlib
import json

# Adjust if you run the script from a different working directory
PROJECT_ROOT = r"D:\Projects\BluePrinsMod"
MODID = "blueprintscustomscripted"

TEX_ITEM_DIR = os.path.join(PROJECT_ROOT, "src", "main", "resources", "assets", MODID, "textures", "item")
MODEL_ITEM_DIR = os.path.join(PROJECT_ROOT, "src", "main", "resources", "assets", MODID, "models", "item")

os.makedirs(TEX_ITEM_DIR, exist_ok=True)
os.makedirs(MODEL_ITEM_DIR, exist_ok=True)

def save_16x16_png(filepath, grid, palette):
    """Writes a 16x16 RGBA PNG file using only Python's standard library."""
    raw_data = bytearray()
    for row in grid:
        raw_data.append(0)  # Filter type 0 (None)
        for char in row:
            r, g, b, a = palette.get(char, (0, 0, 0, 0))
            raw_data.extend((r, g, b, a))

    def make_chunk(chunk_type, data):
        chunk = struct.pack(">I", len(data)) + chunk_type + data
        crc = zlib.crc32(chunk_type + data) & 0xFFFFFFFF
        return chunk + struct.pack(">I", crc)

    png = bytearray(b"\x89PNG\r\n\x1a\n")
    ihdr = struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0)  # 16x16, 8-bit RGBA
    png.extend(make_chunk(b"IHDR", ihdr))
    png.extend(make_chunk(b"IDAT", zlib.compress(bytes(raw_data), 9)))
    png.extend(make_chunk(b"IEND", b""))

    with open(filepath, "wb") as f:
        f.write(png)
    print(f"Created texture: {filepath}")

# Color Palettes (R, G, B, A)
PALETTE = {
    ".": (0, 0, 0, 0),          # Transparent
    # Blueprint colors (Deep industrial blue paper, cyan grid/lines, white border)
    "B": (18, 42, 94, 255),     # Dark Blueprint Border
    "b": (33, 78, 168, 255),    # Blueprint Paper Fill
    "c": (77, 166, 255, 255),   # Cyan Grid / Technical Lines
    "w": (235, 245, 255, 255),  # White Schematic Highlights
    "r": (212, 175, 55, 255),   # Gold / Brass Roll Seal
    # Sketch colors (Warm parchment, charcoal pencil lines)
    "P": (120, 92, 58, 255),    # Parchment Dark Edge
    "p": (222, 198, 155, 255),  # Parchment Fill
    "l": (200, 172, 125, 255),  # Parchment Shading
    "g": (75, 70, 65, 255),     # Charcoal Sketch Lines
    # Ruined Sketch colors (Charred/darkened edges, torn holes, smudged ink)
    "D": (65, 52, 40, 255),     # Dark Torn Edge
    "d": (150, 132, 105, 255),  # Dirty/Smudged Paper
    "s": (95, 85, 72, 255),     # Ash / Ink Smudge
    # Engineer Badge (Brass gear + glowing cyan core)
    "G": (110, 75, 20, 255),    # Dark Brass Outline
    "y": (215, 165, 50, 255),   # Brass Metal
    "Y": (250, 220, 110, 255),  # Bright Gold Highlight
    "C": (40, 210, 240, 255),   # Glowing Cyan Core
}

# 1. BLUEPRINT (16x16 Rolled & Unfurled Industrial Schematic)
BLUEPRINT_GRID = [
    "................",
    "..BBBBBBBBBBB...",
    ".BcccccccccccB..",
    ".BcbbbbbbbbbcB..",
    "..BbbwwwwwbbcB..",
    "..BbbwbbbwbbcB..",
    "..BbbwbwbbbbcB..",
    "..BbbwwwwwbbcB..",
    "..BbbbbbbbbbcB..",
    "..BbbwcccwbbcB..",
    "..BbbbbbbbbbcB..",
    "..BcccccccccrB..",
    ".BbbbbbbbbbbrrB.",
    ".BcccccccccccB..",
    "..BBBBBBBBBBB...",
    "................",
]

# 2. SKETCH (16x16 Hand-Drawn Parchment Sheet)
SKETCH_GRID = [
    "................",
    "...PPPPPPPPPP...",
    "..PppppppppppP..",
    "..PplllllllppP..",
    "..PpgggggggppP..",
    "..PpgpppppgppP..",
    "..PpgppgppgppP..",
    "..PpgpppppgppP..",
    "..PpgggggggppP..",
    "..PppppppppppP..",
    "..PpgggpggpppP..",
    "..PppppppppppP..",
    "..PplllllllppP..",
    "...PPPPPPPPPP...",
    "................",
    "................",
]

# 3. RUINED SKETCH (16x16 Torn, Crinkled & Smudged Sketch)
RUINED_SKETCH_GRID = [
    "................",
    "...DDDD..DDD....",
    "..DddddDDdddD...",
    "..DdsddddddsdD..",
    "...DssddddssdD..",
    "..Ddddd..ddddD..",
    "..Dddss..ssddD..",
    "...DddddddddD...",
    "..DdsddddddsdD..",
    "..DddddsddddD...",
    "...DDddDddddD...",
    "....DddD.DDD....",
    ".....DD.........",
    "................",
    "................",
    "................",
]

# 4. BLUEPRINT SCRAP (16x16 Torn Fragment with Glowing Insight Corner)
BLUEPRINT_SCRAP_GRID = [
    "................",
    "................",
    "....BBBB..BB....",
    "...BccccBBccB...",
    "..BcbbbbbbbbcB..",
    "..BcbwwccwbbcB..",
    "...Bbwb..wbbB...",
    "..BcbwwccwbbB...",
    "..BcbbbbbbbbB...",
    "...BcccBbbbbB...",
    "....BBB.BccB....",
    ".........BB.....",
    "................",
    "................",
    "................",
    "................",
]

# 5. ENGINEER BADGE (16x16 Brass Cogwheel Emblem with Cyan Core)
ENGINEER_BADGE_GRID = [
    "................",
    "......GGGG......",
    ".....GYYYYG.....",
    "...GGyyyyyyGG...",
    "..GYYyGGGGyYYG..",
    "..GyyGCCCCGyyG..",
    ".GYyyGCwwCGyyYG.",
    ".GYyyGCwwCGyyYG.",
    ".GYyyGCCCCGyyYG.",
    "..GyyGGGGGGyyG..",
    "..GYYyyyyyyYYG..",
    "...GGyyyyyyGG...",
    ".....GyyyyG.....",
    "......GGGG......",
    "................",
    "................",
]

textures = {
    "blueprint": BLUEPRINT_GRID,
    "sketch": SKETCH_GRID,
    "ruined_sketch": RUINED_SKETCH_GRID,
    "blueprint_scrap": BLUEPRINT_SCRAP_GRID,
    "engineer_badge": ENGINEER_BADGE_GRID,
}

# Generate the 5 PNG files and their matching models/item/*.json files
for name, grid in textures.items():
    png_path = os.path.join(TEX_ITEM_DIR, f"{name}.png")
    save_16x16_png(png_path, grid, PALETTE)

    model_path = os.path.join(MODEL_ITEM_DIR, f"{name}.json")
    model_json = {
        "parent": "minecraft:item/generated",
        "textures": {
            "layer0": f"{MODID}:item/{name}"
        }
    }
    with open(model_path, "w", encoding="utf-8") as f:
        json.dump(model_json, f, indent=2)
    print(f"Updated item model: {model_path}")

# Also ensure block item models exist in models/item/
for block_name in ["drafting_table", "drafting_pedestal"]:
    bmodel_path = os.path.join(MODEL_ITEM_DIR, f"{block_name}.json")
    with open(bmodel_path, "w", encoding="utf-8") as f:
        json.dump({"parent": f"{MODID}:block/{block_name}"}, f, indent=2)
    print(f"Verified block-item model: {bmodel_path}")

print("\nAll 5 custom 16x16 item textures and item models are ready!")