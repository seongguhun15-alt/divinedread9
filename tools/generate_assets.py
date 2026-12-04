#!/usr/bin/env python3
"""
Divine Dread: генератор ассетов (Этап 1).
Создаёт текстуры (PNG), модели, blockstates, loot-таблицы блоков и NBT-структуру часовни.
Зависимостей нет (чистый Python 3). Запуск:  python3 tools/generate_assets.py
"""
import gzip
import json
import math
import os
import random
import struct
import zlib

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.normpath(os.path.join(HERE, '..', 'src', 'main', 'resources'))
ASSETS = os.path.join(RES, 'assets', 'divinedread')
DATA = os.path.join(RES, 'data', 'divinedread')
MOD = 'divinedread'


def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'wb') as f:
        f.write(data)


def write_json(path, obj):
    write(path, (json.dumps(obj, indent=2, ensure_ascii=False) + '\n').encode('utf-8'))


# ======================================================================
#  PNG
# ======================================================================
def clamp(v):
    return max(0, min(255, int(v)))


def shade(c, d):
    return (clamp(c[0] + d), clamp(c[1] + d), clamp(c[2] + d))


def mix(a, b, t):
    return tuple(clamp(a[i] + (b[i] - a[i]) * t) for i in range(3))


class Img:
    def __init__(self, w=16, h=16):
        self.w, self.h = w, h
        self.p = [[(0, 0, 0, 0)] * w for _ in range(h)]

    def set(self, x, y, c):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.p[y][x] = tuple(c) if len(c) == 4 else (c[0], c[1], c[2], 255)

    def get(self, x, y):
        return self.p[y][x]

    def rect(self, x0, y0, x1, y1, c):
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, c)

    def noise(self, base, amp, rng, box=None):
        x0, y0, x1, y1 = box or (0, 0, self.w - 1, self.h - 1)
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                self.set(x, y, shade(base, rng.randint(-amp, amp)))

    def save(self, path):
        raw = b''.join(b'\x00' + bytes(ch for px in row for ch in px) for row in self.p)

        def chunk(tag, data):
            body = tag + data
            return struct.pack('>I', len(data)) + body + struct.pack('>I', zlib.crc32(body) & 0xffffffff)

        png = (b'\x89PNG\r\n\x1a\n'
               + chunk(b'IHDR', struct.pack('>IIBBBBB', self.w, self.h, 8, 6, 0, 0, 0))
               + chunk(b'IDAT', zlib.compress(raw, 9))
               + chunk(b'IEND', b''))
        write(path, png)


def tex_path(kind, name):
    return os.path.join(ASSETS, 'textures', kind, name + '.png')


# ---------------------------------------------------------------- stone
def stone_texture(variant, seed):
    r = random.Random(seed)
    im = Img()
    im.noise((76, 76, 84), 9, r)
    mortar = (44, 44, 52)
    for x in range(16):
        im.set(x, 0, mortar)
        im.set(x, 8, mortar)
    for y in range(1, 8):
        im.set(3, y, mortar)
    for y in range(9, 16):
        im.set(11, y, mortar)
    for x in range(16):  # лёгкий блик сверху каждого ряда
        for y in (1, 9):
            im.set(x, y, shade(im.get(x, y)[:3], 10))
    for _ in range(2):  # трещины
        x, y = r.randint(2, 13), r.randint(0, 6)
        for _ in range(r.randint(5, 9)):
            im.set(x, y, (28, 28, 34))
            x = max(0, min(15, x + r.choice((-1, 0, 1))))
            y = min(15, y + 1)
    if variant == 'rusted':
        for x in range(16):
            if r.random() < 0.55:
                y0, ln = r.randint(0, 6), r.randint(4, 11)
                for i in range(ln):
                    t = r.uniform(0.35, 0.8) * (1 - i / (ln + 2))
                    im.set(x, y0 + i, mix(im.get(x, min(15, y0 + i))[:3], (128, 62, 28), t))
    elif variant == 'bloody':
        for _ in range(4):  # потёки
            x, y0, ln = r.randint(1, 14), r.randint(0, 4), r.randint(5, 12)
            for i in range(ln):
                im.set(x, y0 + i, (112, 10, 14))
            im.set(x, y0 + ln, (150, 16, 20))
        for _ in range(3):  # пятна
            cx, cy = r.randint(2, 13), r.randint(1, 8)
            for dx in range(-1, 2):
                for dy in range(-1, 2):
                    if r.random() < 0.7:
                        im.set(cx + dx, cy + dy, (96, 8, 12))
    return im


# ---------------------------------------------------------------- wood
def wood_texture():
    r = random.Random(11)
    im = Img()
    for x in range(16):
        off = r.randint(-7, 7)
        for y in range(16):
            im.set(x, y, shade((52, 34, 24), off + r.randint(-3, 3)))
    for y in range(16):
        im.set(0, y, (28, 18, 12))
        im.set(8, y, (28, 18, 12))
    for _ in range(3):  # трещины-сучки
        x, y = r.randint(1, 14), r.randint(0, 12)
        for i in range(3):
            im.set(x, y + i, (22, 14, 10))
    for _ in range(5):  # засохшая кровь
        x, y = r.randint(1, 14), r.randint(0, 12)
        for i in range(r.randint(2, 4)):
            im.set(x, y + i, (88, 10, 14))
    return im


# ---------------------------------------------------------------- figure
def figure_texture(with_face):
    r = random.Random(23 if not with_face else 24)
    im = Img()
    im.noise((112, 108, 112), 7, r)
    if not with_face:
        for y in (3, 5, 7, 9, 11):  # рёбра / сухожилия
            for x in range(3, 13):
                im.set(x, y, shade(im.get(x, y)[:3], -26))
        for x in range(16):
            im.set(x, 15, shade(im.get(x, 15)[:3], -30))
        return im
    # лицо: впалые щёки, ни рта, ни носа; только глаза
    for y in range(8, 15):
        for x in range(2, 14):
            im.set(x, y, shade(im.get(x, y)[:3], -14 - (y - 8) * 2))
    for y in range(0, 4):
        for x in range(16):
            im.set(x, y, shade(im.get(x, y)[:3], -22))
    for ex in (3, 10):
        for dx in range(-1, 4):
            for dy in range(-1, 3):
                im.set(ex + dx, 6 + dy, (150, 120, 60))
        im.rect(ex, 6, ex + 2, 7, (255, 246, 196))
        im.rect(ex + 1, 6, ex + 1, 7, (255, 255, 255))
    for x in (4, 11):  # короткие дорожки под глазами
        for y in range(9, 12):
            im.set(x, y, (82, 80, 84))
    return im


# ---------------------------------------------------------------- altar
def altar_top_texture():
    r = random.Random(31)
    im = Img()
    im.noise((38, 38, 46), 6, r)
    red = (118, 18, 24)
    for a in range(0, 360, 6):  # окружность
        x = 7.5 + 6.2 * math.cos(math.radians(a))
        y = 7.5 + 6.2 * math.sin(math.radians(a))
        im.set(int(round(x)), int(round(y)), red)
    for i in range(3, 13):  # крест
        im.set(8, i, red)
        im.set(7, i, shade(red, -30))
    for i in range(5, 11):
        im.set(i, 6, red)
        im.set(i, 7, shade(red, -30))
    for p in ((1, 1), (14, 1), (1, 14), (14, 14)):  # зарубки по углам
        im.set(p[0], p[1], (22, 22, 28))
    return im


def altar_side_texture():
    r = random.Random(32)
    im = Img()
    im.noise((46, 46, 54), 6, r)
    for x in (3, 7, 11):
        for y in range(2, 14):
            im.set(x, y, (28, 28, 36))
    for x in range(16):
        im.set(x, 0, (24, 24, 30))
        im.set(x, 15, (24, 24, 30))
    return im


# ---------------------------------------------------------------- candle
def candle_texture():
    r = random.Random(41)
    im = Img()
    im.noise((214, 198, 158), 8, r)
    for _ in range(4):  # подтёки воска
        x, y0 = r.randint(3, 12), r.randint(3, 7)
        for i in range(r.randint(3, 6)):
            im.set(x, y0 + i, shade((214, 198, 158), -22))
    im.set(0, 0, (255, 196, 64))  # пиксель пламени (используется моделью)
    im.set(1, 0, (255, 196, 64))
    im.set(0, 1, (255, 196, 64))
    im.set(1, 1, (255, 196, 64))
    return im


# ---------------------------------------------------------------- items (16x16)
def from_map(rows, palette):
    im = Img()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != '.':
                im.set(x, y, palette[ch])
    return im


def icon_book():
    rows = [
        '................',
        '..kkkkkkkkkkkk..',
        '.kLLLLLLLLLLLLk.',
        '.kLddddddddddLk.',
        '.kLdddggddddLLk.',
        '.kLdddggddddLLk.',
        '.kLdggggggddLLk.',
        '.kLdggggggddLLk.',
        '.kLdddggddddLLk.',
        '.kLdddggddddLLk.',
        '.kLdddggddddLLk.',
        '.kLddddddddddLk.',
        '.kLLLLLLLLLLLLk.',
        '..kpppppppppk...',
        '...kkkkkkkkkk...',
        '................',
    ]
    pal = {'k': (20, 10, 12), 'L': (74, 30, 34), 'd': (52, 20, 24), 'g': (196, 172, 98), 'p': (186, 176, 150)}
    return from_map(rows, pal)


def icon_crown():
    rows = [
        '................',
        '................',
        '..t..t..t..t.t..',
        '..t..tt.t.tt.t..',
        '.tt.ttt.tt.tt.t.',
        '.tbtttbttbtttbt.',
        '.tttttttttttttt.',
        '.tdddddddddddtt.',
        '..tbdddddddbdt..',
        '..tt.......ttt..',
        '...r.......r....',
        '................',
        '................',
        '................',
        '................',
        '................',
    ]
    pal = {'t': (70, 48, 28), 'b': (110, 78, 44), 'd': (40, 26, 16), 'r': (150, 16, 20)}
    return from_map(rows, pal)


def icon_candle():
    rows = [
        '................',
        '.......y........',
        '......yoy.......',
        '......yoy.......',
        '.......o........',
        '.......k........',
        '......wWw.......',
        '......wWw.......',
        '......wWd.......',
        '......wWd.......',
        '......wWd.......',
        '.....wwWdd......',
        '....bbbbbbb.....',
        '....bkkkkkb.....',
        '................',
        '................',
    ]
    pal = {'y': (255, 214, 96), 'o': (255, 150, 40), 'k': (40, 30, 24), 'w': (232, 218, 180),
           'W': (210, 194, 154), 'd': (160, 146, 112), 'b': (74, 60, 40)}
    return from_map(rows, pal)


def icon_crucifix():
    rows = [
        '......ww........',
        '......ww........',
        '..wwwwwwwwww....',
        '..wwwwwwwwww....',
        '......ww........',
        '..f...gg...f....',
        '..ff.gggg.ff....',
        '...ffgggggf.....',
        '.....gggg.......',
        '.....gggg.......',
        '......gg........',
        '......ww........',
        '......ww........',
        '......ww........',
        '......ww........',
        '................',
    ]
    pal = {'w': (66, 42, 28), 'g': (120, 116, 120), 'f': (150, 146, 150)}
    im = from_map(rows, pal)
    im.set(6, 4, (255, 240, 170))
    im.set(7, 4, (255, 240, 170))
    return im


def armor_layer_thorn():
    r = random.Random(51)
    im = Img(64, 32)
    band = (58, 36, 22)
    for x in range(0, 32):
        for y in (9, 10):
            im.set(x, y, shade(band, r.randint(-8, 8)))
    for x in range(0, 32):
        if x % 2 == 0:
            im.set(x, 8, (40, 26, 16))
        if x % 3 == 0:
            im.set(x, 11, (46, 30, 18))
        if x % 7 == 3:
            im.set(x, 12, (140, 14, 18))
    return im


def generate_textures():
    stone_texture('plain', 1).save(tex_path('block', 'stone_cross'))
    stone_texture('rusted', 2).save(tex_path('block', 'rusted_stone_cross'))
    stone_texture('bloody', 3).save(tex_path('block', 'bloody_stone_cross'))
    wood_texture().save(tex_path('block', 'crucifix_wood'))
    figure_texture(False).save(tex_path('block', 'crucifix_figure'))
    figure_texture(True).save(tex_path('block', 'crucifix_face'))
    altar_top_texture().save(tex_path('block', 'altar_top'))
    altar_side_texture().save(tex_path('block', 'altar_side'))
    candle_texture().save(tex_path('block', 'relic_candle'))
    icon_book().save(tex_path('item', 'sacred_book'))
    icon_crown().save(tex_path('item', 'thorn_crown'))
    icon_candle().save(tex_path('item', 'relic_candle'))
    icon_crucifix().save(tex_path('item', 'crucifix'))
    armor_layer_thorn().save(os.path.join(ASSETS, 'textures', 'models', 'armor', 'thorn_layer_1.png'))


# ======================================================================
#  Модели
# ======================================================================
FACES = ['north', 'east', 'south', 'west', 'up', 'down']


def cube(frm, to, tex, uv=None, rot=None, shade_on=True, face_overrides=None):
    el = {'from': list(frm), 'to': list(to), 'faces': {}}
    if rot:
        el['rotation'] = rot
    if not shade_on:
        el['shade'] = False
    for f in FACES:
        d = {'texture': '#' + tex}
        if uv:
            d['uv'] = list(uv)
        el['faces'][f] = d
    for f, d in (face_overrides or {}).items():
        el['faces'][f] = d
    return el


def block_model(textures, elements):
    return {'parent': 'minecraft:block/block', 'textures': textures, 'elements': elements}


def tx(name):
    return '%s:block/%s' % (MOD, name)


def cross_model(texture):
    return block_model(
        {'particle': tx(texture), 'tex': tx(texture)},
        [cube((3, 0, 3), (13, 3, 13), 'tex'),
         cube((6, 3, 6), (10, 16, 10), 'tex'),
         cube((1, 9, 6), (15, 13, 10), 'tex')])


CRUCIFIX_TEX = {
    'particle': tx('crucifix_wood'), 'wood': tx('crucifix_wood'),
    'figure': tx('crucifix_figure'), 'face': tx('crucifix_face'), 'stone': tx('stone_cross'),
}


def crucifix_models():
    bottom = [
        cube((2, 0, 5), (14, 3, 14), 'stone'),
        cube((6, 3, 8), (10, 16, 11), 'wood'),
        cube((6.5, 7, 6), (9.5, 16, 8), 'figure'),                 # ноги
        cube((6, 5.5, 5.5), (10, 7, 8.5), 'figure'),               # стопы
        cube((7.4, 9, 5.5), (8.6, 10.2, 6), 'wood'),               # гвоздь
    ]
    middle = [
        cube((6, 0, 8), (10, 16, 11), 'wood'),
        cube((0, 9, 8), (16, 13, 11), 'wood'),
        cube((6, 0, 6), (10, 10, 8.5), 'figure'),                  # торс
        cube((4.5, 10, 6), (11.5, 12.5, 8.5), 'figure'),           # плечи
        cube((0.5, 10, 6), (4.5, 12, 7.5), 'figure'),              # руки вытянуты
        cube((11.5, 10, 6), (15.5, 12, 7.5), 'figure'),
        cube((0, 6.5, 6), (1.5, 11, 7.5), 'figure'),               # неестественно длинные кисти
        cube((14.5, 6.5, 6), (16, 11, 7.5), 'figure'),
        cube((7, 12.5, 6.5), (9, 16, 8), 'figure'),                # шея
    ]
    head_rot = {'origin': [8, 2, 7], 'axis': 'z', 'angle': 22.5}
    top = [
        cube((6, 0, 8), (10, 9, 11), 'wood'),
        cube((7, 0, 6.5), (9, 2, 8), 'figure'),
        cube((5, 1.5, 5.5), (11, 8, 8.5), 'figure', rot=head_rot,
             face_overrides={'north': {'texture': '#face', 'uv': [0, 0, 16, 16]}}),
        cube((4.8, 5.6, 5.3), (11.2, 6.6, 8.7), 'wood', rot=head_rot),   # терновый венец
    ]
    return {'crucifix_bottom': bottom, 'crucifix_middle': middle, 'crucifix_top': top}


def altar_models():
    base = [
        cube((1, 0, 1), (15, 2, 15), 'side'),
        cube((4, 2, 4), (12, 10, 12), 'side'),
        cube((0, 10, 0), (16, 14, 16), 'side', face_overrides={'up': {'texture': '#top', 'uv': [0, 0, 16, 16]}}),
    ]
    tex = {'particle': tx('altar_side'), 'side': tx('altar_side'), 'top': tx('altar_top'), 'candle': tx('relic_candle')}
    lit = base + [
        cube((6.5, 14, 6.5), (9.5, 19, 9.5), 'candle', uv=[4, 4, 12, 12]),
        cube((7.5, 19, 7.5), (8.5, 21.5, 8.5), 'candle', uv=[0, 0, 2, 2], shade_on=False),
    ]
    return block_model(tex, base), block_model(tex, lit)


def candle_model():
    return block_model(
        {'particle': tx('relic_candle'), 'candle': tx('relic_candle')},
        [cube((6, 0, 6), (10, 9, 10), 'candle', uv=[4, 4, 12, 12]),
         cube((7.5, 9, 7.5), (8.5, 11.5, 8.5), 'candle', uv=[0, 0, 2, 2], shade_on=False)])


def facing_variants(model_for, extra_key=None, extra_values=None):
    rotations = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    variants = {}
    for facing, y in rotations.items():
        for ev in (extra_values or [None]):
            key = 'facing=%s' % facing
            if extra_key:
                key += ',%s=%s' % (extra_key, ev)
            v = {'model': model_for(ev)}
            if y:
                v['y'] = y
            variants[key] = v
    return {'variants': variants}


def generate_models():
    models = os.path.join(ASSETS, 'models')
    blockstates = os.path.join(ASSETS, 'blockstates')

    for name in ('stone_cross', 'rusted_stone_cross', 'bloody_stone_cross'):
        write_json(os.path.join(models, 'block', name + '.json'), cross_model(name))
        write_json(os.path.join(models, 'item', name + '.json'), {'parent': '%s:block/%s' % (MOD, name)})
        write_json(os.path.join(blockstates, name + '.json'),
                   facing_variants(lambda _ev, n=name: '%s:block/%s' % (MOD, n)))

    for part, elements in crucifix_models().items():
        write_json(os.path.join(models, 'block', part + '.json'), block_model(CRUCIFIX_TEX, elements))
    write_json(os.path.join(blockstates, 'crucifix.json'),
               facing_variants(lambda p: '%s:block/crucifix_%s' % (MOD, p), 'part', ['bottom', 'middle', 'top']))
    write_json(os.path.join(models, 'item', 'crucifix.json'),
               {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:item/crucifix' % MOD}})

    altar, altar_lit = altar_models()
    write_json(os.path.join(models, 'block', 'altar.json'), altar)
    write_json(os.path.join(models, 'block', 'altar_lit.json'), altar_lit)
    write_json(os.path.join(blockstates, 'altar.json'), {'variants': {
        'lit=false': {'model': '%s:block/altar' % MOD},
        'lit=true': {'model': '%s:block/altar_lit' % MOD}}})
    write_json(os.path.join(models, 'item', 'altar.json'), {'parent': '%s:block/altar' % MOD})

    write_json(os.path.join(models, 'block', 'relic_candle.json'), candle_model())
    write_json(os.path.join(blockstates, 'relic_candle.json'), {'variants': {'': {'model': '%s:block/relic_candle' % MOD}}})
    write_json(os.path.join(models, 'item', 'relic_candle.json'),
               {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:item/relic_candle' % MOD}})

    for item in ('sacred_book', 'thorn_crown'):
        write_json(os.path.join(models, 'item', item + '.json'),
                   {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:item/%s' % (MOD, item)}})


# ======================================================================
#  Loot-таблицы блоков
# ======================================================================
def block_loot(name, conditions=None):
    pool = {'rolls': 1.0, 'bonus_rolls': 0.0,
            'entries': [{'type': 'minecraft:item', 'name': '%s:%s' % (MOD, name)}],
            'conditions': [{'condition': 'minecraft:survives_explosion'}]}
    if conditions:
        pool['conditions'] = conditions + pool['conditions']
    return {'type': 'minecraft:block', 'pools': [pool]}


def generate_loot():
    d = os.path.join(DATA, 'loot_tables', 'blocks')
    for n in ('stone_cross', 'rusted_stone_cross', 'bloody_stone_cross', 'altar', 'relic_candle'):
        write_json(os.path.join(d, n + '.json'), block_loot(n))
    write_json(os.path.join(d, 'crucifix.json'), block_loot('crucifix', [{
        'condition': 'minecraft:block_state_property', 'block': '%s:crucifix' % MOD,
        'properties': {'part': 'bottom'}}]))


# ======================================================================
#  NBT / структура часовни
# ======================================================================
def n_str(s):
    b = s.encode('utf-8')
    return struct.pack('>H', len(b)) + b


class Tag:
    def __init__(self, tid, payload):
        self.tid, self.payload = tid, payload


def Int(v): return Tag(3, struct.pack('>i', v))
def Str(v): return Tag(8, n_str(v))


def List(tid, items):
    return Tag(9, struct.pack('>bi', tid, len(items)) + b''.join(i.payload for i in items))


def Comp(d):
    out = b''
    for k, t in d.items():
        out += struct.pack('>b', t.tid) + n_str(k) + t.payload
    return Tag(10, out + b'\x00')


def build_chapel():
    rng = random.Random(1337)
    SX, SY, SZ = 11, 11, 15
    ox, oz = 1, 2
    B = {}
    AIR = 'minecraft:air'

    def put(x, y, z, name, **props):
        B[(x, y, z)] = (name, {k: str(v).lower() if isinstance(v, bool) else str(v) for k, v in props.items()})

    # очистка объёма
    for x in range(1, SX - 1):
        for y in range(1, SY):
            for z in range(SZ):
                put(x, y, z, AIR)

    wall_blocks = ['minecraft:stone_bricks'] * 6 + ['minecraft:mossy_stone_bricks'] * 2 + ['minecraft:cracked_stone_bricks'] * 2

    # пол и крыльцо
    for x in range(1, SX - 1):
        for z in range(SZ):
            if z < oz:
                put(x, 0, z, 'minecraft:cobblestone' if rng.random() < 0.7 else 'minecraft:mossy_cobblestone')
            else:
                put(x, 0, z, rng.choice(['minecraft:stone_bricks', 'minecraft:stone_bricks',
                                         'minecraft:mossy_stone_bricks', 'minecraft:cracked_stone_bricks']))
    for z in range(oz + 1, oz + 8):  # дорожка к алтарю
        put(ox + 4, 0, z, 'minecraft:polished_blackstone_bricks')

    # стены
    for y in range(1, 6):
        for x in range(ox, ox + 9):
            for z in range(oz, oz + 13):
                if x in (ox, ox + 8) or z in (oz, oz + 12):
                    if y >= 4 and rng.random() < 0.12:
                        continue  # руины
                    put(x, y, z, rng.choice(wall_blocks))
    for z in (oz + 4, oz + 7, oz + 10):  # окна
        for y in (2, 3, 4):
            put(ox, y, z, AIR)
            put(ox + 8, y, z, AIR)
    for y in (1, 2, 3):  # вход
        put(ox + 4, y, oz, AIR)

    # фронтоны и крыша
    for k in range(4):
        y = 6 + k
        for z in (oz, oz + 12):
            for x in range(ox + 1 + k, ox + 8 - k):
                put(x, y, z, rng.choice(wall_blocks))
    for k in range(4):
        for z in range(oz, oz + 13):
            if rng.random() > 0.08:
                put(ox + k, 6 + k, z, 'minecraft:stone_brick_stairs', facing='east', half='bottom')
            if rng.random() > 0.08:
                put(ox + 8 - k, 6 + k, z, 'minecraft:stone_brick_stairs', facing='west', half='bottom')
    for z in range(oz, oz + 13):
        if rng.random() > 0.1:
            put(ox + 4, 10, z, 'minecraft:stone_bricks')

    # скамьи
    for z in (oz + 3, oz + 5, oz + 7):
        for x in (ox + 1, ox + 2, ox + 3, ox + 5, ox + 6, ox + 7):
            if rng.random() < 0.8:
                put(x, 1, z, 'minecraft:dark_oak_slab', type='bottom')

    # возвышение
    for x in range(ox + 2, ox + 7):
        put(x, 1, oz + 8, 'minecraft:stone_brick_stairs', facing='south', half='bottom')
        for z in range(oz + 9, oz + 12):
            put(x, 1, z, 'minecraft:polished_blackstone_bricks' if x == ox + 4 else 'minecraft:stone_bricks')

    # алтарь, распятие, сундук
    put(ox + 4, 2, oz + 9, '%s:altar' % MOD, lit=False)
    for i, part in enumerate(('bottom', 'middle', 'top')):
        put(ox + 4, 2 + i, oz + 11, '%s:crucifix' % MOD, facing='north', part=part)
    put(ox + 6, 2, oz + 11, 'minecraft:chest', facing='north', type='single', waterlogged=False)

    # свечи-реликвии
    for p in ((ox + 3, 2, oz + 9), (ox + 5, 2, oz + 9), (ox + 2, 2, oz + 11),
              (ox + 1, 1, oz + 1), (ox + 7, 1, oz + 1)):
        put(p[0], p[1], p[2], '%s:relic_candle' % MOD)

    # кресты
    put(2, 1, 1, '%s:stone_cross' % MOD, facing='north')
    put(8, 1, 1, '%s:rusted_stone_cross' % MOD, facing='north')
    put(ox + 1, 1, oz + 10, '%s:bloody_stone_cross' % MOD, facing='east')

    # паутина и мох
    for p in ((ox + 1, 5, oz + 1), (ox + 7, 5, oz + 11), (ox + 1, 5, oz + 11), (ox + 7, 5, oz + 1)):
        put(p[0], p[1], p[2], 'minecraft:cobweb')
    for x in range(ox + 1, ox + 8):
        for z in range(oz + 1, oz + 8):
            if B.get((x, 1, z), (AIR,))[0] == AIR and rng.random() < 0.08:
                put(x, 1, z, 'minecraft:moss_carpet')

    # --- сериализация ---
    palette, pal_index, blocks = [], {}, []
    for (x, y, z), (name, props) in sorted(B.items()):
        key = (name, tuple(sorted(props.items())))
        if key not in pal_index:
            pal_index[key] = len(palette)
            entry = {'Name': Str(name)}
            if props:
                entry['Properties'] = Comp({k: Str(v) for k, v in props.items()})
            palette.append(Comp(entry))
        b = {'pos': List(3, [Int(x), Int(y), Int(z)]), 'state': Int(pal_index[key])}
        if name == 'minecraft:chest':
            b['nbt'] = Comp({'id': Str('minecraft:chest'), 'LootTable': Str('%s:chests/chapel' % MOD)})
        blocks.append(Comp(b))

    root = Comp({
        'DataVersion': Int(3465),
        'size': List(3, [Int(SX), Int(SY), Int(SZ)]),
        'palette': List(10, palette),
        'blocks': List(10, blocks),
        'entities': List(10, []),
    })
    data = struct.pack('>b', 10) + n_str('') + root.payload
    write(os.path.join(DATA, 'structures', 'chapel.nbt'), gzip.compress(data))
    print('chapel: %d блоков, палитра %d' % (len(blocks), len(palette)))


if __name__ == '__main__':
    generate_textures()
    generate_models()
    generate_loot()
    build_chapel()
    print('Готово.')
