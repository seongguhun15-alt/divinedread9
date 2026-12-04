#!/usr/bin/env python3
"""
Divine Dread: вещи локаций (12 предметов) - текстуры 16x16, модели, броня, рецепты, лут Отеля.
Запуск третьим, после generate_hollow_god.py и generate_events.py. Чистый Python 3.
"""
import os
import random
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from generate_assets import Img, write_json, shade, mix, ASSETS, DATA, MOD  # noqa: E402

TEX = os.path.join(ASSETS, 'textures')
MDL = os.path.join(ASSETS, 'models')
OUT = (24, 14, 14)          # общий тёмный контур, как у старых предметов
HANDHELD = ('censor_blade', 'tuning_fork', 'grave_shovel')


def outline(im, color=OUT):
    """Тёмный контур вокруг непрозрачных пикселей (4 соседа)."""
    solid = {(x, y) for y in range(im.h) for x in range(im.w) if im.get(x, y)[3] > 0}
    for (x, y) in list(solid):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            nx, ny = x + dx, y + dy
            if 0 <= nx < im.w and 0 <= ny < im.h and (nx, ny) not in solid:
                im.set(nx, ny, color)


def diag(im, x0, y0, n, colors):
    """Диагональ снизу-слева вверх-вправо, colors - функция(k) -> цвет или None."""
    for k in range(n):
        c = colors(k)
        if c:
            im.set(x0 + k, y0 - k, c)


# ----------------------------------------------------------------------------- God Us
def censor_blade():
    im = Img()
    for k in range(10):                      # чёрное лезвие-полоса
        cx, cy = 5 + k, 10 - k
        body = (12, 12, 14) if k not in (4, 5) else (236, 236, 236)  # белая полоска «цензуры»
        im.set(cx, cy, body)
        im.set(cx + 1, cy, shade(body, 18))
        im.set(cx, cy - 1, shade(body, 10))
        if k < 9:
            im.set(cx + 1, cy - 1, (150, 18, 18))  # кровавая кромка
    im.set(15, 0, (190, 30, 30))
    for i, (x, y) in enumerate(((2, 9), (3, 10), (4, 11), (5, 12), (6, 13))):  # гарда из кости
        im.set(x, y, (226, 220, 196) if i % 2 == 0 else (200, 192, 164))
    for i, (x, y) in enumerate(((3, 12), (2, 13), (1, 14))):
        im.set(x, y, (92, 58, 34) if i % 2 == 0 else (70, 44, 26))
    im.set(0, 15, (214, 170, 52))
    outline(im)
    return im


def pyramid_shard():
    im = Img()
    rng = random.Random(5)
    for y in range(3, 14):
        half = (y - 3) * 6 // 10
        for x in range(8 - half, 8 + half + 1):
            light = 18 if x < 8 else -16
            im.set(x, y, shade((214, 186, 120), light + rng.randint(-8, 8)))
    im.set(8, 2, (240, 222, 160))
    for x, y in ((8, 7), (7, 8), (8, 8), (9, 8), (8, 9), (8, 10)):  # красный знак на грани
        im.set(x, y, (170, 22, 22))
    for x in range(3, 14):                   # отбитый край снизу
        if (x * 7) % 3 == 0:
            im.set(x, 13, (0, 0, 0, 0))
    outline(im)
    return im


def faith_compass():
    im = Img()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d < 6.6:
                im.set(x, y, (36, 30, 34) if d < 5.4 else (196, 156, 58) if (x + y) % 3 else (232, 196, 92))
    for y in range(3, 12):                   # стрелка-крест
        im.set(7, y, (210, 32, 32) if y < 8 else (180, 180, 186))
        im.set(8, y, (170, 22, 22) if y < 8 else (150, 150, 158))
    for x in range(5, 11):
        im.set(x, 6, (210, 32, 32))
    im.set(7, 7, (255, 240, 200))
    outline(im)
    return im


# ----------------------------------------------------------------------------- Бункеры
def gas_mask():
    im = Img()
    for y in range(3, 13):
        for x in range(3, 13):
            if (x - 7.5) ** 2 / 25 + (y - 7.5) ** 2 / 30 < 1.0:
                im.set(x, y, shade((70, 78, 58), (8 if x < 8 else -8) + (4 if y < 7 else -4)))
    for ex in (5, 9):                        # круглые стёкла
        for x, y in ((ex, 5), (ex + 1, 5), (ex, 6), (ex + 1, 6)):
            im.set(x, y, (150, 196, 150) if (x + y) % 2 else (110, 160, 112))
        im.set(ex - 1, 5, (40, 40, 40))
        im.set(ex + 2, 6, (40, 40, 40))
    for y in range(10, 15):                  # фильтр
        for x in range(6, 10):
            im.set(x, y, (120, 120, 124) if y % 2 else (90, 90, 96))
    im.set(7, 14, (60, 60, 64))
    im.set(8, 14, (60, 60, 64))
    for y in range(7, 10):                   # ремни
        im.set(2, y, (52, 40, 30))
        im.set(13, y, (52, 40, 30))
    outline(im)
    return im


def tuning_fork():
    im = Img()
    steel = lambda k: (206, 210, 216) if k % 2 else (170, 176, 186)
    diag(im, 1, 14, 6, steel)                # ручка
    im.set(1, 14, (90, 60, 40))
    im.set(2, 13, (90, 60, 40))
    # две ветви
    diag(im, 6, 7, 9, lambda k: (222, 226, 232) if k % 2 else (186, 192, 200))
    diag(im, 8, 11, 7, lambda k: (222, 226, 232) if k % 2 else (186, 192, 200))
    for x, y in ((6, 8), (7, 9), (7, 10)):   # перемычка
        im.set(x, y, (150, 156, 166))
    for x, y in ((15, 1), (13, 3), (15, 5)): # звон
        im.set(x, y, (196, 150, 230))
    outline(im)
    return im


def bunker_ration():
    im = Img()
    for y in range(4, 13):
        for x in range(2, 14):
            im.set(x, y, shade((96, 104, 64), -12 if y > 10 else 0))
    for x in range(2, 14):
        im.set(x, 4, (124, 132, 84))
    for y in range(6, 11):                   # бумажная этикетка
        for x in range(4, 12):
            im.set(x, y, (210, 200, 168))
    for x in (5, 6, 8, 9, 10):               # трафаретные буквы
        im.set(x, 7, (40, 36, 30))
    for x in (5, 7, 8):
        im.set(x, 9, (120, 20, 20))
    im.set(12, 3, (160, 160, 160))           # ключ-открывашка
    im.set(13, 2, (160, 160, 160))
    outline(im)
    return im


def silent_boots():
    im = Img()
    for bx in (1, 8):
        for y in range(4, 11):
            for x in range(bx + 1, bx + 5):
                im.set(x, y, shade((84, 84, 92), 10 if x == bx + 1 else 0))
        for x in range(bx + 1, bx + 7):
            im.set(x, 11, (100, 100, 108))
            im.set(x, 12, (100, 100, 108))
            im.set(x, 13, (226, 226, 220))   # мягкая войлочная подошва
        for x in range(bx + 1, bx + 5):
            im.set(x, 4, (140, 140, 150))    # отворот
    outline(im)
    return im


# ----------------------------------------------------------------------------- Отель
def hotel_key():
    im = Img()
    brass = lambda k: (206, 166, 64) if k % 2 else (170, 130, 44)
    for y in range(1, 6):                    # кольцо
        for x in range(1, 6):
            d = ((x - 3) ** 2 + (y - 3) ** 2) ** 0.5
            if 1.3 < d < 2.6:
                im.set(x, y, (222, 186, 80))
    for k in range(9):                       # стержень по диагонали
        im.set(5 + k, 5 + k, brass(k))
    for x, y in ((11, 13), (12, 14), (13, 11), (14, 12)):  # бородка
        im.set(x, y, (170, 130, 44))
    for x, y in ((7, 1), (8, 1), (7, 2), (8, 2), (9, 2), (8, 3), (9, 3), (10, 3), (9, 4)):  # бирка
        im.set(x, y, (150, 20, 24) if (x + y) % 3 else (190, 40, 40))
    im.set(6, 2, (70, 50, 30))
    outline(im)
    return im


def barista_coffee():
    im = Img()
    for y in range(6, 13):                   # чашка
        for x in range(3, 11):
            im.set(x, y, (232, 228, 220) if x < 9 else (200, 196, 190))
    for x in range(4, 10):
        im.set(x, 6, (64, 36, 20))           # кофе
    im.set(5, 6, (96, 56, 30))
    for y in (8, 9, 10):                     # ручка
        im.set(11, y, (220, 216, 210))
    im.set(12, 9, (220, 216, 210))
    for x in range(1, 14):                   # блюдце
        im.set(x, 13, (210, 206, 198))
    im.set(4, 10, (150, 20, 20))             # пятно
    im.set(4, 11, (120, 14, 14))
    im.set(5, 3, (180, 180, 180))            # пар
    im.set(6, 2, (180, 180, 180))
    im.set(8, 4, (160, 160, 160))
    im.set(7, 3, (160, 160, 160))
    outline(im)
    return im


# ----------------------------------------------------------------------------- Кладбища
def grave_shovel():
    im = Img()
    diag(im, 1, 14, 9, lambda k: (226, 218, 192) if k % 3 else (196, 186, 156))  # костяной черенок
    for x, y in ((9, 6), (10, 5), (11, 4), (12, 3), (10, 7), (11, 6), (12, 5), (13, 4),
                 (11, 8), (12, 7), (13, 6), (14, 5), (12, 2), (13, 3), (14, 4)):
        im.set(x, y, (120, 104, 96) if (x * y) % 4 else (140, 70, 36))  # ржавое железо
    im.set(14, 3, (150, 140, 132))
    outline(im)
    return im


def holy_water():
    im = Img()
    for y in range(6, 14):                   # колба
        for x in range(4, 12):
            if (x - 7.5) ** 2 + (y - 9.5) ** 2 < 15:
                im.set(x, y, (150, 200, 246) if y > 8 else (210, 230, 250))
    for y in range(3, 6):                    # горлышко
        im.set(7, y, (220, 236, 250))
        im.set(8, y, (190, 214, 240))
    im.set(7, 2, (120, 84, 50))
    im.set(8, 2, (120, 84, 50))
    for y in range(8, 13):                   # крест на колбе
        im.set(8, y, (240, 214, 120))
    for x in range(6, 11):
        im.set(x, 9, (240, 214, 120))
    im.set(5, 11, (255, 255, 255))
    outline(im)
    return im


def angels_tear():
    im = Img()
    for y in range(2, 14):
        w = 0 if y < 4 else min(4, (y - 2) // 2) if y < 11 else 4 - (y - 10)
        for x in range(8 - w, 8 + w + 1):
            d = abs(x - 8) + abs(y - 9)
            im.set(x, y, (120, 180, 230) if d < 2 else (200, 204, 208) if d < 4 else (160, 164, 170))
    im.set(8, 2, (200, 204, 208))
    im.set(8, 3, (200, 204, 208))
    im.set(6, 8, (255, 255, 255))
    outline(im)
    return im


ITEMS = {
    'censor_blade': censor_blade, 'pyramid_shard': pyramid_shard, 'faith_compass': faith_compass,
    'gas_mask': gas_mask, 'tuning_fork': tuning_fork, 'bunker_ration': bunker_ration,
    'silent_boots': silent_boots, 'hotel_key': hotel_key, 'barista_coffee': barista_coffee,
    'grave_shovel': grave_shovel, 'holy_water': holy_water, 'angels_tear': angels_tear,
}


def armor():
    # Противогаз: лицевая сторона головы (8..15, 8..15) и бока
    im = Img(64, 32)
    for y in range(8, 16):
        for x in range(8, 16):
            if y >= 11:
                im.set(x, y, shade((70, 78, 58), (x + y) % 3 * 4))
    for x, y in ((9, 11), (10, 11), (13, 11), (14, 11)):
        im.set(x, y, (150, 196, 150))
    for x in range(11, 13):
        for y in range(13, 16):
            im.set(x, y, (110, 110, 116))
    for x in list(range(0, 8)) + list(range(16, 24)):  # ремни по бокам
        im.set(x, 12, (52, 40, 30))
    for x in range(24, 32):
        im.set(x, 12, (52, 40, 30))
    im.save(os.path.join(TEX, 'models', 'armor', 'gas_mask_layer_1.png'))

    # Сапоги: нижние 4 ряда ноги (v 28..31) по всей развёртке и подошва
    im = Img(64, 32)
    for y in range(26, 32):
        for x in range(0, 16):
            im.set(x, y, (226, 226, 220) if y == 31 else shade((84, 84, 92), (x % 4 == 0) * 10))
    for x in range(8, 12):
        for y in range(16, 20):
            im.set(x, y, (226, 226, 220))
    im.save(os.path.join(TEX, 'models', 'armor', 'silent_boots_layer_1.png'))


def models():
    for name in ITEMS:
        parent = 'minecraft:item/handheld' if name in HANDHELD else 'minecraft:item/generated'
        write_json(os.path.join(MDL, 'item', name + '.json'),
                   {'parent': parent, 'textures': {'layer0': '%s:item/%s' % (MOD, name)}})


def recipes():
    d = os.path.join(DATA, 'recipes')
    m = 'minecraft:'

    def shaped(name, pattern, keys, count=1):
        write_json(os.path.join(d, name + '.json'), {
            'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern,
            'key': {k: {'item': v} for k, v in keys.items()},
            'result': {'item': '%s:%s' % (MOD, name), 'count': count}})

    def shapeless(name, items, count=1):
        write_json(os.path.join(d, name + '.json'), {
            'type': 'minecraft:crafting_shapeless', 'category': 'misc',
            'ingredients': [{'item': i} for i in items],
            'result': {'item': '%s:%s' % (MOD, name), 'count': count}})

    shaped('censor_blade', ['G', 'P', 'S'], {'G': MOD + ':glyph_stone', 'P': MOD + ':pyramid_shard', 'S': m + 'stick'})
    shaped('faith_compass', [' P ', 'PCP', ' P '], {'P': MOD + ':pyramid_shard', 'C': m + 'compass'})
    shaped('gas_mask', ['LIL', 'GCG', ' I '], {'L': m + 'leather', 'I': m + 'iron_ingot', 'G': m + 'glass_pane',
                                                'C': m + 'charcoal'})
    shaped('silent_boots', ['L L', 'W W'], {'L': m + 'leather', 'W': m + 'white_wool'})
    shaped('tuning_fork', ['C C', 'CAC', ' C '], {'C': m + 'copper_ingot', 'A': m + 'amethyst_shard'})
    shapeless('bunker_ration', [m + 'bread', m + 'baked_potato', m + 'dried_kelp', m + 'paper'], 2)
    shapeless('hotel_key', [m + 'gold_ingot', MOD + ':service_bell'])
    shapeless('barista_coffee', [m + 'cocoa_beans', m + 'cocoa_beans', m + 'sugar', m + 'milk_bucket'], 3)
    shaped('grave_shovel', ['I', 'B', 'B'], {'I': m + 'iron_ingot', 'B': m + 'bone'})
    shapeless('holy_water', [m + 'glass_bottle', MOD + ':relic_candle', m + 'gold_nugget'])


def loot():
    def item(name, weight, lo=1, hi=1):
        e = {'type': 'minecraft:item', 'name': name, 'weight': weight}
        if hi > 1:
            e['functions'] = [{'function': 'minecraft:set_count',
                               'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}}]
        return e

    m = 'minecraft:'
    write_json(os.path.join(DATA, 'loot_tables', 'chests', 'hotel', 'room.json'), {
        'type': 'minecraft:chest', 'pools': [{'rolls': {'type': 'minecraft:uniform', 'min': 1, 'max': 3}, 'entries': [
            item('%s:barista_coffee' % MOD, 10, 1, 2), item('%s:hotel_key' % MOD, 3), item(m + 'paper', 8, 1, 3),
            item(m + 'candle', 6), item(m + 'string', 5, 1, 3), item(m + 'gold_nugget', 6, 2, 6),
            item(m + 'cookie', 6, 1, 4), item(m + 'clock', 1), item(m + 'book', 4),
            item('%s:holy_water' % MOD, 1)]}]})


if __name__ == '__main__':
    for name, fn in ITEMS.items():
        fn().save(os.path.join(TEX, 'item', name + '.png'))
    armor()
    models()
    recipes()
    loot()
    print('Готово: %d предметов.' % len(ITEMS))
