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
    """Ряса до земли, белый стихарь с красной столой, капюшон, белый квадрат на лице. 128x64."""
    rng = random.Random(60 + variant)
    cassock = [(22, 20, 24), (70, 14, 18), (40, 40, 46)][variant]
    surplice = (226, 222, 210)
    stole = [(150, 20, 24), (210, 170, 70), (120, 20, 30)][variant]
    im = Img(128, 64)

    def head(face, x, y, w, h):
        return shade((150, 128, 114), rng.randint(-6, 6))

    def hood(face, x, y, w, h):
        return shade(mix(cassock, (0, 0, 0), 0.2), rng.randint(-5, 5))

    def censor(face, x, y, w, h):
        c = 240 + rng.randint(-5, 4)
        return (c, c, c - 3)

    def torso(face, x, y, w, h):
        c = shade(surplice, rng.randint(-6, 4))
        if face in ('north', 'south') and x in (2, w - 3):
            c = shade(stole, rng.randint(-8, 6))  # стола
        if y % 3 == 0:
            c = shade(c, -10)  # складки
        return c

    def skirt(face, x, y, w, h):
        c = shade(cassock, rng.randint(-5, 5))
        if x % 3 == 0:
            c = shade(c, -8)  # складки рясы
        if y >= h - 1:
            c = shade(c, -12)
        return c

    def sleeve(face, x, y, w, h):
        return shade(surplice, rng.randint(-6, 4)) if y < h - 2 else shade(cassock, rng.randint(-5, 5))

    def hand(face, x, y, w, h):
        return shade((176, 150, 132), rng.randint(-6, 6))

    fill_box(im, 0, 0, 8, 8, 8, head)
    fill_box(im, 32, 0, 9, 10, 9, hood)
    fill_box(im, 68, 0, 9, 9, 1, censor)
    fill_box(im, 0, 20, 8, 12, 4, torso)
    fill_box(im, 24, 20, 10, 14, 6, skirt)
    fill_box(im, 56, 20, 3, 11, 3, sleeve)
    fill_box(im, 68, 20, 3, 11, 3, sleeve)
    fill_box(im, 80, 20, 2, 2, 2, hand)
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
        'piglin_safe': False, 'bed_works': True, 'respawn_anchor_works': False, 'has_raids': False,
        'logical_height': 128, 'min_y': 0, 'height': 128,
        'infiniburn': '#minecraft:infiniburn_overworld', 'effects': 'minecraft:the_nether',
    })
    write_json(os.path.join(DATA, 'dimension', 'choir.json'), {
        'type': '%s:choir' % MOD,
        'generator': {'type': 'minecraft:flat', 'settings': {
            'biome': '%s:choir' % MOD, 'lakes': False, 'features': False,
            'layers': [{'block': 'minecraft:bedrock', 'height': 100}]}},
    })
    write_json(os.path.join(DATA, 'worldgen', 'biome', 'choir.json'), {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        # тишина: ни гула, ни пещерных звуков
        'effects': {'sky_color': 0, 'fog_color': 0x0A0A0C, 'water_color': 0x3F76E4, 'water_fog_color': 0x050533},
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
        item('%s:relic_candle' % MOD, 2), item('%s:holy_water' % MOD, 3)]))
    write_json(os.path.join(d, 'graves', 'large.json'), chest(3, 6, [
        item(m + 'bone', 10, 2, 5), item(m + 'gold_ingot', 6, 1, 3), item(m + 'iron_ingot', 6, 1, 3),
        item(m + 'emerald', 4, 1, 2), item(m + 'iron_sword', 3, extra=worn), item(m + 'golden_apple', 2),
        item(m + 'book', 3, extra=ench), item('%s:relic_candle' % MOD, 4, 1, 2), item(m + 'skeleton_skull', 1),
        item('%s:holy_water' % MOD, 4, 1, 2), item('%s:grave_shovel' % MOD, 2, extra=worn)]))
    write_json(os.path.join(d, 'graves', 'giant.json'), chest(4, 7, [
        item(m + 'bone', 8, 2, 6), item(m + 'gold_ingot', 8, 2, 5), item(m + 'diamond', 3, 1, 2),
        item(m + 'emerald', 6, 1, 4), item(m + 'golden_apple', 3), item(m + 'iron_chestplate', 2, extra=worn),
        item(m + 'book', 4, extra=ench), item('%s:sacred_book' % MOD, 2), item('%s:relic_candle' % MOD, 4, 1, 3),
        item('%s:angels_tear' % MOD, 2), item('%s:grave_shovel' % MOD, 2), item('%s:holy_water' % MOD, 4, 1, 3)]))
    write_json(os.path.join(d, 'graves', 'crypt.json'), chest(5, 8, [
        item(m + 'gold_block', 3), item(m + 'diamond', 6, 1, 3), item(m + 'enchanted_golden_apple', 1),
        item(m + 'totem_of_undying', 1), item(m + 'golden_sword', 3, extra=ench), item(m + 'emerald', 6, 2, 6),
        item('%s:thorn_crown' % MOD, 2), item('%s:crucifix' % MOD, 2), item(m + 'experience_bottle', 5, 3, 8),
        item('%s:angels_tear' % MOD, 4, 1, 2), item('%s:holy_water' % MOD, 4, 2, 4)]))
    write_json(os.path.join(d, 'choir', 'bunker.json'), chest(3, 6, [
        item(m + 'bread', 10, 1, 4), item(m + 'baked_potato', 8, 1, 3), item(m + 'apple', 6, 1, 3),
        item(m + 'torch', 8, 2, 8), item(m + 'string', 6, 1, 4), item(m + 'paper', 6, 1, 5),
        item(m + 'iron_ingot', 4, 1, 3), item(m + 'compass', 2), item(m + 'clock', 2), item(m + 'candle', 5, 1, 3),
        item(m + 'music_disc_11', 1), item('%s:bunker_ration' % MOD, 12, 1, 3), item('%s:tuning_fork' % MOD, 3),
        item('%s:gas_mask' % MOD, 2), item('%s:silent_boots' % MOD, 2)]))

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


# ======================================================================
#  Новые существа и Forever Hotel
# ======================================================================
def creatures():
    rng = random.Random(90)

    # Ангел: светлый камень, мох, трещины, тёмные глазницы
    im = Img(128, 64)

    def stone(face, x, y, w, h):
        c = shade((150, 150, 146), rng.randint(-14, 10))
        if rng.random() < 0.06:
            c = shade((86, 112, 62), rng.randint(-10, 10))  # мох
        if rng.random() < 0.04:
            c = (96, 96, 94)  # трещина
        return c

    def angel_head(face, x, y, w, h):
        c = stone(face, x, y, w, h)
        if face == 'north' and y in (3, 4) and x in (1, 2, 5, 6):
            c = (40, 40, 42)
        if face == 'north' and y == 6 and 2 <= x <= 5:
            c = (60, 58, 58)
        return c

    def wing(face, x, y, w, h):
        c = stone(face, x, y, w, h)
        if face in ('east', 'west') and (x + y) % 4 == 0:
            c = shade(c, -18)  # перья
        return c

    fill_box(im, 0, 0, 8, 8, 8, angel_head)
    fill_box(im, 0, 16, 8, 12, 5, stone)
    fill_box(im, 26, 16, 10, 12, 7, stone)
    fill_box(im, 60, 16, 3, 13, 3, stone)
    fill_box(im, 72, 0, 1, 18, 12, wing)
    save(im, 'entity', 'angel.png')

    # Ползун: бледная кожа, рёбра, чёрные глаза
    im = Img(64, 64)

    def pale(face, x, y, w, h):
        c = shade((196, 186, 176), rng.randint(-10, 8))
        if face == 'up' and x % 3 == 0:
            c = shade(c, -26)  # позвонки и рёбра
        return c

    def crawler_head(face, x, y, w, h):
        c = pale(face, x, y, w, h)
        if face == 'north':
            if y == 2 and x in (1, 4):
                c = (6, 4, 6)
            if y >= 4 and 1 <= x <= 4:
                c = (30, 8, 10)  # рот
        return c

    fill_box(im, 0, 0, 6, 4, 14, pale)
    fill_box(im, 40, 0, 6, 6, 6, crawler_head)
    fill_box(im, 0, 20, 2, 13, 2, pale)
    fill_box(im, 8, 20, 2, 12, 2, pale)
    save(im, 'entity', 'crawler.png')

    # Наблюдатель: серо-белый, лицо гладкое, руки темнее к кистям
    im = Img(64, 64)

    def grey(face, x, y, w, h):
        return shade((206, 204, 200), rng.randint(-8, 6))

    def watcher_arm(face, x, y, w, h):
        return shade(mix((206, 204, 200), (40, 36, 36), y / max(1, h - 1)), rng.randint(-6, 6))

    fill_box(im, 0, 0, 3, 24, 3, grey)
    fill_box(im, 12, 0, 6, 18, 3, grey)
    fill_box(im, 30, 0, 2, 8, 2, grey)
    fill_box(im, 38, 0, 5, 7, 5, grey)
    fill_box(im, 30, 12, 2, 28, 2, watcher_arm)
    save(im, 'entity', 'watcher.png')

    # Бариста: черты Стива (кожа, каштановые волосы, бирюзовая рубашка, синие штаны) + фартук
    im = Img(64, 64)
    skin = (184, 136, 108)

    def b_head(face, x, y, w, h):
        if face == 'up' or y < 2 or (face in ('east', 'west', 'south') and y < 4):
            return shade((66, 44, 26), rng.randint(-6, 6))
        if face == 'north':
            if y == 4 and x in (1, 2, 5, 6):
                return (10, 6, 8) if x in (2, 5) else (230, 230, 230)
            if y == 6 and 2 <= x <= 5:
                return (90, 40, 40)
        return shade(skin, rng.randint(-6, 6))

    def b_body(face, x, y, w, h):
        c = shade((40, 168, 168), rng.randint(-8, 6))  # бирюзовая рубашка
        if face == 'north' and 1 <= x <= w - 2 and y >= 3:
            c = shade((92, 58, 36), rng.randint(-6, 6))  # фартук
        if face == 'north' and y == 2 and 2 <= x <= 5:
            c = (60, 40, 26)  # завязки
        if y in (h - 3,) and face == 'north':
            c = shade((70, 40, 30), rng.randint(-6, 6))  # пятна кофе
        return c

    def b_arm(face, x, y, w, h):
        return shade((40, 168, 168), rng.randint(-8, 6)) if y < 4 else shade(skin, rng.randint(-6, 6))

    def b_forearm(face, x, y, w, h):
        return shade(skin, rng.randint(-6, 6))

    def b_leg(face, x, y, w, h):
        return shade((54, 66, 160), rng.randint(-8, 6))

    def b_shin(face, x, y, w, h):
        return shade((54, 66, 160), rng.randint(-8, 6)) if y < h - 2 else shade((60, 60, 60), rng.randint(-5, 5))

    fill_box(im, 0, 0, 8, 8, 8, b_head)
    fill_box(im, 32, 0, 2, 4, 2, b_forearm)
    fill_box(im, 16, 16, 8, 16, 4, b_body)
    fill_box(im, 40, 16, 4, 9, 4, b_arm)
    fill_box(im, 48, 0, 4, 9, 4, b_arm)
    fill_box(im, 40, 29, 4, 9, 4, b_forearm)
    fill_box(im, 40, 42, 4, 9, 4, b_forearm)
    fill_box(im, 0, 36, 4, 9, 4, b_leg)
    fill_box(im, 16, 36, 4, 9, 4, b_leg)
    fill_box(im, 0, 49, 4, 9, 4, b_shin)
    fill_box(im, 16, 49, 4, 9, 4, b_shin)

    def b_bell(face, x, y, w, h):  # звонок ресепшена в руке
        return shade((212, 176, 72), rng.randint(-10, 10)) if face != 'down' else (60, 50, 30)

    fill_box(im, 32, 6, 3, 2, 3, b_bell)
    fill_box(im, 44, 6, 1, 1, 1, lambda *a: (240, 220, 150))
    save(im, 'entity', 'barista.png')


def hotel_assets():
    rng = random.Random(95)
    # Обои: бордовые полосы с золотым узором
    wall = Img()
    for y in range(16):
        for x in range(16):
            c = (104, 22, 30) if (x // 4) % 2 == 0 else (88, 16, 24)
            if (x % 4 == 2) and (y % 4 == 0):
                c = (184, 146, 70)
            wall.set(x, y, shade(c, rng.randint(-5, 5)))
    for x in range(16):
        wall.set(x, 15, (54, 30, 20))  # плинтус
    save(wall, 'block', 'hotel_wallpaper.png')
    torn = Img()
    for y in range(16):
        for x in range(16):
            torn.set(x, y, wall.get(x, y)[:3])
    for _ in range(26):
        x, y = rng.randrange(16), rng.randrange(13)
        torn.set(x, y, shade((150, 140, 120), rng.randint(-10, 10)))  # штукатурка
    for _ in range(4):
        x = rng.randrange(16)
        for y in range(rng.randrange(6), 15):
            torn.set(x, y, (70, 40, 26))  # подтёки
    save(torn, 'block', 'hotel_wallpaper_torn.png')
    # Ковёр: шестиугольный узор, как в старых отелях
    carpet = Img()
    pattern = ["..##..##", ".#oo#.#o", "#oooo#oo", "#o##o#o#", ".#oo#.#o", "..##..##", "#.....#.", "o#...#oo"]
    for y in range(16):
        for x in range(16):
            ch = pattern[y % 8][x % 8]
            c = {'#': (196, 96, 30), 'o': (120, 30, 24), '.': (70, 22, 18)}[ch]
            carpet.set(x, y, shade(c, rng.randint(-6, 6)))
    save(carpet, 'block', 'hotel_carpet.png')

    # Звоночек, пьедестал, дверь
    bell = Img()
    bell.noise((184, 150, 60), 14, rng)
    save(bell, 'block', 'service_bell.png')
    ped = Img()
    ped.noise((32, 30, 34), 6, rng)
    for x in range(16):
        ped.set(x, 0, (150, 120, 50))
        ped.set(x, 15, (150, 120, 50))
    save(ped, 'block', 'bell_pedestal.png')
    door = Img()
    for y in range(16):
        for x in range(16):
            c = (58, 36, 22) if x not in (0, 15) else (36, 22, 14)
            if y in (3, 12) and 2 <= x <= 13:
                c = (40, 26, 16)
            door.set(x, y, shade(c, rng.randint(-5, 5)))
    door.set(12, 8, (196, 160, 70))
    save(door, 'block', 'hotel_exit_closed.png')
    light = Img(16, 64)
    for f in range(4):
        for y in range(16):
            for x in range(16):
                wv = math.sin(x * 0.7 + f * 1.4 + y * 0.25)
                light.set(x, f * 16 + y, (255, 230 + int(20 * wv), 180, max(60, min(235, 170 + int(60 * wv)))))
    save(light, 'block', 'hotel_exit_open.png')
    with open(os.path.join(TEX, 'block', 'hotel_exit_open.png.mcmeta'), 'w') as f:
        f.write('{"animation": {"frametime": 4, "interpolate": true}}\n')

    def cube(name, tex):
        write_json(os.path.join(MDL, 'block', name + '.json'),
                   {'parent': 'minecraft:block/cube_all', 'textures': {'all': '%s:block/%s' % (MOD, tex)}})

    for n in ('hotel_wallpaper', 'hotel_wallpaper_torn', 'hotel_carpet'):
        cube(n, n)
        write_json(os.path.join(BS, n + '.json'), {'variants': {'': {'model': '%s:block/%s' % (MOD, n)}}})
        write_json(os.path.join(MDL, 'item', n + '.json'), {'parent': '%s:block/%s' % (MOD, n)})

    t = '%s:block/service_bell' % MOD
    write_json(os.path.join(MDL, 'block', 'service_bell.json'), {
        'parent': 'minecraft:block/block', 'textures': {'b': t, 'particle': t},
        'elements': [
            {'from': [4, 0, 4], 'to': [12, 1, 12], 'faces': {d: {'texture': '#b'} for d in
                                                              ('north', 'south', 'east', 'west', 'up', 'down')}},
            {'from': [5, 1, 5], 'to': [11, 4, 11], 'faces': {d: {'texture': '#b'} for d in
                                                              ('north', 'south', 'east', 'west', 'up')}},
            {'from': [7.5, 4, 7.5], 'to': [8.5, 5, 8.5], 'faces': {d: {'texture': '#b'} for d in
                                                                    ('north', 'south', 'east', 'west', 'up')}}]})
    write_json(os.path.join(BS, 'service_bell.json'), {'variants': {'': {'model': '%s:block/service_bell' % MOD}}})
    write_json(os.path.join(MDL, 'item', 'service_bell.json'), {'parent': '%s:block/service_bell' % MOD})

    p = '%s:block/bell_pedestal' % MOD

    def ped_model(with_bell):
        els = [
            {'from': [3, 0, 3], 'to': [13, 2, 13], 'faces': {d: {'texture': '#p'} for d in
                                                              ('north', 'south', 'east', 'west', 'up', 'down')}},
            {'from': [5, 2, 5], 'to': [11, 12, 11], 'faces': {d: {'texture': '#p'} for d in
                                                               ('north', 'south', 'east', 'west')}},
            {'from': [3, 12, 3], 'to': [13, 14, 13], 'faces': {d: {'texture': '#p'} for d in
                                                                ('north', 'south', 'east', 'west', 'up', 'down')}}]
        if with_bell:
            els.append({'from': [5, 14, 5], 'to': [11, 17, 11], 'faces': {d: {'texture': '#b'} for d in
                                                                          ('north', 'south', 'east', 'west', 'up')}})
        return {'parent': 'minecraft:block/block', 'textures': {'p': p, 'b': t, 'particle': p}, 'elements': els}

    write_json(os.path.join(MDL, 'block', 'bell_pedestal.json'), ped_model(False))
    write_json(os.path.join(MDL, 'block', 'bell_pedestal_rung.json'), ped_model(True))
    write_json(os.path.join(BS, 'bell_pedestal.json'), {'variants': {
        'rung=false': {'model': '%s:block/bell_pedestal' % MOD},
        'rung=true': {'model': '%s:block/bell_pedestal_rung' % MOD}}})
    write_json(os.path.join(MDL, 'item', 'bell_pedestal.json'), {'parent': '%s:block/bell_pedestal' % MOD})

    cube('hotel_exit_closed', 'hotel_exit_closed')
    write_json(os.path.join(MDL, 'block', 'hotel_exit_open.json'), {
        'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent',
        'textures': {'all': '%s:block/hotel_exit_open' % MOD}})
    write_json(os.path.join(BS, 'hotel_exit.json'), {'variants': {
        'open=false': {'model': '%s:block/hotel_exit_closed' % MOD},
        'open=true': {'model': '%s:block/hotel_exit_open' % MOD}}})
    write_json(os.path.join(MDL, 'item', 'hotel_exit.json'), {'parent': '%s:block/hotel_exit_closed' % MOD})

    for n in ('service_bell', 'hotel_wallpaper', 'hotel_wallpaper_torn', 'hotel_carpet'):
        write_json(os.path.join(DATA, 'loot_tables', 'blocks', n + '.json'), {
            'type': 'minecraft:block', 'pools': [{'rolls': 1.0, 'bonus_rolls': 0.0,
                                                   'entries': [{'type': 'minecraft:item', 'name': '%s:%s' % (MOD, n)}],
                                                   'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

    # Измерение Forever Hotel: кругом бедрок, тишина, ночь
    write_json(os.path.join(DATA, 'dimension_type', 'forever_hotel.json'), {
        'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0,
        'has_skylight': False, 'has_ceiling': True, 'ambient_light': 0.0, 'fixed_time': 18000,
        'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0,
        'piglin_safe': False, 'bed_works': True, 'respawn_anchor_works': False, 'has_raids': False,
        'logical_height': 128, 'min_y': 0, 'height': 128,
        'infiniburn': '#minecraft:infiniburn_overworld', 'effects': 'minecraft:the_nether'})
    write_json(os.path.join(DATA, 'dimension', 'forever_hotel.json'), {
        'type': '%s:forever_hotel' % MOD,
        'generator': {'type': 'minecraft:flat', 'settings': {
            'biome': '%s:forever_hotel' % MOD, 'lakes': False, 'features': False,
            'layers': [{'block': 'minecraft:bedrock', 'height': 100}]}}})
    write_json(os.path.join(DATA, 'worldgen', 'biome', 'forever_hotel.json'), {
        'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
        'effects': {'sky_color': 0, 'fog_color': 0x140A08, 'water_color': 0x3F76E4, 'water_fog_color': 0x050533},
        'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

    # Естественное появление: Ангел и Ползун редко, в темноте
    for name, weight in (('angel', 2), ('crawler', 4)):
        write_json(os.path.join(DATA, 'forge', 'biome_modifier', name + '_spawn.json'), {
            'type': 'forge:add_spawns',
            'biomes': '#%s:has_abandoned_chapel' % MOD,
            'spawners': {'type': '%s:%s' % (MOD, name), 'weight': weight, 'minCount': 1, 'maxCount': 1}})


if __name__ == '__main__' and '--creatures' in sys.argv or __name__ == '__main__':
    creatures()
    hotel_assets()
