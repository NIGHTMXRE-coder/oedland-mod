"""Generates all textures and data files. Run from the project root: python3 tools/assets.py"""
import json, random
from pathlib import Path
from PIL import Image, ImageDraw

R = Path("src/main/resources")
A = R / "assets/glutland"
D = R / "data/glutland"
random.seed(2161)

def save(img, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)

def js(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, indent=2, ensure_ascii=False), encoding="utf-8")

def shade(c, d):
    return tuple(max(0, min(255, v + d)) for v in c[:3]) + (255,)

def noise(w, h, base, spread=12):
    img = Image.new("RGBA", (w, h))
    px = img.load()
    for x in range(w):
        for y in range(h):
            px[x, y] = shade(base, random.randint(-spread, spread))
    return img

def blotches(img, color, count, size):
    px = img.load()
    for _ in range(count):
        x, y = random.randrange(img.width), random.randrange(img.height)
        for _ in range(size):
            if 0 <= x < img.width and 0 <= y < img.height:
                px[x, y] = shade(color, random.randint(-10, 10))
            x += random.randint(-1, 1); y += random.randint(-1, 1)

# ---- heavy frame armour (128x64) ----
img = noise(128, 64, (98, 96, 78), 8)
d = ImageDraw.Draw(img)
for y in range(0, 64, 8):
    d.line([(0, y), (127, y)], fill=(52, 50, 42, 255))
    d.line([(0, y + 1), (127, y + 1)], fill=(130, 126, 104, 255))
for x in range(0, 128, 12):
    d.line([(x, 0), (x, 63)], fill=(60, 58, 48, 255))
    for y in range(4, 64, 8):
        d.point((x + 2, y), fill=(178, 170, 140, 255))
blotches(img, (128, 74, 36), 70, 14)
d.rectangle([96, 0, 111, 2], fill=(255, 150, 30, 255))
d.line([(96, 1), (111, 1)], fill=(255, 220, 120, 255))
d.rectangle([96, 4, 103, 7], fill=(60, 200, 240, 255))
d.rectangle([98, 5, 100, 6], fill=(220, 250, 255, 255))
save(img, A / "textures/models/armor/frame.png")

# ---- husks (64x64) ----
def husk(name, skin, rag, pants, eye):
    img = noise(64, 64, skin, 14)
    blotches(img, shade(skin, -38), 60, 9)
    blotches(img, (122, 58, 46), 18, 6)
    torso = noise(24, 16, rag, 10); blotches(torso, shade(rag, -30), 10, 8)
    img.paste(torso, (16, 16 + 0))
    legs = noise(12, 15, pants, 9); blotches(legs, skin, 4, 7)
    img.paste(legs, (0, 16))
    d = ImageDraw.Draw(img)
    for x in range(17, 40, 3):
        for y in range(27, 27 + random.randint(1, 5)):
            d.point((x, y), fill=shade(skin, -10))
    d.rectangle([8, 9, 9, 10], fill=(18, 12, 10, 255))
    d.rectangle([11, 9, 12, 10], fill=(18, 12, 10, 255))
    d.line([(9, 13), (12, 13)], fill=(40, 22, 18, 255))
    for x in (9, 11):
        d.point((x, 13), fill=(196, 180, 140, 255))
    save(img, A / f"textures/entity/{name}.png")
    eyes = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    e = ImageDraw.Draw(eyes)
    e.point((9, 10), fill=eye); e.point((11, 10), fill=eye)
    if name.startswith("glut"):
        for _ in range(45):
            x, y = random.randint(16, 39), random.randint(20, 31)
            e.point((x, y), fill=(150, 235, 60, 255))
    save(eyes, A / f"textures/entity/{name}_eyes.png")

husk("duerrling", (140, 112, 86), (88, 76, 60), (62, 58, 54), (255, 214, 120, 255))
husk("glutduerrling", (108, 128, 70), (66, 70, 44), (48, 52, 40), (210, 255, 90, 255))

# ---- rust tick ----
img = noise(64, 64, (116, 60, 30), 16)
blotches(img, (58, 30, 18), 60, 12)
blotches(img, (172, 102, 44), 30, 8)
d = ImageDraw.Draw(img)
for x in range(0, 40, 5):
    d.line([(x, 0), (x, 15)], fill=(52, 28, 16, 255))
d.point((5, 31), fill=(255, 190, 60, 255)); d.point((8, 31), fill=(255, 190, 60, 255))
save(img, A / "textures/entity/rostzecke.png")

# ---- slag brute (128x128) ----
img = noise(128, 128, (62, 56, 52), 12)
blotches(img, (34, 30, 28), 220, 18)
blotches(img, (96, 84, 72), 110, 10)
eyes = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
d, e = ImageDraw.Draw(img), ImageDraw.Draw(eyes)
for _ in range(34):
    x, y = random.randrange(0, 72), random.randrange(2, 46)
    for _ in range(random.randint(4, 11)):
        d.point((x, y), fill=(224, 96, 24, 255))
        e.point((x, y), fill=(190, 72, 14, 255))
        x += random.randint(-1, 1); y += 1
for box in ([58, 41, 59, 42], [64, 41, 65, 42]):
    d.rectangle(box, fill=(255, 176, 40, 255)); e.rectangle(box, fill=(255, 190, 60, 255))
for x in range(96, 108, 2):
    d.line([(x, 38), (x, 40)], fill=(206, 190, 150, 255))
save(img, A / "textures/entity/schlacker.png")
save(eyes, A / "textures/entity/schlacker_eyes.png")

# ---- blocks ----
def barrel_side():
    img = noise(16, 16, (86, 92, 52), 9)
    d = ImageDraw.Draw(img)
    for y in (1, 5, 11, 14):
        d.line([(0, y), (15, y)], fill=(46, 48, 34, 255))
    d.rectangle([5, 6, 10, 10], fill=(216, 186, 40, 255))
    for p in [(7, 7), (8, 7), (6, 9), (9, 9), (7, 8), (8, 8)]:
        d.point(p, fill=(28, 28, 20, 255))
    d.line([(12, 2), (12, 9)], fill=(150, 236, 60, 255)); d.point((13, 3), fill=(150, 236, 60, 255))
    return img

top = noise(16, 16, (78, 82, 50), 8)
d = ImageDraw.Draw(top)
d.ellipse([1, 1, 14, 14], outline=(44, 46, 32, 255))
d.ellipse([4, 4, 11, 11], fill=(120, 210, 46, 255))
d.ellipse([6, 6, 8, 8], fill=(196, 255, 110, 255))
save(barrel_side(), A / "textures/block/giftfass_side.png")
save(top, A / "textures/block/giftfass_top.png")

side = noise(16, 16, (104, 82, 58), 10)
d = ImageDraw.Draw(side)
d.rectangle([0, 0, 15, 3], fill=(96, 96, 96, 255))
d.line([(0, 3), (15, 3)], fill=(48, 48, 48, 255))
for x in (1, 14):
    d.line([(x, 4), (x, 15)], fill=(70, 70, 72, 255))
d.rectangle([4, 7, 11, 11], outline=(58, 44, 30, 255)); d.line([(7, 9), (8, 9)], fill=(180, 180, 170, 255))
bench_top = noise(16, 16, (112, 112, 108), 9)
d = ImageDraw.Draw(bench_top)
d.rectangle([0, 0, 15, 15], outline=(60, 60, 58, 255))
d.line([(3, 12), (10, 5)], fill=(150, 98, 50, 255), width=2); d.rectangle([9, 2, 13, 6], outline=(46, 46, 46, 255))
d.ellipse([3, 3, 6, 6], outline=(190, 160, 60, 255))
save(side, A / "textures/block/zerlegebank_side.png")
save(bench_top, A / "textures/block/zerlegebank_top.png")
save(noise(16, 16, (80, 62, 44), 8), A / "textures/block/zerlegebank_bottom.png")

# ---- items ----
OUT = (30, 26, 22, 255)
def outlined(draw):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw(ImageDraw.Draw(img))
    src, res = img.load(), img.copy()
    out = res.load()
    for x in range(16):
        for y in range(16):
            if src[x, y][3] == 0 and any(0 <= x+dx < 16 and 0 <= y+dy < 16 and src[x+dx, y+dy][3]
                                         for dx, dy in ((1,0),(-1,0),(0,1),(0,-1))):
                out[x, y] = OUT
    return res

def altmetall(d):
    d.polygon([(2,11),(6,5),(10,7),(8,13)], fill=(140,140,136,255))
    d.polygon([(8,4),(13,6),(12,12),(9,10)], fill=(108,106,100,255))
    d.line([(4,10),(7,7)], fill=(196,196,190,255)); d.point((11,8), fill=(156,88,42,255)); d.point((6,11), fill=(156,88,42,255))
def schaltkreis(d):
    d.rectangle([3,3,12,12], fill=(34,110,70,255))
    d.rectangle([6,6,9,9], fill=(36,36,40,255))
    for p in (4,7,10):
        d.line([(p,3),(p,5)], fill=(214,176,70,255)); d.line([(p,10),(p,12)], fill=(214,176,70,255))
def chemikalie(d):
    d.rectangle([6,2,9,5], fill=(186,206,214,255))
    d.polygon([(6,5),(9,5),(12,13),(3,13)], fill=(186,206,214,255))
    d.polygon([(5,9),(10,9),(11,12),(4,12)], fill=(214,120,200,255))
def blechdose(d):
    d.rectangle([4,3,11,13], fill=(150,150,146,255)); d.rectangle([4,6,11,10], fill=(164,62,44,255))
    d.line([(4,3),(11,3)], fill=(206,206,200,255)); d.line([(6,4),(6,12)], fill=(190,190,184,255))
def radio(d):
    d.line([(11,1),(8,5)], fill=(170,170,170,255))
    d.rectangle([2,5,13,13], fill=(120,82,50,255)); d.ellipse([3,6,8,11], fill=(60,44,30,255))
    d.rectangle([10,7,12,8], fill=(226,190,100,255)); d.point((10,11), fill=(200,200,200,255)); d.point((12,11), fill=(200,200,200,255))
def kanister(d):
    d.rectangle([3,4,12,14], fill=(158,54,40,255)); d.rectangle([4,2,8,4], fill=(120,40,30,255))
    d.line([(5,7),(10,12)], fill=(214,102,74,255)); d.line([(10,7),(5,12)], fill=(214,102,74,255))
def platte(d):
    d.polygon([(2,4),(12,2),(14,12),(4,14)], fill=(104,102,82,255))
    for p in [(4,5),(11,4),(12,11),(5,12)]:
        d.point(p, fill=(200,192,160,255))
    d.line([(5,9),(10,7)], fill=(134,78,38,255))
def beutel(d):
    d.rectangle([4,3,11,12], fill=(232,150,40,255)); d.rectangle([6,1,9,3], fill=(190,190,190,255))
    d.line([(8,12),(8,15)], fill=(200,60,50,255)); d.rectangle([6,6,9,9], fill=(250,226,170,255))
def jod(d):
    d.ellipse([2,7,8,13], fill=(236,230,214,255)); d.ellipse([8,3,14,9], fill=(150,96,160,255))
    d.line([(3,10),(7,10)], fill=(170,164,150,255))
def spritze(d):
    d.line([(2,13),(5,10)], fill=(200,200,205,255))
    d.line([(5,10),(11,4)], fill=(214,70,60,255), width=3)
    d.line([(10,2),(13,5)], fill=(160,160,166,255), width=2); d.line([(12,3),(14,1)], fill=(160,160,166,255))
def geiger(d):
    d.rectangle([2,5,13,13], fill=(186,158,52,255)); d.rectangle([4,6,11,9], fill=(226,226,200,255))
    d.line([(8,9),(10,7)], fill=(190,40,30,255)); d.arc([4,1,11,9], 180, 360, fill=(60,60,60,255))
    d.point((4,11), fill=(50,50,50,255)); d.point((7,11), fill=(50,50,50,255))
def zelle(d):
    d.rectangle([5,2,10,13], fill=(84,90,96,255)); d.rectangle([6,4,9,11], fill=(64,200,240,255))
    d.line([(7,5),(7,10)], fill=(216,250,255,255)); d.rectangle([6,1,9,1], fill=(180,180,180,255))
    d.line([(5,13),(10,13)], fill=(180,180,180,255))
M, L, G = (108,106,86,255), (152,148,122,255), (255,160,40,255)
def helm(d):
    d.rectangle([3,3,12,12], fill=M); d.line([(4,3),(11,3)], fill=L); d.rectangle([4,6,11,7], fill=G)
    d.rectangle([6,10,9,13], fill=(70,68,56,255))
def brust(d):
    d.rectangle([1,3,4,7], fill=L); d.rectangle([11,3,14,7], fill=L); d.rectangle([4,4,11,13], fill=M)
    d.rectangle([6,6,9,9], fill=(64,200,240,255))
def beine(d):
    d.rectangle([4,2,11,5], fill=M); d.rectangle([4,6,6,14], fill=M); d.rectangle([9,6,11,14], fill=M)
    d.line([(4,9),(6,9)], fill=L); d.line([(9,9),(11,9)], fill=L)
def stiefel(d):
    d.rectangle([3,4,6,13], fill=M); d.rectangle([9,4,12,13], fill=M)
    d.rectangle([1,11,6,13], fill=L); d.rectangle([9,11,14,13], fill=L)

ITEMS = {"altmetall":altmetall, "schaltkreis":schaltkreis, "chemikalie":chemikalie, "blechdose":blechdose,
         "kaputtes_radio":radio, "kanister":kanister, "rahmenplatte":platte, "reinigungsbeutel":beutel,
         "jodtablette":jod, "heilspritze":spritze, "geigerzaehler":geiger, "kernzelle":zelle,
         "rahmen_helm":helm, "rahmen_brust":brust, "rahmen_beine":beine, "rahmen_stiefel":stiefel}
for name, fn in ITEMS.items():
    save(outlined(fn), A / f"textures/item/{name}.png")
    js(A / f"models/item/{name}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"glutland:item/{name}"}})

icon = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
d = ImageDraw.Draw(icon)
d.polygon([(2,2),(15,2),(15,9),(9,16),(8,16),(2,9)], fill=(224,160,48,255), outline=OUT)
d.ellipse([7,6,10,9], fill=OUT)
save(icon, A / "textures/mob_effect/strahlenschutz.png")

MOBS = ["duerrling", "glutduerrling", "rostzecke", "schlacker"]
for mob in MOBS:
    js(A / f"models/item/{mob}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

js(A / "blockstates/giftfass.json", {"variants": {"": {"model": "glutland:block/giftfass"}}})
js(A / "blockstates/zerlegebank.json", {"variants": {"": {"model": "glutland:block/zerlegebank"}}})
js(A / "models/block/giftfass.json", {"parent": "minecraft:block/cube_column", "textures": {
    "end": "glutland:block/giftfass_top", "side": "glutland:block/giftfass_side"}})
js(A / "models/block/zerlegebank.json", {"parent": "minecraft:block/cube_bottom_top", "textures": {
    "top": "glutland:block/zerlegebank_top", "side": "glutland:block/zerlegebank_side",
    "bottom": "glutland:block/zerlegebank_bottom"}})
for b in ("giftfass", "zerlegebank"):
    js(A / f"models/item/{b}.json", {"parent": f"glutland:block/{b}"})

# ---- language ----
NAMES = [
 ("item.glutland.altmetall","Altmetall","Scrap Metal"), ("item.glutland.schaltkreis","Schaltkreis","Circuit"),
 ("item.glutland.chemikalie","Chemikalie","Chemicals"), ("item.glutland.blechdose","Blechdose","Tin Can"),
 ("item.glutland.kaputtes_radio","Kaputtes Radio","Broken Radio"), ("item.glutland.kanister","Kanister","Canister"),
 ("item.glutland.rahmenplatte","Rahmenplatte","Frame Plate"), ("item.glutland.reinigungsbeutel","Reinigungsbeutel","Purge Bag"),
 ("item.glutland.jodtablette","Jodtablette","Iodine Tablet"), ("item.glutland.heilspritze","Heilspritze","Med Syringe"),
 ("item.glutland.geigerzaehler","Geigerzähler","Geiger Counter"), ("item.glutland.kernzelle","Kernzelle","Core Cell"),
 ("item.glutland.rahmen_helm","Koloss-Helm","Colossus Helmet"), ("item.glutland.rahmen_brust","Koloss-Torso","Colossus Torso"),
 ("item.glutland.rahmen_beine","Koloss-Beine","Colossus Legs"), ("item.glutland.rahmen_stiefel","Koloss-Stiefel","Colossus Boots"),
 ("block.glutland.giftfass","Giftfass","Toxic Barrel"), ("block.glutland.zerlegebank","Zerlegebank","Scrap Bench"),
 ("entity.glutland.duerrling","Dürrling","Husk Runner"), ("entity.glutland.glutduerrling","Glutdürrling","Glowing Runner"),
 ("entity.glutland.rostzecke","Rostzecke","Rust Tick"), ("entity.glutland.schlacker","Schlacker","Slag Brute"),
 ("item.glutland.duerrling_spawn_egg","Dürrling-Spawn-Ei","Husk Runner Spawn Egg"),
 ("item.glutland.glutduerrling_spawn_egg","Glutdürrling-Spawn-Ei","Glowing Runner Spawn Egg"),
 ("item.glutland.rostzecke_spawn_egg","Rostzecken-Spawn-Ei","Rust Tick Spawn Egg"),
 ("item.glutland.schlacker_spawn_egg","Schlacker-Spawn-Ei","Slag Brute Spawn Egg"),
 ("effect.glutland.strahlenschutz","Strahlenschutz","Rad Shield"), ("itemGroup.glutland","Glutland","Glutland"),
 ("key.glutland.focus","Fokus","Focus"), ("key.categories.glutland","Glutland","Glutland"),
 ("hud.glutland.rads","RAD","RAD"), ("hud.glutland.core","KERN","CORE"), ("hud.glutland.focus","FOKUS","FOCUS"),
]
js(A / "lang/de_de.json", {k: de for k, de, en in NAMES})
js(A / "lang/en_us.json", {k: en for k, de, en in NAMES})

# ---- recipes ----
G_ = lambda n: {"item": f"glutland:{n}"}
V = lambda n: {"item": f"minecraft:{n}"}
def shaped(name, pattern, key, count=1):
    js(D / f"recipes/{name}.json", {"type": "minecraft:crafting_shaped", "pattern": pattern, "key": key,
                                   "result": {"item": f"glutland:{name}", "count": count}})
def shapeless(name, parts, count=1):
    js(D / f"recipes/{name}.json", {"type": "minecraft:crafting_shapeless", "ingredients": parts,
                                   "result": {"item": f"glutland:{name}", "count": count}})
shaped("zerlegebank", ["III", "PCP", "P P"], {"I": V("iron_ingot"), "C": V("crafting_table"), "P": {"tag": "minecraft:planks"}})
shaped("rahmenplatte", [" S ", "SIS", " S "], {"S": G_("altmetall"), "I": V("iron_ingot")}, 2)
P = {"P": G_("rahmenplatte")}
PC = {**P, "C": G_("schaltkreis")}
shaped("rahmen_helm", ["PCP", "P P"], PC)
shaped("rahmen_brust", ["P P", "PCP", "PPP"], PC)
shaped("rahmen_beine", ["PCP", "P P", "P P"], PC)
shaped("rahmen_stiefel", ["P P", "P P"], P)
shaped("kernzelle", [" S ", "HCH", " S "], {"S": G_("altmetall"), "H": G_("chemikalie"), "C": G_("schaltkreis")})
shaped("geigerzaehler", ["SGS", "SCS"], {"S": G_("altmetall"), "G": V("glass_pane"), "C": G_("schaltkreis")})
shapeless("reinigungsbeutel", [G_("chemikalie"), G_("chemikalie"), V("glass_bottle")])
shapeless("jodtablette", [G_("chemikalie"), V("dried_kelp")], 2)
shapeless("heilspritze", [G_("chemikalie"), V("apple"), G_("altmetall")])

# ---- loot tables, tags ----
for b in ("giftfass", "zerlegebank"):
    js(D / f"loot_tables/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"rolls": 1,
        "entries": [{"type": "minecraft:item", "name": f"glutland:{b}"}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
def pool(item, lo, hi, chance=None):
    p = {"rolls": 1, "entries": [{"type": "minecraft:item", "name": item, "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}}]}]}
    if chance is not None:
        p["conditions"] = [{"condition": "minecraft:random_chance", "chance": chance}]
    return p
DROPS = {
 "duerrling": [pool("minecraft:rotten_flesh", 0, 2), pool("glutland:blechdose", 1, 2, 0.3)],
 "glutduerrling": [pool("glutland:chemikalie", 1, 2), pool("minecraft:glowstone_dust", 0, 2)],
 "rostzecke": [pool("glutland:altmetall", 0, 2)],
 "schlacker": [pool("glutland:rahmenplatte", 2, 4), pool("glutland:kernzelle", 1, 1), pool("glutland:altmetall", 6, 12)],
}
for mob, pools in DROPS.items():
    js(D / f"loot_tables/entities/{mob}.json", {"type": "minecraft:entity", "pools": pools})
js(R / "data/minecraft/tags/blocks/mineable/pickaxe.json", {"replace": False,
    "values": ["glutland:giftfass", "glutland:zerlegebank"]})

js(R / "data/forge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": ["glutland:chest_loot"]})
js(D / "loot_modifiers/chest_loot.json", {"type": "glutland:add_loot", "conditions": []})

# ---- world ----
js(D / "worldgen/configured_feature/giftfass.json", {"type": "minecraft:random_patch", "config": {
    "tries": 5, "xz_spread": 3, "y_spread": 1, "feature": {
        "feature": {"type": "minecraft:simple_block", "config": {"to_place": {
            "type": "minecraft:simple_state_provider", "state": {"Name": "glutland:giftfass"}}}},
        "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of",
            "predicates": [{"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
                           {"type": "minecraft:solid", "offset": [0, -1, 0]}]}}]}}})
js(D / "worldgen/placed_feature/giftfass.json", {"feature": "glutland:giftfass", "placement": [
    {"type": "minecraft:rarity_filter", "chance": 20}, {"type": "minecraft:in_square"},
    {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"}, {"type": "minecraft:biome"}]})
js(D / "forge/biome_modifier/giftfass.json", {"type": "forge:add_features", "biomes": "#minecraft:is_overworld",
    "features": "glutland:giftfass", "step": "surface_structures"})
spawn = lambda m, w, lo, hi: {"type": f"glutland:{m}", "weight": w, "minCount": lo, "maxCount": hi}
js(D / "forge/biome_modifier/spawns.json", {"type": "forge:add_spawns", "biomes": "#minecraft:is_overworld",
    "spawners": [spawn("duerrling", 70, 1, 3), spawn("glutduerrling", 8, 1, 1),
                 spawn("rostzecke", 35, 2, 4), spawn("schlacker", 3, 1, 1)]})
