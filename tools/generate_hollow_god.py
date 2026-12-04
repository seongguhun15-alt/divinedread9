#!/usr/bin/env python3
"""
Divine Dread: ассеты Пустого Бога и измерения God Us.

Текстуры, модели, blockstates, лут-таблицы блоков и JSON измерения - чистый Python 3.
Звуки (OGG) - нужен ffmpeg с libvorbis и numpy:  python3 tools/generate_hollow_god.py --sounds
Музыка появления берётся из tools/audio/arrival.mp3 (ваш файл Arrival).
"""
import json
import math
import os
import random
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from generate_assets import Img, write_json, shade, mix, ASSETS, DATA, MOD  # noqa: E402

TEX = os.path.join(ASSETS, 'textures')


def save(img, *parts):
    img.save(os.path.join(TEX, *parts))


# ======================================================================
#  Сущность. Раскладка UV в единицах модели (256x128), PNG в 4 раза детальнее (1024x512):
#  каждая единица модели = мини-блок 4x4 пикселя, поэтому великан выглядит собранным из блоков.
# ======================================================================
UV_LAYOUT = {  # имя: (u, v, w, h, d) - совпадает с HollowGodModel.java
    'arm_l': (0, 0, 6, 24, 6), 'arm_r': (24, 0, 6, 24, 6),
    'thigh_l': (48, 0, 5, 24, 5), 'thigh_r': (68, 0, 5, 24, 5),
    'fore_l': (88, 0, 5, 22, 5), 'fore_r': (108, 0, 5, 22, 5),
    'shin_l': (128, 0, 4, 22, 4), 'shin_r': (144, 0, 4, 22, 4),
    'chest': (160, 0, 18, 16, 9), 'head': (0, 30, 14, 11, 14), 'censor': (56, 30, 16, 16, 1),
    'shoulders': (90, 30, 24, 6, 10), 'waist': (158, 30, 12, 8, 7), 'hump': (196, 30, 14, 10, 5),
    'jaw': (0, 55, 13, 3, 12), 'tether': (50, 55, 1, 12, 1), 'backchain': (54, 55, 1, 10, 1),
    'foot_l': (58, 55, 5, 4, 6), 'foot_r': (80, 55, 5, 4, 6), 'horn1': (102, 55, 3, 7, 3),
    'neck': (114, 55, 4, 5, 4), 'cuff_l': (130, 55, 6, 3, 6), 'cuff_r': (154, 55, 6, 3, 6),
    'palm_l': (178, 55, 6, 5, 4), 'palm_r': (198, 55, 6, 5, 4), 'finger': (218, 55, 1, 8, 1),
    'wristchain': (222, 55, 1, 6, 1), 'horn2': (226, 55, 2, 4, 2), 'thumb': (234, 55, 1, 5, 1),
    'rib': (0, 70, 15, 1, 1),
}
PX = 4  # пикселей на единицу модели


def box_faces(u, v, w, h, d):
    """Прямоугольники граней куба в развёртке Minecraft: (имя, x, y, ширина, высота)."""
    return [
        ('up', u + d, v, w, d),
        ('down', u + d + w, v, w, d),
        ('east', u, v + d, d, h),
        ('north', u + d, v + d, w, h),
        ('west', u + d + w, v + d, d, h),
        ('south', u + d + w + d, v + d, w, h),
    ]

BLOCKS = {
    'deepslate': ((56, 56, 62), 7),
    'blackstone': ((42, 38, 44), 6),
    'tuff': ((70, 70, 66), 7),
    'moss': ((70, 104, 42), 12),
    'moss_dark': ((52, 80, 34), 10),
    'wart': ((118, 20, 24), 12),
    'crimson': ((92, 16, 26), 10),
    'redstone': ((176, 28, 22), 16),
    'mud': ((66, 50, 40), 8),
    'bone': ((196, 186, 160), 8),
    'iron': ((60, 62, 68), 6),
    'claw': ((64, 56, 52), 8),
}


def mini_block(img, x0, y0, kind, rng):
    """Клетка 4x4 в стиле блока Minecraft: шум, светлая кромка сверху-слева, тёмная снизу-справа."""
    base, amp = BLOCKS[kind]
    for dy in range(PX):
        for dx in range(PX):
            c = shade(base, rng.randint(-amp, amp))
            if dx == 0 or dy == 0:
                c = shade(c, 10)
            elif dx == PX - 1 or dy == PX - 1:
                c = shade(c, -14)
            img.set(x0 + dx, y0 + dy, c)
    if kind == 'redstone':
        img.set(x0 + 1 + rng.randint(0, 1), y0 + 1 + rng.randint(0, 1), (255, 70, 50))
    if kind in ('moss', 'moss_dark') and rng.random() < 0.5:
        img.set(x0 + rng.randint(0, 3), y0 + PX - 1, (40, 70, 26))


def body_material(face, ux, uy, w, h, rng, moss, blood):
    """Какой блок в клетке: верх - мох, низ - грязь, по телу пятна крови и наросты."""
    r = rng.random()
    t = uy / max(1, h - 1)  # 0 сверху грани, 1 снизу
    if face == 'up':
        return 'moss' if r < 0.55 + moss else ('moss_dark' if r < 0.8 else 'deepslate')
    if face == 'down':
        return 'mud' if r < 0.5 else 'blackstone'
    if r < moss * (1.3 - t):
        return 'moss' if rng.random() < 0.6 else 'moss_dark'
    r = rng.random()
    if r < blood:
        return rng.choice(('wart', 'crimson', 'wart', 'crimson', 'wart', 'redstone'))
    if t > 0.85 and rng.random() < 0.35:
        return 'mud'
    return rng.choice(('deepslate', 'deepslate', 'blackstone', 'tuff'))


def faces_of(name):
    u, v, w, h, d = UV_LAYOUT[name]
    return [(f, x, y, fw, fh) for f, x, y, fw, fh in box_faces(u, v, w, h, d)]


def paint_body(img, name, rng, moss=0.12, blood=0.08):
    for face, x0, y0, fw, fh in faces_of(name):
        for uy in range(fh):
            for ux in range(fw):
                kind = body_material(face, ux, uy, fw, fh, rng, moss, blood)
                mini_block(img, (x0 + ux) * PX, (y0 + uy) * PX, kind, rng)
        # потёки крови по вертикали на боковых гранях
        if face not in ('up', 'down') and fh > 4:
            for _ in range(max(1, fw // 3)):
                sx = (x0 + rng.randrange(fw)) * PX + rng.randrange(PX)
                sy = (y0 + rng.randrange(max(1, fh // 2))) * PX
                for yy in range(sy, min((y0 + fh) * PX, sy + rng.randint(8, 30))):
                    img.set(sx, yy, shade((104, 10, 14), rng.randint(-12, 12)))
            # свисающие лозы
            for _ in range(max(1, fw // 4)):
                sx = (x0 + rng.randrange(fw)) * PX + rng.randrange(PX)
                for yy in range(y0 * PX, y0 * PX + rng.randint(6, 22)):
                    if rng.random() < 0.85:
                        img.set(sx, yy, shade((62, 98, 38), rng.randint(-14, 10)))


def paint_solid_blocks(img, name, kind, rng):
    for face, x0, y0, fw, fh in faces_of(name):
        for uy in range(fh):
            for ux in range(fw):
                mini_block(img, (x0 + ux) * PX, (y0 + uy) * PX, kind, rng)


def paint_chain_px(img, name, rng):
    for face, x0, y0, fw, fh in faces_of(name):
        for py in range(y0 * PX, (y0 + fh) * PX):
            k = py % 8
            for px in range(x0 * PX, (x0 + fw) * PX):
                edge = px - x0 * PX
                if k in (6, 7) or (k in (2, 3) and edge in (1, 2)):
                    img.set(px, py, (0, 0, 0, 0))  # просветы звеньев
                else:
                    c = (92, 94, 104) if edge in (0, 1) else (58, 60, 68)
                    img.set(px, py, shade(c, rng.randint(-6, 6)))


def paint_censor(img, rng):
    """Белый квадрат, которым замазано лицо: мазки белой краски."""
    for face, x0, y0, fw, fh in faces_of('censor'):
        for py in range(y0 * PX, (y0 + fh) * PX):
            stroke = rng.randint(-4, 4)
            for px in range(x0 * PX, (x0 + fw) * PX):
                c = 242 + stroke + rng.randint(-3, 3)
                img.set(px, py, (min(255, c), min(255, c), min(255, c - 4)))
        # подтёки краски снизу
        for _ in range(fw // 2):
            sx = (x0 + rng.randrange(fw)) * PX + rng.randrange(PX)
            for yy in range((y0 + fh) * PX - rng.randint(3, 10), (y0 + fh) * PX):
                img.set(sx, yy, (226, 226, 222))


def paint_head(img, rng):
    """Голова: тёмная кожа-камень, на лице - настоящее лицо, спрятанное за квадратом."""
    paint_body(img, 'head', rng, moss=0.18, blood=0.04)
    u, v, w, h, d = UV_LAYOUT['head']
    fx, fy = (u + d) * PX, (v + d) * PX  # лицевая грань 14x11 единиц = 56x44 px
    W, H = w * PX, h * PX
    for y in range(H):
        for x in range(W):
            c = shade((132, 124, 118), rng.randint(-8, 8))
            if y < 6:
                c = shade((70, 64, 60), rng.randint(-6, 6))  # тень от лба
            img.set(fx + x, fy + y, c)
    # трещины и вены
    for _ in range(8):
        x, y = rng.randrange(W), rng.randrange(H)
        for _ in range(rng.randint(6, 14)):
            img.set(fx + x, fy + y, (92, 70, 68))
            x = max(0, min(W - 1, x + rng.choice((-1, 0, 1))))
            y = max(0, min(H - 1, y + rng.choice((0, 1))))
    # глазницы: чёрные провалы, красные зрачки, кровь
    for ex in (16, 40):
        for y in range(10, 26):
            for x in range(ex - 8, ex + 8):
                ddx, ddy = (x - ex + 0.5) / 7.5, (y - 18) / 7.0
                if ddx * ddx + ddy * ddy < 1.0:
                    img.set(fx + x, fy + y, (6, 2, 4))
        for dx in (-1, 0):
            for dy in (-1, 0):
                img.set(fx + ex + dx, fy + 18 + dy, (230, 30, 24))
        for y in range(25, H):
            img.set(fx + ex - 2 + (y // 7) % 2, fy + y, (120, 6, 10) if y % 3 else (160, 18, 18))
    # рот-щель
    for x in range(14, 42):
        for y in range(36, 44):
            if abs(x - 28) < 14 - (y - 36):
                img.set(fx + x, fy + y, (10, 2, 4))
    # челюсть: зубы на лицевой грани
    ju, jv, jw, jh, jd = UV_LAYOUT['jaw']
    jx, jy = (ju + jd) * PX, (jv + jd) * PX
    for y in range(jh * PX):
        for x in range(jw * PX):
            img.set(jx + x, jy + y, (12, 2, 6))
    for x in range(2, jw * PX - 2, 3):
        for y in range(0, 5):
            img.set(jx + x, jy + y, (214, 204, 182))
            img.set(jx + x + 1, jy + y, (180, 170, 150) if y < 3 else (12, 2, 6))


def entity_textures():
    rng = random.Random(42)
    W, H = 256 * PX, 128 * PX
    tex = Img(W, H)
    for name in ('thigh_l', 'thigh_r', 'shin_l', 'shin_r', 'arm_l', 'arm_r', 'fore_l', 'fore_r'):
        paint_body(tex, name, rng, moss=0.08, blood=0.07)
    paint_body(tex, 'chest', rng, moss=0.12, blood=0.16)
    paint_body(tex, 'waist', rng, moss=0.06, blood=0.12)
    paint_body(tex, 'shoulders', rng, moss=0.35, blood=0.08)
    paint_body(tex, 'hump', rng, moss=0.3, blood=0.05)
    paint_body(tex, 'neck', rng, moss=0.05, blood=0.2)
    for name in ('foot_l', 'foot_r'):
        paint_solid_blocks(tex, name, 'mud', rng)
    for name in ('cuff_l', 'cuff_r'):
        paint_solid_blocks(tex, name, 'iron', rng)
    for name in ('palm_l', 'palm_r', 'horn1', 'horn2'):
        paint_solid_blocks(tex, name, 'blackstone', rng)
    for name in ('finger', 'thumb'):
        paint_solid_blocks(tex, name, 'claw', rng)
        for face, x0, y0, fw, fh in faces_of(name):  # светлые кончики когтей
            for px in range(x0 * PX, (x0 + fw) * PX):
                for py in range((y0 + fh) * PX - 4, (y0 + fh) * PX):
                    tex.set(px, py, (176, 166, 144))
    paint_solid_blocks(tex, 'rib', 'blackstone', rng)
    for name in ('tether', 'backchain', 'wristchain'):
        paint_chain_px(tex, name, rng)
    paint_head(tex, rng)
    paint_censor(tex, rng)
    save(tex, 'entity', 'hollow_god.png')

    # Свечение (всегда): белый квадрат светится, как на референсе
    glow = Img(W, H)
    for face, x0, y0, fw, fh in faces_of('censor'):
        for py in range(y0 * PX, (y0 + fh) * PX):
            for px in range(x0 * PX, (x0 + fw) * PX):
                glow.set(px, py, (150, 150, 146, 255))
    save(glow, 'entity', 'hollow_god_glow.png')

    # Глаза (охота и раскрытие): красные зрачки на настоящем лице
    eyes = Img(W, H)
    u, v, w, h, d = UV_LAYOUT['head']
    fx, fy = (u + d) * PX, (v + d) * PX
    for ex in (16, 40):
        for dx in range(-3, 3):
            for dy in range(-3, 3):
                if dx * dx + dy * dy < 9:
                    eyes.set(fx + ex + dx, fy + 18 + dy, (255, 40, 24) if dx * dx + dy * dy < 3 else (140, 0, 0))
    save(eyes, 'entity', 'hollow_god_eyes.png')


# ======================================================================
#  Лицо для скримера, 128x128 (рисуется 64x64 и увеличивается)
# ======================================================================
def face_texture():
    rng = random.Random(7)
    small = Img(64, 64)
    small.rect(0, 0, 63, 63, (0, 0, 0))
    # белый куб-лицо
    for y in range(4, 60):
        for x in range(6, 58):
            edge = min(x - 6, 57 - x, y - 4, 59 - y)
            c = (236, 236, 232) if edge > 2 else (196, 196, 192)
            small.set(x, y, shade(c, rng.randint(-5, 4)))
    # трещины
    for _ in range(5):
        x, y = rng.randint(10, 54), rng.randint(6, 20)
        for _ in range(rng.randint(8, 18)):
            small.set(x, y, (120, 118, 116))
            x += rng.choice((-1, 0, 1))
            y += 1
    # глазницы: чёрные провалы с красной точкой
    for ex in (20, 44):
        for y in range(18, 31):
            for x in range(ex - 6, ex + 6):
                dx, dy = (x - ex + 0.5) / 6.0, (y - 24.5) / 6.5
                if dx * dx + dy * dy < 1.0:
                    small.set(x, y, (8, 4, 6))
        small.set(ex, 24, (255, 30, 24))
        small.set(ex - 1, 24, (200, 10, 10))
        # кровавые слёзы
        for y in range(31, 31 + rng.randint(14, 24)):
            small.set(ex - 2 + (y // 9) % 2, y, (130, 6, 10) if y % 3 else (170, 20, 20))
    # рот: длинная чёрная щель
    for y in range(37, 57):
        k = (y - 37) / 19.0
        half = int(1 + 6 * math.sin(math.pi * k) ** 0.7)
        for x in range(32 - half, 32 + half):
            small.set(x, y, (6, 2, 4) if rng.random() < 0.95 else (60, 0, 6))
        if half > 2 and y % 3 == 0:  # зубы по краям
            small.set(32 - half, y, (205, 196, 176))
            small.set(32 + half - 1, y, (205, 196, 176))
    big = Img(128, 128)
    for y in range(128):
        for x in range(128):
            big.set(x, y, small.get(x // 2, y // 2))
    save(big, 'gui', 'hollow_god_face.png')


# ======================================================================
#  Частица и блоки
# ======================================================================
def particle_texture():
    im = Img(16, 16)
    for y in range(1, 15):
        t = y / 15.0
        a = int(60 + 190 * math.sin(math.pi * t) ** 0.6)
        im.set(8, y, (235, 240, 255, a))
        if 4 < y < 12:
            im.set(7, y, (220, 228, 245, a // 4))
    save(im, 'particle', 'faint_rain.png')


FOOT = [
    "......",
    "..##..",
    ".####.",
    ".####.",
    ".####.",
    "..###.",
    "..##..",
    "......",
    "..##..",
    ".####.",
    ".####.",
    "..##..",
]


def footprint_texture(left):
    rng = random.Random(11 if left else 12)
    im = Img()
    ox = 3 if left else 8
    for y, row in enumerate(FOOT):
        for x, ch in enumerate(row):
            if ch == '#':
                px = ox + (len(row) - 1 - x if left else x)
                im.set(px, y + 2, shade((46, 34, 26), rng.randint(-8, 8)))
    for _ in range(3):  # капли крови рядом
        im.set(rng.randint(2, 13), rng.randint(1, 14), (110, 12, 16))
    return im


def blood_texture():
    rng = random.Random(21)
    im = Img()
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 7.5, y - 8) + rng.uniform(-1.6, 1.6)
            if d < 4.2:
                im.set(x, y, shade((118, 10, 14), rng.randint(-14, 10)))
    for _ in range(9):
        x, y = rng.randint(0, 15), rng.randint(0, 15)
        im.set(x, y, (98, 6, 10))
    for _ in range(3):
        x, y = rng.randint(3, 12), rng.randint(3, 12)
        for k in range(rng.randint(2, 5)):
            im.set(x + k, y, (140, 16, 20))
    return im


GLYPHS = [
    [  # глаз в треугольнике
        "................",
        ".......#........",
        "......#.#.......",
        "......#.#.......",
        ".....#...#......",
        ".....#...#......",
        "....#.###.#.....",
        "....##.#.##.....",
        "...#..###..#....",
        "...#.......#....",
        "..#.........#...",
        "..###########...",
        "................",
        "................",
        "................",
        "................",
    ],
    [  # перевёрнутый крест в круге
        "................",
        ".....######.....",
        "....#......#....",
        "...#...##...#...",
        "...#...##...#...",
        "...#...##...#...",
        "...#...##...#...",
        "...#.######.#...",
        "...#...##...#...",
        "...#...##...#...",
        "....#......#....",
        ".....######.....",
        "................",
        "................",
        "................",
        "................",
    ],
    [  # спираль
        "................",
        "...#########....",
        "...#.......#....",
        "...#.#####.#....",
        "...#.#...#.#....",
        "...#.#.#.#.#....",
        "...#.#.###.#....",
        "...#.#.....#....",
        "...#.#######....",
        "...#............",
        "...##########...",
        "................",
        "................",
        "................",
        "................",
        "................",
    ],
    [  # руна God Us: три черты под перекладиной
        "................",
        "..############..",
        "................",
        "...#...##...#...",
        "...#...##...#...",
        "...#...##...#...",
        "...#...##...#...",
        "...#...##...#...",
        "...##..##..##...",
        "....#..##..#....",
        ".....#.##.#.....",
        "......####......",
        ".......##.......",
        "................",
        "................",
        "................",
    ],
]


def glyph_texture(i):
    rng = random.Random(100 + i)
    im = Img()
    im.noise((44, 42, 48), 7, rng)
    for x in range(16):
        im.set(x, 0, (30, 29, 34))
    for y in range(16):
        im.set(0, y, (30, 29, 34))
    for y, row in enumerate(GLYPHS[i]):
        for x, ch in enumerate(row):
            if ch == '#':
                im.set(x, y, shade((226, 194, 122), rng.randint(-14, 8)))
    return im


def exit_texture():
    """Анимированная белая завеса: 16x64, 4 кадра."""
    rng = random.Random(5)
    im = Img(16, 64)
    for frame in range(4):
        for y in range(16):
            for x in range(16):
                wave = math.sin((x * 0.9) + frame * 1.6 + y * 0.15)
                a = int(130 + 70 * wave + rng.randint(-15, 15))
                edge = min(x, 15 - x)
                if edge < 2:
                    a = int(a * (0.35 + 0.3 * edge))
                c = 230 + int(20 * wave)
                im.set(x, frame * 16 + y, (min(255, c), min(255, c), 255, max(30, min(235, a))))
    return im


def block_textures():
    save(footprint_texture(True), 'block', 'footprint_left.png')
    save(footprint_texture(False), 'block', 'footprint_right.png')
    save(blood_texture(), 'block', 'blood_splatter.png')
    for i in range(4):
        save(glyph_texture(i), 'block', 'glyph_stone_%d.png' % i)
    save(exit_texture(), 'block', 'god_us_exit.png')
    os.makedirs(os.path.join(TEX, 'block'), exist_ok=True)
    with open(os.path.join(TEX, 'block', 'god_us_exit.png.mcmeta'), 'w') as f:
        json.dump({'animation': {'frametime': 4, 'interpolate': True}}, f, indent=2)


# ======================================================================
#  Модели и blockstates
# ======================================================================
def decal_model(texture):
    return {
        'parent': 'minecraft:block/block',
        'render_type': 'minecraft:cutout',
        'ambientocclusion': False,
        'textures': {'particle': texture, 'decal': texture},
        'elements': [{
            'from': [0, 0, 0], 'to': [16, 0.25, 16],
            'faces': {
                'up': {'uv': [0, 0, 16, 16], 'texture': '#decal'},
                'down': {'uv': [0, 16, 16, 0], 'texture': '#decal', 'cullface': 'down'},
            },
        }],
    }


def models_and_states():
    mdl = os.path.join(ASSETS, 'models')
    bs = os.path.join(ASSETS, 'blockstates')
    rot = {'north': 0, 'east': 90, 'south': 180, 'west': 270}

    write_json(os.path.join(mdl, 'block', 'footprint_left.json'), decal_model('%s:block/footprint_left' % MOD))
    write_json(os.path.join(mdl, 'block', 'footprint_right.json'), decal_model('%s:block/footprint_right' % MOD))
    write_json(os.path.join(mdl, 'block', 'blood_splatter.json'), decal_model('%s:block/blood_splatter' % MOD))
    variants = {}
    for facing, y in rot.items():
        for left in ('false', 'true'):
            m = {'model': '%s:block/footprint_%s' % (MOD, 'left' if left == 'true' else 'right')}
            if y:
                m['y'] = y
            variants['facing=%s,left=%s' % (facing, left)] = m
    write_json(os.path.join(bs, 'footprint.json'), {'variants': variants})
    variants = {}
    for facing, y in rot.items():
        m = {'model': '%s:block/blood_splatter' % MOD}
        if y:
            m['y'] = y
        variants['facing=%s' % facing] = m
    write_json(os.path.join(bs, 'blood_splatter.json'), {'variants': variants})

    variants = {}
    for i in range(4):
        write_json(os.path.join(mdl, 'block', 'glyph_stone_%d.json' % i),
                   {'parent': 'minecraft:block/cube_all', 'textures': {'all': '%s:block/glyph_stone_%d' % (MOD, i)}})
        variants['glyph=%d' % i] = {'model': '%s:block/glyph_stone_%d' % (MOD, i)}
    write_json(os.path.join(bs, 'glyph_stone.json'), {'variants': variants})

    write_json(os.path.join(mdl, 'block', 'god_us_exit.json'), {
        'parent': 'minecraft:block/cross',
        'render_type': 'minecraft:translucent',
        'textures': {'cross': '%s:block/god_us_exit' % MOD, 'particle': '%s:block/god_us_exit' % MOD},
    })
    write_json(os.path.join(bs, 'god_us_exit.json'), {'variants': {'': {'model': '%s:block/god_us_exit' % MOD}}})

    item = os.path.join(mdl, 'item')
    gen = lambda t: {'parent': 'minecraft:item/generated', 'textures': {'layer0': t}}  # noqa: E731
    write_json(os.path.join(item, 'footprint.json'), gen('%s:block/footprint_right' % MOD))
    write_json(os.path.join(item, 'blood_splatter.json'), gen('%s:block/blood_splatter' % MOD))
    write_json(os.path.join(item, 'god_us_exit.json'), gen('%s:block/god_us_exit' % MOD))
    write_json(os.path.join(item, 'glyph_stone.json'), {'parent': '%s:block/glyph_stone_0' % MOD})

    write_json(os.path.join(ASSETS, 'particles', 'faint_rain.json'), {'textures': ['%s:faint_rain' % MOD]})

    write_json(os.path.join(DATA, 'loot_tables', 'blocks', 'glyph_stone.json'), {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1.0, 'bonus_rolls': 0.0,
                   'entries': [{'type': 'minecraft:item', 'name': '%s:glyph_stone' % MOD}],
                   'conditions': [{'condition': 'minecraft:survives_explosion'}]}],
    })


# ======================================================================
#  Измерение God Us
# ======================================================================
def worldgen():
    write_json(os.path.join(DATA, 'dimension_type', 'god_us.json'), {
        'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0,
        'has_skylight': True, 'has_ceiling': False, 'ambient_light': 0.0,
        'fixed_time': 6000,
        'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0,
        'piglin_safe': False, 'bed_works': True, 'respawn_anchor_works': False, 'has_raids': False,
        'logical_height': 256, 'min_y': 0, 'height': 256,
        'infiniburn': '#minecraft:infiniburn_overworld',
        'effects': '%s:god_us' % MOD,
    })
    write_json(os.path.join(DATA, 'dimension', 'god_us.json'), {
        'type': '%s:god_us' % MOD,
        'generator': {
            'type': 'minecraft:flat',
            'settings': {
                'biome': '%s:god_us' % MOD,
                'lakes': False,
                'features': True,
                # один слой травы, под ним сразу бедрок: прокопаться и сбежать нельзя
                'layers': [
                    {'block': 'minecraft:bedrock', 'height': 44},
                    {'block': 'minecraft:grass_block', 'height': 1},
                ],
            },
        },
    })
    # Бета-стиль: яркая старая трава, голубое небо, облака. Пусто и тихо.
    sky = 0x9EC1FF
    structures = ['%s:god_us_random' % MOD, '%s:god_us_decoration' % MOD]
    write_json(os.path.join(DATA, 'worldgen', 'biome', 'god_us.json'), {
        'has_precipitation': False,
        'temperature': 0.7,
        'downfall': 0.0,
        'effects': {
            'sky_color': sky, 'fog_color': 0xC0D8FF,
            'water_color': 0x3F76E4, 'water_fog_color': 0x050533,
            'grass_color': 0x7BC44F, 'foliage_color': 0x5BB534,
            'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 6000,
                           'block_search_extent': 8, 'offset': 2.0},
        },
        'spawners': {},
        'spawn_costs': {},
        'carvers': {},
        # постройки после деревьев (TOP_LAYER_MODIFICATION), чтобы расчищать место под себя
        'features': [[], [], [], [], [], [], [], [], [],
                     ['%s:god_us_pale_tree' % MOD, '%s:god_us_dark_tree' % MOD], structures],
    })

    # Постройки God Us: одна возможная точка на ~3.5 км, не ближе 3 км друг к другу, шанс 10% (см. GodUsStructureFeature).
    # Мелкий декор (кресты, черепа, следы) - отдельно и часто.
    for kind, placement in (('random', []), ('decoration', [{'type': 'minecraft:rarity_filter', 'chance': 8}])):
        name = 'god_us_' + kind
        write_json(os.path.join(DATA, 'worldgen', 'configured_feature', name + '.json'),
                   {'type': '%s:%s' % (MOD, name), 'config': {}})
        write_json(os.path.join(DATA, 'worldgen', 'placed_feature', name + '.json'),
                   {'feature': '%s:%s' % (MOD, name), 'placement': placement + [{'type': 'minecraft:biome'}]})

    def tree(log, leaves, trunk, foliage):
        return {
            'type': 'minecraft:tree',
            'config': {
                'ignore_vines': True,
                'force_dirt': False,
                'minimum_size': {'type': 'minecraft:two_layers_feature_size',
                                 'limit': 1, 'lower_size': 0, 'upper_size': 1},
                'dirt_provider': {'type': 'minecraft:simple_state_provider',
                                  'state': {'Name': 'minecraft:dirt'}},
                'trunk_provider': {'type': 'minecraft:simple_state_provider',
                                   'state': {'Name': log, 'Properties': {'axis': 'y'}}},
                'foliage_provider': {'type': 'minecraft:simple_state_provider',
                                     'state': {'Name': leaves,
                                               'Properties': {'distance': '7', 'persistent': 'false',
                                                              'waterlogged': 'false'}}},
                'trunk_placer': trunk,
                'foliage_placer': foliage,
                'decorators': [],
            },
        }

    cf = os.path.join(DATA, 'worldgen', 'configured_feature')
    # Деревья как в бете: дуб с круглой кроной (основной) и берёза
    write_json(os.path.join(cf, 'god_us_pale_tree.json'), tree(
        'minecraft:oak_log', 'minecraft:oak_leaves',
        {'type': 'minecraft:straight_trunk_placer', 'base_height': 4, 'height_rand_a': 2, 'height_rand_b': 0},
        {'type': 'minecraft:blob_foliage_placer', 'radius': 2, 'offset': 0, 'height': 3}))
    write_json(os.path.join(cf, 'god_us_dark_tree.json'), tree(
        'minecraft:birch_log', 'minecraft:birch_leaves',
        {'type': 'minecraft:straight_trunk_placer', 'base_height': 5, 'height_rand_a': 2, 'height_rand_b': 0},
        {'type': 'minecraft:blob_foliage_placer', 'radius': 2, 'offset': 0, 'height': 3}))

    def placed(feature, modifiers):
        return {'feature': feature, 'placement': modifiers + [
            {'type': 'minecraft:in_square'},
            {'type': 'minecraft:heightmap', 'heightmap': 'OCEAN_FLOOR'},
            {'type': 'minecraft:biome'},
            {'type': 'minecraft:block_predicate_filter',
             'predicate': {'type': 'minecraft:would_survive',
                           'state': {'Name': 'minecraft:oak_sapling', 'Properties': {'stage': '0'}}}},
        ]}

    pf = os.path.join(DATA, 'worldgen', 'placed_feature')
    # По одному дереву на чанк и иногда тёмное: деревья стоят поодиночке, далеко друг от друга.
    write_json(os.path.join(pf, 'god_us_pale_tree.json'),
               placed('%s:god_us_pale_tree' % MOD, [{'type': 'minecraft:count', 'count': 1}]))
    write_json(os.path.join(pf, 'god_us_dark_tree.json'),
               placed('%s:god_us_dark_tree' % MOD, [{'type': 'minecraft:rarity_filter', 'chance': 3}]))


# ======================================================================
#  Лут сундуков God Us
# ======================================================================
def item(name, weight, lo=1, hi=1, extra=None):
    e = {'type': 'minecraft:item', 'name': name, 'weight': weight}
    funcs = []
    if hi > 1 or lo != 1:
        funcs.append({'function': 'minecraft:set_count',
                      'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}})
    if extra:
        funcs.extend(extra)
    if funcs:
        e['functions'] = funcs
    return e


def chest(lo, hi, entries, guaranteed=None):
    pools = [{'rolls': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}, 'entries': entries}]
    if guaranteed:
        pools.insert(0, {'rolls': 1, 'entries': guaranteed})
    return {'type': 'minecraft:chest', 'pools': pools}


def loot():
    d = os.path.join(DATA, 'loot_tables', 'chests', 'god_us')
    m = 'minecraft:'
    candle = '%s:relic_candle' % MOD
    ench = [{'function': 'minecraft:enchant_randomly'}]
    worn = [{'function': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': 0.2, 'max': 0.6}}]
    tables = {
        'house': chest(3, 6, [
            item(m + 'bread', 10, 1, 3), item(m + 'string', 8, 2, 5), item(m + 'paper', 8, 1, 4),
            item(m + 'redstone', 8, 2, 6), item(m + 'iron_nugget', 8, 3, 9), item(m + 'stick', 6, 2, 6),
            item(m + 'candle', 5, 1, 3), item(candle, 4, 1, 2), item(m + 'clock', 2)]),
        'strange': chest(3, 5, [
            item(m + 'diamond', 6, 1, 2), item(m + 'golden_apple', 5), item(m + 'ender_pearl', 6, 1, 2),
            item(m + 'gold_ingot', 8, 2, 5), item(m + 'emerald', 6, 1, 4), item(candle, 4, 1, 3),
            item(m + 'experience_bottle', 5, 2, 6)]),
        'basement': chest(4, 7, [
            item(m + 'iron_ingot', 10, 2, 6), item(m + 'redstone', 8, 4, 10), item(m + 'ender_pearl', 5, 1, 2),
            item(m + 'golden_carrot', 6, 2, 5), item(m + 'experience_bottle', 5, 3, 8), item(candle, 6, 1, 3),
            item(m + 'bone', 8, 2, 5), item(m + 'diamond', 2, 1, 2),
            item('%s:thorn_crown' % MOD, 1), item('%s:sacred_book' % MOD, 2), item('%s:faith_compass' % MOD, 1)]),
        'tower': chest(3, 6, [
            item(m + 'lapis_lazuli', 10, 3, 9), item(m + 'amethyst_shard', 8, 2, 6), item(m + 'book', 8, 1, 3),
            item(m + 'book', 4, extra=ench), item(candle, 6, 1, 2), item('%s:glyph_stone' % MOD, 6, 1, 4),
            item(m + 'gold_nugget', 8, 3, 10), item(m + 'ender_eye', 2), item('%s:censor_blade' % MOD, 2),
            item('%s:pyramid_shard' % MOD, 4, 1, 2)]),
        'well': chest(4, 7, [
            item(m + 'gold_nugget', 14, 4, 16), item(m + 'emerald', 8, 1, 3), item(m + 'prismarine_shard', 6, 2, 5),
            item(m + 'nautilus_shell', 2), item(m + 'heart_of_the_sea', 1), item(m + 'gold_ingot', 6, 1, 3),
            item(m + 'iron_nugget', 8, 3, 9)]),
        'grave': chest(3, 6, [
            item(m + 'bone', 14, 2, 6), item(m + 'rotten_flesh', 10, 1, 4), item(m + 'gold_ingot', 6, 1, 3),
            item(m + 'iron_sword', 4, extra=worn), item(m + 'skeleton_skull', 2),
            item('%s:bloody_stone_cross' % MOD, 4), item(m + 'diamond', 2), item(candle, 4, 1, 2)]),
        'gallows': chest(3, 5, [
            item(m + 'string', 12, 2, 6), item(m + 'lead', 6, 1, 2), item(m + 'chain', 8, 1, 4),
            item(m + 'iron_nugget', 8, 3, 9), item(m + 'rotten_flesh', 8, 1, 4), item(m + 'emerald', 3, 1, 2),
            item(m + 'crossbow', 2, extra=worn)]),
        'throne': chest(4, 6, [
            item(m + 'gold_ingot', 12, 3, 8), item(m + 'diamond', 6, 1, 3), item(m + 'golden_apple', 5, 1, 2),
            item(m + 'enchanted_golden_apple', 1), item(m + 'totem_of_undying', 1), item(m + 'emerald', 6, 2, 5),
            item('%s:thorn_crown' % MOD, 2), item(m + 'golden_helmet', 3, extra=ench),
            item('%s:censor_blade' % MOD, 3, extra=ench)]),
        'pyramid': chest(2, 4, [
            item(m + 'gold_ingot', 10, 1, 4), item(m + 'bone', 10, 2, 5), item(m + 'ender_pearl', 6, 1, 2),
            item(m + 'gilded_blackstone', 4, 1, 3), item(m + 'diamond', 2),
            item('%s:pyramid_shard' % MOD, 12, 1, 3), item('%s:faith_compass' % MOD, 2)]),
    }
    for name, table in tables.items():
        write_json(os.path.join(d, name + '.json'), table)


# ======================================================================
#  Звуки
# ======================================================================
SR = 44100


def write_ogg(samples, name, stereo=False):
    import numpy as np
    out = os.path.join(ASSETS, 'sounds', *name.split('/')) + '.ogg'
    os.makedirs(os.path.dirname(out), exist_ok=True)
    data = np.clip(samples, -1.0, 1.0)
    pcm = (data * 32000).astype('<i2').tobytes()
    channels = 2 if stereo else 1
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 's16le', '-ar', str(SR), '-ac', str(channels),
                    '-i', 'pipe:0', '-c:a', 'libvorbis', '-q:a', '4', out], input=pcm, check=True)


def sounds():
    import numpy as np
    rng = np.random.default_rng(3)

    def t(sec):
        return np.arange(int(sec * SR)) / SR

    def lowpass(x, alpha):
        y = np.zeros_like(x)
        acc = 0.0
        for i in range(len(x)):
            acc += alpha * (x[i] - acc)
            y[i] = acc
        return y

    def norm(x, peak=0.95):
        return x / (np.max(np.abs(x)) + 1e-9) * peak

    # Крик: диссонансные пилы с ростом высоты, шум и перегруз
    tt = t(1.9)
    env = np.minimum(1, tt / 0.03) * np.exp(-tt * 0.9)
    pitch = 220 + 260 * (1 - np.exp(-tt * 3))
    sig = np.zeros_like(tt)
    for k, det in enumerate((1.0, 1.06, 1.41, 1.5, 2.02)):
        phase = np.cumsum(pitch * det / SR)
        sig += ((phase % 1.0) * 2 - 1) / (k + 1)
    sig += rng.normal(0, 0.6, len(tt))
    sig = np.tanh(sig * 3.0) * env
    write_ogg(norm(sig), 'hollow_god/scream')

    # Шаг: глухой удар и гул
    tt = t(0.9)
    thump = np.sin(2 * np.pi * (48 - 20 * tt) * tt) * np.exp(-tt * 7)
    rumble = lowpass(rng.normal(0, 1, len(tt)), 0.01) * np.exp(-tt * 4) * 6
    click = rng.normal(0, 1, len(tt)) * np.exp(-tt * 90) * 0.4
    write_ogg(norm(thump + rumble + click), 'hollow_god/step')

    # Шёпот: шум с четырьмя «слогами» (be-lieve-in-me)
    tt = t(1.3)
    noise = rng.normal(0, 1, len(tt))
    breath = noise - lowpass(noise, 0.25)  # убрать низы
    sylls = [(0.08, 0.18), (0.30, 0.34), (0.70, 0.14), (0.90, 0.30)]
    shape = np.zeros_like(tt)
    for start, dur in sylls:
        x = (tt - start) / dur
        shape += np.where((x > 0) & (x < 1), np.sin(np.pi * np.clip(x, 0, 1)) ** 1.5, 0)
    formant = 0.6 + 0.4 * np.sin(2 * np.pi * 5 * tt)
    write_ogg(norm(breath * shape * formant, 0.7), 'hollow_god/whisper')

    # Гул God Us: бесшовная петля 12 с
    tt = t(12.0)
    drone = (np.sin(2 * np.pi * 55 * tt) * 0.5 + np.sin(2 * np.pi * 55.5 * tt) * 0.4
             + np.sin(2 * np.pi * 82.5 * tt) * 0.25 + np.sin(2 * np.pi * 110.25 * tt) * 0.12)
    air = lowpass(rng.normal(0, 1, len(tt)), 0.02) * 4
    fade = np.minimum(1, np.minimum(tt, 12 - tt) / 0.5)
    air *= fade
    swell = 0.75 + 0.25 * np.sin(2 * np.pi * tt / 12.0)
    write_ogg(norm((drone + air * 0.4) * swell, 0.6), 'god_us/drone')

    # Тиканье часов
    tt = t(0.18)
    tick = np.sin(2 * np.pi * 1400 * tt) * np.exp(-tt * 60) + rng.normal(0, 0.3, len(tt)) * np.exp(-tt * 200)
    write_ogg(norm(tick, 0.8), 'god_us/clock')

    # Выход: светлый перезвон
    tt = t(2.6)
    chime = np.zeros_like(tt)
    for i, f in enumerate((523.25, 659.25, 783.99, 1046.5, 1318.5)):
        start = i * 0.12
        x = np.clip(tt - start, 0, None)
        chime += np.where(tt >= start, np.sin(2 * np.pi * f * x) * np.exp(-x * 1.6), 0) / (1 + i * 0.3)
    write_ogg(norm(chime, 0.8), 'god_us/exit')

    # Музыка появления: ваш файл Arrival
    src = os.path.join(HERE, 'audio', 'arrival.mp3')
    if os.path.exists(src):
        out = os.path.join(ASSETS, 'sounds', 'hollow_god', 'arrival.ogg')
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', src, '-c:a', 'libvorbis', '-q:a', '4', out],
                       check=True)
    else:
        print('Нет tools/audio/arrival.mp3 - музыка не пересобрана')


def sounds_json():
    def entry(path, subtitle, stream=False):
        s = {'name': '%s:%s' % (MOD, path)}
        if stream:
            s['stream'] = True
        return {'sounds': [s], 'subtitle': 'subtitles.%s.%s' % (MOD, subtitle)}

    write_json(os.path.join(ASSETS, 'sounds.json'), {
        'hollow_god.arrival': entry('hollow_god/arrival', 'hollow_god.arrival', stream=True),
        'hollow_god.scream': entry('hollow_god/scream', 'hollow_god.scream'),
        'hollow_god.step': entry('hollow_god/step', 'hollow_god.step'),
        'hollow_god.whisper': entry('hollow_god/whisper', 'hollow_god.whisper'),
        'god_us.drone': entry('god_us/drone', 'god_us.drone'),
        'god_us.clock': entry('god_us/clock', 'god_us.clock'),
        'god_us.exit': entry('god_us/exit', 'god_us.exit'),
    })


if __name__ == '__main__':
    import hollow_god_shape
    hollow_god_shape.build()
    face_texture()
    particle_texture()
    block_textures()
    models_and_states()
    worldgen()
    loot()
    sounds_json()
    if '--sounds' in sys.argv:
        sounds()
    print('Готово.')
