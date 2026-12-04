#!/usr/bin/env python3
"""
Divine Dread: ресурсы кладбищ, хоровода, измерения Хора, Filler и шкафов.
Текстуры/модели/JSON - чистый Python 3. Звуки (--sounds) - numpy + ffmpeg.
"""
import math
import os
import random
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from generate_assets import Img, write_json, shade, mix, ASSETS, DATA, MOD  # noqa: E402

TEX = os.path.join(ASSETS, 'textures')
MDL = os.path.join(ASSETS, 'models')
BS = os.path.join(ASSETS, 'blockstates')


def save(img, *parts):
    img.save(os.path.join(TEX, *parts))


# ======================================================================
#  Текстуры блоков
# ======================================================================
def grave_soil():
    rng = random.Random(31)
    im = Img()
    im.noise((74, 56, 40), 12, rng)
    for _ in range(14):
        im.set(rng.randrange(16), rng.randrange(16), (52, 38, 26))
    for _ in range(3):  # обломки костей
        x, y = rng.randrange(14), rng.randrange(15)
        im.set(x, y, (208, 200, 178))
        im.set(x + 1, y, (186, 178, 156))
    for _ in range(5):  # камешки
        im.set(rng.randrange(16), rng.randrange(16), (110, 108, 104))
    return im


def wardrobe_textures():
    rng = random.Random(41)
    side = Img()
    for y in range(16):
        for x in range(16):
            plank = (y // 4) % 2
            c = shade((66, 44, 28) if plank else (60, 40, 25), rng.randint(-6, 6))
            if y % 4 == 3:
                c = shade(c, -18)
            side.set(x, y, c)
    for y in range(16):
        side.set(0, y, (44, 30, 18))
        side.set(15, y, (44, 30, 18))
    save(side, 'block', 'wardrobe_side.png')

    door = Img()
    for y in range(16):
        for x in range(16):
            frame = x in (0, 1, 14, 15) or y in (0, 15)
            slat = (y % 3 == 1) and not frame and 2 < x < 13
            if slat:
                door.set(x, y, (0, 0, 0, 0))  # щель: изнутри видно комнату
            else:
                c = (72, 48, 30) if frame else (82, 56, 34)
                door.set(x, y, shade(c, rng.randint(-6, 6)))
    door.set(12, 8, (170, 150, 90))  # ручка
    save(door, 'block', 'wardrobe_door.png')

    inner = Img()
    inner.noise((34, 24, 16), 5, rng)
    save(inner, 'block', 'wardrobe_inner.png')


def choir_exit():
    rng = random.Random(51)
    im = Img(16, 64)
    for frame in range(4):
        for y in range(16):
            for x in range(16):
                wave = math.sin(x * 0.8 + frame * 1.5 + y * 0.2)
                a = int(120 + 60 * wave + rng.randint(-12, 12))
                edge = min(x, 15 - x)
                if edge < 2:
                    a = int(a * (0.4 + 0.3 * edge))
                im.set(x, frame * 16 + y, (90 + int(30 * wave), 230, 120, max(30, min(230, a))))
    save(im, 'block', 'choir_exit.png')
    with open(os.path.join(TEX, 'block', 'choir_exit.png.mcmeta'), 'w') as f:
        f.write('{"animation": {"frametime": 4, "interpolate": true}}\n')


# ======================================================================
#  Существа
# ======================================================================
def box_faces(u, v, w, h, d):
    return [('up', u + d, v, w, d), ('down', u + d + w, v, w, d), ('east', u, v + d, d, h),
            ('north', u + d, v + d, w, h), ('west', u + d + w, v + d, d, h), ('south', u + 2 * d + w, v + d, w, h)]


def fill_box(img, u, v, w, h, d, fn):
    for face, x0, y0, fw, fh in box_faces(u, v, w, h, d):
        for y in range(y0, y0 + fh):
            for x in range(x0, x0 + fw):
                img.set(x, y, fn(face, x - x0, y - y0, fw, fh))


def choir_member(variant):
    rng = random.Random(60 + variant)
    robe = [(58, 50, 46), (46, 44, 52), (62, 54, 40)][variant]
    im = Img(64, 64)
    skin = (196, 170, 150)

    def head(face, x, y, w, h):
        if face == 'up' or y < 3:
            return shade((40, 30, 24), rng.randint(-6, 6))  # волосы
        return shade(skin, rng.randint(-6, 6))

    def censor(face, x, y, w, h):
        c = 240 + rng.randint(-5, 4)
        return (c, c, c - 3)

    def cloth(face, x, y, w, h):
        c = shade(robe, rng.randint(-7, 7))
        if y in (h // 2, h // 2 + 1) and face in ('north', 'south', 'east', 'west') and h > 10:
            c = (120, 96, 60)  # верёвочный пояс
        return c

    def arm(face, x, y, w, h):
        return shade(skin, rng.randint(-6, 6)) if y >= h - 2 else shade(robe, rng.randint(-7, 7))

    def leg(face, x, y, w, h):
        return shade((40, 34, 30), rng.randint(-5, 5)) if y >= h - 2 else shade(mix(robe, (0, 0, 0), 0.25),
                                                                                  rng.randint(-6, 6))

    fill_box(im, 0, 0, 8, 8, 8, head)
    fill_box(im, 32, 0, 9, 9, 1, censor)
    fill_box(im, 16, 16, 8, 12, 4, cloth)
    fill_box(im, 0, 32, 9, 8, 5, cloth)
    fill_box(im, 40, 16, 3, 12, 3, arm)
    fill_box(im, 52, 16, 3, 12, 3, arm)
    fill_box(im, 32, 32, 4, 12, 4, leg)
    fill_box(im, 48, 32, 4, 12, 4, leg)
    save(im, 'entity', 'choir_member_%d.png' % variant)


def filler():
    rng = random.Random(70)
    im = Img(64, 32)

    def black(face, x, y, w, h):
        v = rng.randint(6, 13)
        return (v, v, v + 2)

    fill_box(im, 0, 0, 6, 8, 6, black)
    fill_box(im, 24, 0, 6, 14, 3, black)
    fill_box(im, 42, 0, 2, 20, 2, black)
    fill_box(im, 50, 0, 3, 18, 3, black)
    save(im, 'entity', 'filler.png')

    # Скример: в серой ряби - абсолютно чёрная фигура в упор
    face = Img(128, 128)
    for y in range(128):
        for x in range(128):
            v = 30 + rng.randint(-14, 14)
            face.set(x, y, (v, v, v))
    for y in range(128):
        for x in range(128):
            dx, dy = (x - 64) / 34.0, (y - 46) / 42.0
            head = dx * dx + dy * dy < 1.0
            shoulders = y > 82 and abs(x - 64) < 30 + (y - 82) * 0.9
            if head or shoulders:
                face.set(x, y, (2, 2, 3))
    save(face, 'gui', 'filler_face.png')


# ======================================================================
#  Модели и blockstates
# ======================================================================
def models():
    write_json(os.path.join(MDL, 'block', 'grave_soil.json'),
               {'parent': 'minecraft:block/cube_all', 'textures': {'all': '%s:block/grave_soil' % MOD}})
    write_json(os.path.join(BS, 'grave_soil.json'), {'variants': {'': {'model': '%s:block/grave_soil' % MOD}}})
    write_json(os.path.join(MDL, 'item', 'grave_soil.json'), {'parent': '%s:block/grave_soil' % MOD})

    write_json(os.path.join(MDL, 'block', 'choir_exit.json'), {
        'parent': 'minecraft:block/cross', 'render_type': 'minecraft:translucent',
        'textures': {'cross': '%s:block/choir_exit' % MOD, 'particle': '%s:block/choir_exit' % MOD}})
    write_json(os.path.join(BS, 'choir_exit.json'), {'variants': {'': {'model': '%s:block/choir_exit' % MOD}}})
    write_json(os.path.join(MDL, 'item', 'choir_exit.json'),
               {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:block/choir_exit' % MOD}})

    # Шкаф: модель для facing=north (лицом на -Z), остальное - поворотом в blockstate
    tex = {'side': '%s:block/wardrobe_side' % MOD, 'door': '%s:block/wardrobe_door' % MOD,
           'inner': '%s:block/wardrobe_inner' % MOD, 'particle': '%s:block/wardrobe_side' % MOD}

    def faces(t, inner='#inner'):
        return {d: {'texture': t if d not in ('south',) else t} for d in
                ('north', 'south', 'east', 'west', 'up', 'down')}

    def panel(frm, to, outer='#side'):
        return {'from': frm, 'to': to, 'faces': {
            'north': {'texture': outer}, 'south': {'texture': '#inner'}, 'east': {'texture': '#side'},
            'west': {'texture': '#side'}, 'up': {'texture': '#side'}, 'down': {'texture': '#side'}}}

    def door(open_):
        if open_:  # дверца распахнута вдоль левого края наружу
            return {'from': [0, 0, -14], 'to': [1, 16, 0], 'faces': {
                'east': {'texture': '#door'}, 'west': {'texture': '#door'}, 'north': {'texture': '#side'},
                'south': {'texture': '#side'}, 'up': {'texture': '#side'}, 'down': {'texture': '#side'}}}
        return {'from': [0, 0, 0], 'to': [16, 16, 1], 'faces': {
            'north': {'texture': '#door'}, 'south': {'texture': '#door'}, 'east': {'texture': '#side'},
            'west': {'texture': '#side'}, 'up': {'texture': '#side'}, 'down': {'texture': '#side'}}}

    for half in ('lower', 'upper'):
        for open_ in (False, True):
            els = [
                {'from': [0, 0, 15], 'to': [16, 16, 16], 'faces': {
                    'north': {'texture': '#inner'}, 'south': {'texture': '#side'}, 'east': {'texture': '#side'},
                    'west': {'texture': '#side'}, 'up': {'texture': '#side'}, 'down': {'texture': '#side'}}},
                {'from': [0, 0, 0], 'to': [1, 16, 15], 'faces': {
                    'east': {'texture': '#inner'}, 'west': {'texture': '#side'}, 'north': {'texture': '#side'},
                    'south': {'texture': '#side'}, 'up': {'texture': '#side'}, 'down': {'texture': '#side'}}},
                {'from': [15, 0, 0], 'to': [16, 16, 15], 'faces': {
                    'west': {'texture': '#inner'}, 'east': {'texture': '#side'}, 'north': {'texture': '#side'},
                    'south': {'texture': '#side'}, 'up': {'texture': '#side'}, 'down': {'texture': '#side'}}},
                door(open_),
            ]
            if half == 'lower':
                els.append({'from': [1, 0, 1], 'to': [15, 1, 15], 'faces': {
                    'up': {'texture': '#inner'}, 'down': {'texture': '#side'}}})
            else:
                els.append({'from': [0, 15, 0], 'to': [16, 16, 16], 'faces': {
                    'up': {'texture': '#side'}, 'down': {'texture': '#inner'}, 'north': {'texture': '#side'},
                    'south': {'texture': '#side'}, 'east': {'texture': '#side'}, 'west': {'texture': '#side'}}})
            name = 'wardrobe_%s_%s' % (half, 'open' if open_ else 'closed')
            write_json(os.path.join(MDL, 'block', name + '.json'), {
                'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
                'textures': tex, 'elements': els})
    variants = {}
    for facing, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
        for half in ('lower', 'upper'):
            for open_ in ('false', 'true'):
                m = {'model': '%s:block/wardrobe_%s_%s' % (MOD, half, 'open' if open_ == 'true' else 'closed')}
                if y:
                    m['y'] = y
                variants['facing=%s,half=%s,open=%s' % (facing, half, open_)] = m
    write_json(os.path.join(BS, 'wardrobe.json'), {'variants': variants})
    write_json(os.path.join(MDL, 'item', 'wardrobe.json'),
               {'parent': 'minecraft:item/generated', 'textures': {'layer0': '%s:block/wardrobe_door' % MOD}})


# ======================================================================
#  Генерация мира: кладбища в обычном мире и измерение Хора
# ======================================================================
def worldgen():
    for size, chance in (('small', 110), ('large', 260), ('giant', 650)):
        name = 'graveyard_' + size
        write_json(os.path.join(DATA, 'worldgen', 'configured_feature', name + '.json'),
                   {'type': '%s:%s' % (MOD, name), 'config': {}})
        write_json(os.path.join(DATA, 'worldgen', 'placed_feature', name + '.json'),
                   {'feature': '%s:%s' % (MOD, name),
                    'placement': [{'type': 'minecraft:rarity_filter', 'chance': chance}, {'type': 'minecraft:biome'}]})
        write_json(os.path.join(DATA, 'forge', 'biome_modifier', name + '.json'), {
            'type': 'forge:add_features',
            'biomes': '#%s:has_abandoned_chapel' % MOD,
            'features': '%s:%s' % (MOD, name),
            'step': 'surface_structures',
        })

    write_json(os.path.join(DATA, 'dimension_type', 'choir.json'), {
        'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0,
        'has_skylight': False, 'has_ceiling': True, 'ambient_light': 0.0, 'fixed_time': 18000,
        'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0,
        'piglin_safe': False, 'bed_works': False, 'respawn_anchor_works': False, 'has_raids': False,
        'logical_height': 128, 'min_y': 0, 'height': 128,
        'infiniburn': '#minecraft:infiniburn_overworld', 'effects': 'minecraft:the_nether',
    })
    write_json(os.path.join(DATA, 'dimension', 'choir.json'), {
        'type': '%s:choir' % MOD,
        'generator': {'type': 'minecraft:flat', 'settings': {
            'biome': '%s:choir' % MOD, 'lakes': False, 'features': False,
            'layers': [{'block': 'minecraft:bedrock', 'height': 1}, {'block': 'minecraft:deepslate', 'height': 100}]}},
    })
    write_json(os.path.join(DATA, 'worldgen', 'biome', 'choir.json'), {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        'effects': {'sky_color': 0, 'fog_color': 0x0A0A0C, 'water_color': 0x3F76E4, 'water_fog_color': 0x050533,
                    'ambient_sound': '%s:choir.hum' % MOD,
                    'mood_sound': {'sound': 'minecraft:ambient.cave', 'tick_delay': 3000,
                                   'block_search_extent': 8, 'offset': 2.0}},
        'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': [],
    })


# ======================================================================
#  Лут
# ======================================================================
def item(name, weight, lo=1, hi=1, extra=None):
    e = {'type': 'minecraft:item', 'name': name, 'weight': weight}
    f = []
    if hi > 1 or lo != 1:
        f.append({'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}})
    if extra:
        f.extend(extra)
    if f:
        e['functions'] = f
    return e


def chest(lo, hi, entries):
    return {'type': 'minecraft:chest',
            'pools': [{'rolls': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}, 'entries': entries}]}


def loot():
    m = 'minecraft:'
    worn = [{'function': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': 0.3, 'max': 0.8}}]
    ench = [{'function': 'minecraft:enchant_randomly'}]
    d = os.path.join(DATA, 'loot_tables', 'chests')
    write_json(os.path.join(d, 'graves', 'small.json'), chest(2, 4, [
        item(m + 'bone', 12, 1, 4), item(m + 'rotten_flesh', 8, 1, 3), item(m + 'gold_nugget', 8, 2, 7),
        item(m + 'iron_nugget', 6, 2, 6), item(m + 'candle', 4), item(m + 'paper', 4, 1, 3),
        item('%s:relic_candle' % MOD, 2)]))
    write_json(os.path.join(d, 'graves', 'large.json'), chest(3, 6, [
        item(m + 'bone', 10, 2, 5), item(m + 'gold_ingot', 6, 1, 3), item(m + 'iron_ingot', 6, 1, 3),
        item(m + 'emerald', 4, 1, 2), item(m + 'iron_sword', 3, extra=worn), item(m + 'golden_apple', 2),
        item(m + 'book', 3, extra=ench), item('%s:relic_candle' % MOD, 4, 1, 2), item(m + 'skeleton_skull', 1)]))
    write_json(os.path.join(d, 'graves', 'giant.json'), chest(4, 7, [
        item(m + 'bone', 8, 2, 6), item(m + 'gold_ingot', 8, 2, 5), item(m + 'diamond', 3, 1, 2),
        item(m + 'emerald', 6, 1, 4), item(m + 'golden_apple', 3), item(m + 'iron_chestplate', 2, extra=worn),
        item(m + 'book', 4, extra=ench), item('%s:sacred_book' % MOD, 2), item('%s:relic_candle' % MOD, 4, 1, 3)]))
    write_json(os.path.join(d, 'graves', 'crypt.json'), chest(5, 8, [
        item(m + 'gold_block', 3), item(m + 'diamond', 6, 1, 3), item(m + 'enchanted_golden_apple', 1),
        item(m + 'totem_of_undying', 1), item(m + 'golden_sword', 3, extra=ench), item(m + 'emerald', 6, 2, 6),
        item('%s:thorn_crown' % MOD, 2), item('%s:crucifix' % MOD, 2), item(m + 'experience_bottle', 5, 3, 8)]))
    write_json(os.path.join(d, 'choir', 'bunker.json'), chest(3, 6, [
        item(m + 'bread', 10, 1, 4), item(m + 'cooked_potato', 8, 1, 3), item(m + 'apple', 6, 1, 3),
        item(m + 'torch', 8, 2, 8), item(m + 'string', 6, 1, 4), item(m + 'paper', 6, 1, 5),
        item(m + 'iron_ingot', 4, 1, 3), item(m + 'compass', 2), item(m + 'clock', 2), item(m + 'candle', 5, 1, 3),
        item(m + 'music_disc_11', 1)]))

    b = os.path.join(DATA, 'loot_tables', 'blocks')
    write_json(os.path.join(b, 'grave_soil.json'), {
        'type': 'minecraft:block',
        'pools': [
            {'rolls': 1.0, 'bonus_rolls': 0.0, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:dirt'}],
             'conditions': [{'condition': 'minecraft:survives_explosion'}]},
            {'rolls': 1.0, 'bonus_rolls': 0.0, 'entries': [
                {'type': 'minecraft:empty', 'weight': 14},
                {'type': 'minecraft:item', 'name': 'minecraft:bone', 'weight': 5},
                {'type': 'minecraft:item', 'name': 'minecraft:rotten_flesh', 'weight': 3},
                {'type': 'minecraft:item', 'name': 'minecraft:gold_nugget', 'weight': 2},
                {'type': 'minecraft:item', 'name': 'minecraft:iron_nugget', 'weight': 2}]},
        ]})
    write_json(os.path.join(b, 'wardrobe.json'), {
        'type': 'minecraft:block',
        'pools': [{'rolls': 1.0, 'bonus_rolls': 0.0,
                   'entries': [{'type': 'minecraft:item', 'name': '%s:wardrobe' % MOD}],
                   'conditions': [{'condition': 'minecraft:block_state_property', 'block': '%s:wardrobe' % MOD,
                                   'properties': {'half': 'lower'}},
                                  {'condition': 'minecraft:survives_explosion'}]}]})


def tags():
    import json
    t = os.path.join(DATA, '..', 'minecraft', 'tags', 'blocks', 'mineable')
    for tool, blocks in (('shovel', ['grave_soil']), ('axe', ['wardrobe'])):
        p = os.path.join(t, tool + '.json')
        d = json.load(open(p)) if os.path.exists(p) else {'replace': False, 'values': []}
        for blk in blocks:
            name = '%s:%s' % (MOD, blk)
            if name not in d['values']:
                d['values'].append(name)
        write_json(p, d)


# ======================================================================
#  Звуки
# ======================================================================
def sounds():
    import numpy as np
    from generate_hollow_god import write_ogg, SR
    import subprocess
    rng = np.random.default_rng(11)

    def t(sec):
        return np.arange(int(sec * SR)) / SR

    def norm(x, peak=0.9):
        return x / (np.max(np.abs(x)) + 1e-9) * peak

    def lowpass(x, alpha):
        y = np.empty_like(x)
        acc = 0.0
        for i in range(len(x)):
            acc += alpha * (x[i] - acc)
            y[i] = acc
        return y

    # Хор: многоголосое «а-а-а» с вибрато, бесшумные края для петли
    tt = t(6.0)
    chant = np.zeros_like(tt)
    for f, amp in ((174.6, 1.0), (220.0, 0.8), (261.6, 0.7), (130.8, 0.6), (349.2, 0.4)):
        vib = 1 + 0.006 * np.sin(2 * np.pi * (4.6 + rng.random()) * tt)
        phase = np.cumsum(f * vib / SR) * 2 * np.pi
        voice = sum(np.sin(k * phase) / k ** 1.3 for k in range(1, 7))
        chant += voice * amp
    env = np.minimum(1, tt / 0.8) * np.minimum(1, (6.0 - tt) / 1.2)
    breath = lowpass(rng.normal(0, 1, len(tt)), 0.08) * 0.6
    write_ogg(norm(chant * env * (0.8 + 0.2 * np.sin(2 * np.pi * tt / 3)) + breath * env, 0.7), 'choir/chant')

    # Гул бункера: вентиляция и низкий трансформатор, петля 10 с
    tt = t(10.0)
    hum = np.sin(2 * np.pi * 50 * tt) * 0.35 + np.sin(2 * np.pi * 100 * tt) * 0.15
    vent = lowpass(rng.normal(0, 1, len(tt)), 0.03) * 3
    fade = np.minimum(1, np.minimum(tt, 10 - tt) / 0.4)
    write_ogg(norm((hum + vent * 0.5) * fade, 0.45), 'choir/hum')

    # Шаг Filler: мягкий глухой стук
    tt = t(0.35)
    step = np.sin(2 * np.pi * 70 * tt) * np.exp(-tt * 22) + lowpass(rng.normal(0, 1, len(tt)), 0.2) * np.exp(-tt * 30)
    write_ogg(norm(step, 0.6), 'filler/step')

    # Filler услышал: низкий вдох-хрип
    tt = t(1.4)
    rasp = rng.normal(0, 1, len(tt))
    rasp = rasp - lowpass(rasp, 0.05)
    env = np.sin(np.pi * np.clip(tt / 1.4, 0, 1)) ** 2
    growl = np.sin(2 * np.pi * (60 + 20 * tt) * tt) * 0.5
    write_ogg(norm((rasp * 0.6 + growl) * env, 0.8), 'filler/notice')

    # Filler поймал: резкий шипящий визг
    tt = t(1.2)
    sig = np.zeros_like(tt)
    for k, det in enumerate((1.0, 1.33, 1.5, 2.1)):
        phase = np.cumsum((520 + 900 * tt) * det / SR)
        sig += ((phase % 1.0) * 2 - 1) / (k + 1)
    sig += rng.normal(0, 0.9, len(tt))
    sig = np.tanh(sig * 2.5) * np.minimum(1, tt / 0.01) * np.exp(-tt * 1.4)
    write_ogg(norm(sig, 0.95), 'filler/scream')

    src = os.path.join(HERE, 'audio', 'god_us.mp3')
    if os.path.exists(src):
        out = os.path.join(ASSETS, 'sounds', 'god_us', 'music.ogg')
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', src, '-c:a', 'libvorbis', '-q:a', '4', out],
                       check=True)


def sounds_json():
    import json
    p = os.path.join(ASSETS, 'sounds.json')
    d = json.load(open(p))

    def entry(path, sub, stream=False):
        s = {'name': '%s:%s' % (MOD, path)}
        if stream:
            s['stream'] = True
        return {'sounds': [s], 'subtitle': 'subtitles.%s.%s' % (MOD, sub)}

    d['god_us.music'] = entry('god_us/music', 'god_us.music', stream=True)
    d['choir.chant'] = entry('choir/chant', 'choir.chant')
    d['choir.hum'] = entry('choir/hum', 'choir.hum')
    d['filler.step'] = entry('filler/step', 'filler.step')
    d['filler.notice'] = entry('filler/notice', 'filler.notice')
    d['filler.scream'] = entry('filler/scream', 'filler.scream')
    write_json(p, d)


if __name__ == '__main__':
    save(grave_soil(), 'block', 'grave_soil.png')
    wardrobe_textures()
    choir_exit()
    for v in range(3):
        choir_member(v)
    filler()
    models()
    worldgen()
    loot()
    tags()
    if '--sounds' in sys.argv:
        sounds()
    sounds_json()
    print('Готово.')
