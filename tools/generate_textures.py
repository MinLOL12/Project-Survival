#!/usr/bin/env python3
"""
Generate pixel-art textures for Project Survival.

Creates 16x16 item textures and 32x32 block textures in a chunky
pixel-art style. Minecraft renders these at low resolution, so the
art is drawn one-pixel-per-texel against a fully transparent
background.

Block texture layout matches the GeckoLib .geo.json UV regions:
  - realistic_campfire.geo.json
        base cube: 14x3x14, uv [0,0]  -> cols 0..13, rows 0..2
        flame cube: 4x8x4,  uv [0,18] -> cols 0..3,  rows 18..25
  - cooking_pot.geo.json
        pot cube:  12x9x12, uv [0,0]  -> cols 0..11, rows 0..8
        steam cube: 2x5x2,  uv [0,22] -> cols 0..1,  rows 22..26

The rest of each 32x32 texture is unused, but we keep it transparent
to save VRAM and avoid sampling artifacts on adjacent faces.
"""
from PIL import Image, ImageDraw

ITEM_SIZE = 16
BLOCK_SIZE = 32

TRANSPARENT = (0, 0, 0, 0)


def new_image(size):
    return Image.new("RGBA", (size, size), TRANSPARENT)


def px(draw, x, y, color):
    draw.point((x, y), fill=color)


# ---------------------------------------------------------------------------
# Item: Bandage
# A roll of white cloth wrapped with a red cross detail and a folded tail.
# ---------------------------------------------------------------------------
def make_bandage():
    img = new_image(ITEM_SIZE)
    d = ImageDraw.Draw(img)

    white = (235, 235, 232, 255)
    white_shade = (200, 200, 196, 255)
    white_dark = (155, 155, 152, 255)
    red = (188, 38, 38, 255)
    red_dark = (140, 22, 22, 255)
    outline = (60, 60, 60, 255)

    # Roll body: 12x8 horizontal cylinder, rows 5-12
    for x in range(2, 14):
        px(d, x, 5, outline)
    for y in range(6, 12):
        px(d, 2, y, outline)
        px(d, 13, y, outline)
    px(d, 2, 12, outline)
    for x in range(3, 13):
        px(d, x, 12, outline)
    # Inside fill
    for y in range(6, 12):
        for x in range(3, 13):
            px(d, x, y, white)
    # Coil lines (horizontal stripes to suggest wrapped layers)
    for x in range(3, 13):
        px(d, x, 7, white_shade)
        px(d, x, 10, white_shade)
    # Top/bottom rim shadow
    for x in range(3, 13):
        px(d, x, 6, white_shade)
        px(d, x, 11, white_dark)
    # Center vertical red cross band
    for y in range(6, 12):
        px(d, 7, y, red)
        px(d, 8, y, red)
    # Cross horizontal cap (slight darker)
    px(d, 7, 5, red_dark)
    px(d, 8, 5, red_dark)
    px(d, 7, 12, red_dark)
    px(d, 8, 12, red_dark)

    # Folded tail trailing off the right end
    px(d, 14, 7, white)
    px(d, 14, 8, white)
    px(d, 15, 8, white)
    px(d, 15, 9, white_shade)

    return img


# ---------------------------------------------------------------------------
# Item: Splint
# Two wooden sticks bound by a bandage wrap.
# ---------------------------------------------------------------------------
def make_splint():
    img = new_image(ITEM_SIZE)
    d = ImageDraw.Draw(img)

    wood = (155, 110, 60, 255)
    wood_dark = (105, 72, 35, 255)
    wood_light = (195, 150, 95, 255)
    cloth = (230, 230, 225, 255)
    cloth_shade = (180, 180, 175, 255)
    outline = (40, 30, 20, 255)

    # First stick (top half), runs from (2,4) to (13,5)
    for x in range(2, 14):
        px(d, x, 4, wood_light)
        px(d, x, 5, wood)
    # Round end caps
    px(d, 2, 6, wood)
    px(d, 13, 6, wood)
    # Outline
    for x in range(2, 14):
        px(d, x, 3, outline)
    for x in range(2, 14):
        px(d, x, 6, wood_dark)
    px(d, 2, 4, outline)
    px(d, 2, 5, outline)
    px(d, 13, 4, outline)
    px(d, 13, 5, outline)

    # Second stick (bottom half), runs from (2,10) to (13,11)
    for x in range(2, 14):
        px(d, x, 10, wood)
        px(d, x, 11, wood_light)
    for x in range(2, 14):
        px(d, x, 9, wood_dark)
    for x in range(2, 14):
        px(d, x, 12, outline)
    px(d, 2, 10, outline)
    px(d, 2, 11, outline)
    px(d, 13, 10, outline)
    px(d, 13, 11, outline)

    # Cloth wraps binding the two sticks (vertical bands across center)
    for cx in (5, 6, 9, 10):
        for y in range(6, 10):
            px(d, cx, y, cloth)
        px(d, cx, 5, cloth_shade)
        px(d, cx, 9, cloth_shade)
    # Tiny knot detail
    px(d, 6, 7, cloth_shade)
    px(d, 10, 8, cloth_shade)

    return img


# ---------------------------------------------------------------------------
# Item: Clean Water Bottle
# Glass bottle with transparent-cyan water, cap on top.
# ---------------------------------------------------------------------------
def make_clean_water_bottle():
    img = new_image(ITEM_SIZE)
    d = ImageDraw.Draw(img)

    glass_outline = (90, 110, 130, 255)
    glass = (190, 220, 235, 255)
    glass_hi = (230, 245, 252, 255)
    water = (60, 150, 210, 255)
    water_hi = (110, 200, 245, 255)
    water_shade = (30, 100, 160, 255)
    cap = (90, 60, 30, 255)
    cap_hi = (130, 90, 50, 255)

    # Cap (top)
    for x in range(6, 11):
        px(d, x, 2, cap_hi)
    for x in range(6, 11):
        px(d, x, 3, cap)
    for x in range(6, 11):
        px(d, x, 4, cap)
    px(d, 5, 2, cap)
    px(d, 5, 3, cap)
    px(d, 11, 2, cap)
    px(d, 11, 3, cap)

    # Neck (narrower)
    for y in range(4, 6):
        for x in range(6, 11):
            px(d, x, y, glass_outline)
    for y in range(4, 6):
        for x in range(7, 10):
            px(d, x, y, water)

    # Body outline
    for y in range(6, 14):
        px(d, 4, y, glass_outline)
        px(d, 12, y, glass_outline)
    for x in range(4, 13):
        px(d, x, 6, glass_outline)
        px(d, x, 13, glass_outline)

    # Glass interior fill
    for y in range(7, 13):
        for x in range(5, 12):
            px(d, x, y, glass)

    # Water inside (filled to the brim, clean blue)
    for y in range(7, 13):
        for x in range(5, 12):
            px(d, x, y, water)
    px(d, 6, 8, water_hi)
    px(d, 7, 8, water_hi)
    px(d, 6, 9, water_hi)
    px(d, 11, 10, water_shade)
    px(d, 11, 11, water_shade)
    px(d, 10, 12, water_shade)
    for x in range(5, 12):
        px(d, x, 7, water_hi)
    px(d, 5, 8, glass_hi)
    px(d, 5, 9, glass_hi)
    px(d, 5, 10, glass)
    px(d, 7, 2, cap_hi)
    return img


# ---------------------------------------------------------------------------
# Item: Dirty Water Bottle
# Same shape as clean bottle, but with murky brown water and a crack.
# ---------------------------------------------------------------------------
def make_dirty_water_bottle():
    img = new_image(ITEM_SIZE)
    d = ImageDraw.Draw(img)

    glass_outline = (90, 110, 130, 255)
    glass = (190, 220, 235, 255)
    glass_hi = (230, 245, 252, 255)
    mud = (110, 80, 35, 255)
    mud_dark = (70, 45, 15, 255)
    mud_hi = (150, 115, 55, 255)
    sludge = (60, 40, 15, 255)
    cap = (90, 60, 30, 255)
    cap_hi = (130, 90, 50, 255)

    for x in range(6, 11):
        px(d, x, 2, cap_hi)
    for x in range(6, 11):
        px(d, x, 3, cap)
    for x in range(6, 11):
        px(d, x, 4, cap)
    px(d, 5, 2, cap)
    px(d, 5, 3, cap)
    px(d, 11, 2, cap)
    px(d, 11, 3, cap)

    for y in range(4, 6):
        for x in range(6, 11):
            px(d, x, y, glass_outline)
    for y in range(4, 6):
        for x in range(7, 10):
            px(d, x, y, mud)

    for y in range(6, 14):
        px(d, 4, y, glass_outline)
        px(d, 12, y, glass_outline)
    for x in range(4, 13):
        px(d, x, 6, glass_outline)
        px(d, x, 13, glass_outline)

    for y in range(7, 13):
        for x in range(5, 12):
            px(d, x, y, glass)

    for y in range(7, 13):
        for x in range(5, 12):
            px(d, x, y, mud)
    px(d, 6, 8, mud_hi)
    px(d, 7, 8, mud_hi)
    px(d, 6, 9, mud_hi)
    px(d, 11, 10, mud_dark)
    px(d, 11, 11, mud_dark)
    px(d, 10, 12, mud_dark)
    px(d, 8, 9, sludge)
    px(d, 9, 10, sludge)
    px(d, 7, 11, sludge)
    px(d, 10, 8, mud_dark)
    for x in range(5, 12):
        px(d, x, 7, mud_hi)
    px(d, 5, 8, glass_hi)
    px(d, 5, 9, glass_hi)
    px(d, 5, 10, glass)
    px(d, 10, 7, glass_outline)
    px(d, 11, 8, glass_outline)
    px(d, 10, 9, glass_outline)
    return img


# ---------------------------------------------------------------------------
# Block: Realistic Campfire (32x32)
# UV mapping from realistic_campfire.geo.json:
#   - base cube 14x3x14 uses texture region (0,0)..(14,3)
#   - flame cube 4x8x4 uses texture region (0,18)..(4,26)
# Each face of a cube stretches its region to fit, so a 14-wide front
# of the base shows the 14x3 region stretched horizontally, while a
# 3-tall side shows the same region stretched vertically.
# We draw a small 14x3 horizontal log pattern + a 4x8 flame illustration
# and leave the rest transparent.
# ---------------------------------------------------------------------------
def make_realistic_campfire():
    img = new_image(BLOCK_SIZE)
    d = ImageDraw.Draw(img)

    # Palette
    bark = (45, 25, 12, 255)
    log = (120, 80, 40, 255)
    log_light = (170, 120, 70, 255)
    log_dark = (75, 45, 20, 255)
    char = (25, 12, 5, 255)
    ember_red = (220, 80, 30, 255)
    ember_orange = (255, 160, 50, 255)
    ember_yellow = (255, 220, 120, 255)
    flame_red = (200, 50, 25, 255)
    flame_orange = (255, 130, 40, 255)
    flame_yellow = (255, 210, 90, 255)
    flame_white = (255, 245, 210, 255)

    # ---- Base region: 14 cols x 3 rows starting at (0,0) ----
    # We draw a small "log pile from the side" - one big log across,
    # with two short end-caps on the right.
    #
    # 14 columns, 3 rows. Looks like a log seen from the side.
    for x in range(0, 14):
        # Top row: log highlight
        px(d, x, 0, log_light)
    for x in range(0, 14):
        # Middle row: log body
        px(d, x, 1, log)
    for x in range(0, 14):
        # Bottom row: log shadow / bark
        px(d, x, 2, log_dark)

    # Bark lines / wood grain
    for x in range(0, 14, 3):
        px(d, x, 0, log)
        px(d, x + 1, 2, bark)
    # End caps
    px(d, 0, 0, log_dark)
    px(d, 13, 0, log_dark)
    px(d, 0, 2, bark)
    px(d, 13, 2, bark)
    # Char mark
    px(d, 6, 1, char)
    px(d, 9, 1, char)
    # A couple of glowing embers showing through
    px(d, 4, 1, ember_red)
    px(d, 10, 1, ember_orange)

    # ---- Flame region: 4 cols x 8 rows starting at (0,18) ----
    # A simple vertical flame tongue filling the 4x8 area.
    # Row layout (top -> bottom):
    #   18: . . T .   (tip)
    #   19: . T T .
    #   20: T T T T   (widening)
    #   21: T Y Y T
    #   22: T Y W Y
    #   23: T Y Y T
    #   24: T O O T
    #   25: R R R R   (base)
    flame = [
        # (col, row, color)
        (1, 18, flame_red),
        (2, 18, flame_orange),
        (0, 19, flame_red), (1, 19, flame_orange), (2, 19, flame_orange), (3, 19, flame_red),
        (0, 20, flame_red), (1, 20, flame_orange), (2, 20, flame_orange), (3, 20, flame_red),
        (0, 21, flame_orange), (1, 21, flame_yellow), (2, 21, flame_yellow), (3, 21, flame_orange),
        (0, 22, flame_orange), (1, 22, flame_yellow), (2, 22, flame_white),  (3, 22, flame_yellow),
        (0, 23, flame_orange), (1, 23, flame_yellow), (2, 23, flame_yellow), (3, 23, flame_orange),
        (0, 24, flame_red),    (1, 24, flame_orange), (2, 24, flame_orange), (3, 24, flame_red),
        (0, 25, ember_red),    (1, 25, ember_red),    (2, 25, ember_red),    (3, 25, ember_red),
    ]
    for (x, y, c) in flame:
        px(d, x, y, c)
    # Glowing core spot
    px(d, 2, 22, flame_white)

    return img


# ---------------------------------------------------------------------------
# Block: Cooking Pot (32x32)
# UV mapping from cooking_pot.geo.json:
#   - pot cube 12x9x12 uses texture region (0,0)..(12,9)
#   - steam cube 2x5x2 uses texture region (0,22)..(2,27)
# 12x9 is the side face of the pot; steam is a 2x5 vertical wisp.
# ---------------------------------------------------------------------------
def make_cooking_pot():
    img = new_image(BLOCK_SIZE)
    d = ImageDraw.Draw(img)

    # Iron pot palette
    iron = (75, 75, 80, 255)
    iron_mid = (110, 110, 110, 255)
    iron_hi = (165, 165, 165, 255)
    iron_dark = (40, 40, 45, 255)
    rim = (30, 30, 35, 255)
    water = (60, 90, 130, 255)
    water_hi = (110, 150, 195, 255)
    water_shade = (30, 55, 90, 255)
    steam = (220, 225, 230, 255)
    steam_hi = (250, 252, 255, 255)
    steam_shade = (170, 178, 188, 255)

    # ---- Pot region: 12 cols x 9 rows starting at (0,0) ----
    # Row layout:
    #   0: rim top
    #   1: water surface
    #   2: pot body
    #   3: pot body
    #   4: pot body
    #   5: pot body
    #   6: pot body
    #   7: pot body
    #   8: base
    #
    # Pot is 12 wide, 9 tall in this view (the side of a 12x9x12 box).

    # Rim (row 0)
    for x in range(0, 12):
        px(d, x, 0, rim)
    for x in range(0, 12):
        px(d, x, 1, iron_hi)

    # Water surface (visible inside the rim)
    for x in range(0, 12):
        px(d, x, 1, iron_hi)
    # We'll show water in row 1 as a sliver between the rim's left/right edges
    for x in range(2, 10):
        px(d, x, 1, water_shade)
    for x in range(2, 10):
        px(d, x, 2, water)
    # Water highlight
    px(d, 3, 2, water_hi)
    px(d, 4, 2, water_hi)
    px(d, 7, 2, water_hi)
    # Water shadow
    px(d, 9, 2, water_shade)

    # Pot body (rows 3..7) - iron
    for y in range(3, 8):
        for x in range(0, 12):
            px(d, x, y, iron)
    # Highlight column (left)
    px(d, 1, 3, iron_hi)
    px(d, 1, 4, iron_hi)
    px(d, 2, 3, iron_mid)
    px(d, 2, 4, iron_mid)
    px(d, 1, 5, iron_mid)
    px(d, 2, 5, iron_mid)
    # Shadow column (right)
    px(d, 10, 3, iron_mid)
    px(d, 9, 3, iron_dark)
    px(d, 10, 4, iron_dark)
    px(d, 10, 5, iron_dark)
    px(d, 10, 6, iron_dark)
    px(d, 9, 6, iron_mid)
    px(d, 10, 7, iron_dark)
    # Rivets (dark spots)
    px(d, 0, 4, rim)
    px(d, 11, 4, rim)
    px(d, 0, 6, rim)
    px(d, 11, 6, rim)

    # Base (row 8) - iron dark
    for x in range(0, 12):
        px(d, x, 8, iron_dark)
    px(d, 0, 8, rim)
    px(d, 11, 8, rim)

    # Left handle bump
    px(d, 0, 3, iron_hi)
    px(d, 0, 5, iron_mid)
    px(d, 0, 7, iron_dark)
    # Right handle bump
    px(d, 11, 3, iron_hi)
    px(d, 11, 5, iron_mid)
    px(d, 11, 7, iron_dark)

    # ---- Steam region: 2 cols x 5 rows starting at (0,22) ----
    # A wisp of steam rising. 2 wide x 5 tall.
    steam_pixels = [
        (0, 22, steam),
        (1, 22, steam_hi),
        (0, 23, steam_hi),
        (1, 23, steam),
        (0, 24, steam),
        (1, 24, steam_shade),
        (0, 25, steam_shade),
        (1, 25, steam),
        (0, 26, steam),
        (1, 26, steam_hi),
    ]
    for (x, y, c) in steam_pixels:
        px(d, x, y, c)

    return img


def main():
    out_dir = "/home/user/Project-Survival/src/main/resources/assets/project_survival/textures"

    items = {
        "item/bandage.png": make_bandage(),
        "item/splint.png": make_splint(),
        "item/clean_water_bottle.png": make_clean_water_bottle(),
        "item/dirty_water_bottle.png": make_dirty_water_bottle(),
    }
    blocks = {
        "block/realistic_campfire.png": make_realistic_campfire(),
        "block/cooking_pot.png": make_cooking_pot(),
    }

    for rel, img in items.items():
        path = f"{out_dir}/{rel}"
        img.save(path)
        print(f"Wrote {path} ({img.size[0]}x{img.size[1]})")

    for rel, img in blocks.items():
        path = f"{out_dir}/{rel}"
        img.save(path)
        print(f"Wrote {path} ({img.size[0]}x{img.size[1]})")


if __name__ == "__main__":
    main()
