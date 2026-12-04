#!/usr/bin/env python3
"""
Пустой Бог: «билдерская» поблочная форма.

Генерирует:
  * src/main/java/com/divinedread/client/render/HollowGodShape.java - кубы каждой части модели;
  * textures/entity/hollow_god*.png - атлас материалов (каждая единица модели = мини-блок 4x4 px);
  * (по желанию) превью спереди и сбоку: python3 tools/hollow_god_shape.py --preview out.png

Форма нарочно неряшливая: неровные слои, выпирающие блоки, комья мха, лозы, ассиметрия.
Случайность с фиксированным зерном, поэтому результат всегда одинаковый.
"""
import math
import os
import random
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from generate_assets import Img, shade, ASSETS  # noqa: E402

JAVA_OUT = os.path.normpath(os.path.join(HERE, '..', 'src', 'main', 'java', 'com', 'divinedread', 'client',
                                         'render', 'HollowGodShape.java'))
TEX = os.path.join(ASSETS, 'textures', 'entity')
PX = 4  # пикселей на единицу модели

# ---------------------------------------------------------------- атлас материалов (единицы модели)
REGIONS = {  # материал: (u, v, ширина, высота)
    'stoneA': (0, 0, 64, 32), 'stoneB': (64, 0, 64, 32), 'moss': (128, 0, 64, 32), 'blood': (192, 0, 64, 32),
    'mud': (0, 32, 64, 32), 'black': (64, 32, 64, 32), 'iron': (128, 32, 64, 32),
    'stoneC': (0, 64, 64, 32), 'stoneD': (64, 64, 64, 32), 'claw': (128, 64, 64, 32),
    'mossd': (64, 96, 64, 32), 'wart': (128, 96, 64, 32), 'bark': (192, 96, 64, 32),
}
EXACT = {  # детали с точной развёрткой
    'head': (192, 32), 'jaw': (192, 64), 'tether': (244, 64), 'backchain': (248, 64), 'wristchain': (252, 64),
    'censor': (0, 96),
}
STONES = ['stoneA', 'stoneA', 'stoneB', 'stoneC', 'stoneD']


class Part:
    def __init__(self, name, seed):
        self.name = name
        self.rng = random.Random(seed)
        self.boxes = []  # (x, y, z, w, h, d, u, v)

    def add(self, x, y, z, w, h, d, mat):
        r = self.rng
        if mat == 'stone':
            mat = r.choice(STONES)
        if mat in EXACT:
            u, v = EXACT[mat]
        else:
            ru, rv, rw, rh = REGIONS[mat]
            fw = math.ceil(2 * (w + d))
            fh = math.ceil(d + h)
            assert fw <= rw and fh <= rh, (self.name, mat, w, h, d)
            u = ru + r.randint(0, rw - fw)
            v = rv + r.randint(0, rh - fh)
        self.boxes.append((x, y, z, w, h, d, u, v))

    def mat(self, weights):
        r = self.rng.random() * sum(weights.values())
        for k, w in weights.items():
            r -= w
            if r <= 0:
                return k
        return next(iter(weights))

    def jit(self, choices=(-1, 0, 0, 0, 1)):
        return self.rng.choice(choices)

    def stack(self, y_from, y_to, w_from, w_to, d_from, d_to, mats, steps=(2, 2, 3), cx=0.0, cz=0.0,
              lean_z=0.0, wobble=0.5):
        """Неровная колонна слоями от y_from до y_to (y вниз); ширина и глубина плавно меняются."""
        y = y_from
        total = abs(y_to - y_from)
        sign = 1 if y_to > y_from else -1
        while (y < y_to) if sign > 0 else (y > y_to):
            h = min(self.rng.choice(steps), abs(y_to - y))
            t = abs(y - y_from) / max(1, total)
            w = max(1, round(w_from + (w_to - w_from) * t) + self.jit())
            d = max(1, round(d_from + (d_to - d_from) * t) + self.jit())
            ox = cx + self.rng.choice((-wobble, 0, 0, wobble))
            oz = cz + lean_z * t + self.rng.choice((-wobble, 0, 0, wobble))
            top = y if sign > 0 else y - h
            self.add(ox - w / 2, top, oz - d / 2, w, h, d, self.mat(mats))
            y += h * sign

    def bumps(self, n, y_min, y_max, half_w, half_d, mats, size=(1, 3), cx=0.0, cz=0.0, sides='xz'):
        """Выпирающие блоки на поверхности колонны."""
        for _ in range(n):
            s1 = self.rng.randint(*size)
            s2 = self.rng.randint(*size)
            s3 = self.rng.randint(1, 2)
            y = self.rng.uniform(y_min, y_max - s2)
            side = self.rng.choice([c for c in ('+x', '-x', '+z', '-z') if c[1] in sides])
            if side[1] == 'x':
                x = cx + (half_w - 0.5 if side[0] == '+' else -half_w - s3 + 0.5)
                z = cz + self.rng.uniform(-half_d, half_d - s1)
                self.add(round(x * 2) / 2, round(y), round(z * 2) / 2, s3, s2, s1, self.mat(mats))
            else:
                z = cz + (half_d - 0.5 if side[0] == '+' else -half_d - s3 + 0.5)
                x = cx + self.rng.uniform(-half_w, half_w - s1)
                self.add(round(x * 2) / 2, round(y), round(z * 2) / 2, s1, s2, s3, self.mat(mats))


ROCK = {'stone': 10, 'black': 2, 'mud': 1}
ROCK_BLOODY = {'stone': 8, 'blood': 2, 'wart': 1, 'black': 1}
MOSSY = {'moss': 5, 'mossd': 4, 'stone': 2}


def leg(prefix, seed, mirror):
    thigh = Part(prefix + '_thigh', seed)
    thigh.stack(0, 25, 5.5, 4.5, 5, 4.5, ROCK, wobble=0.5)
    thigh.bumps(6, 2, 20, 2.6, 2.4, ROCK_BLOODY)
    thigh.add(-3, 20, -3.5, 6, 5, 6, 'stone')             # колено
    thigh.add(-2 + mirror, 19, -4.5, 3, 3, 2, 'stone')    # чашечка выпирает
    shin = Part(prefix + '_shin', seed + 1)
    shin.stack(1, 21, 4.5, 3.5, 4.5, 3.5, ROCK, cz=-0.3, wobble=0.5)
    shin.bumps(4, 3, 18, 2.2, 2.2, ROCK)
    shin.add(-3, 20, -4.5, 6, 3, 7, 'black')               # стопа
    shin.add(-2.5, 22, -5.5, 5, 2, 2, 'mud')               # пальцы
    shin.add(-1.5 + mirror * 1.5, 23, -6.5, 2, 1, 2, 'mud')
    return thigh, shin


def torso():
    p = Part('torso', 101)
    p.stack(0, -9, 10, 11, 6, 7, ROCK, wobble=0.5)                       # талия
    p.stack(-9, -25, 13, 19, 8, 9, ROCK, cz=0.3, wobble=0.5)             # грудь
    p.bumps(10, -24, -10, 9, 4.5, ROCK_BLOODY, size=(1, 3))
    for _ in range(6):  # кровавые пятна на груди, вразброс
        p.add(round(p.rng.uniform(-8, 6)), round(p.rng.uniform(-24, -11)), -5.0, p.rng.randint(1, 3),
              p.rng.randint(1, 3), 1, p.mat({'blood': 3, 'wart': 2}))
    # плечи: левое выше, края рваные
    p.add(0, -31, -5.5, 13, 6, 11, 'stone')
    p.add(-13, -30, -5, 13, 5, 10, 'stone')
    p.add(11, -29, -4.5, 3, 3, 8, 'stone')
    p.add(-14, -28, -4, 3, 3, 7, 'stone')
    for _ in range(14):  # комья мха и листвы на плечах
        w, h, d = p.rng.randint(1, 3), p.rng.randint(1, 3), p.rng.randint(1, 3)
        x = p.rng.uniform(-14, 13 - w)
        top = -31 if x > 0 else -30
        p.add(round(x), top - h + 1, round(p.rng.uniform(-5.5, 5.5 - d)), w, h, d, p.mat(MOSSY))
    for _ in range(9):  # лозы с краёв плеч
        x = p.rng.choice((-1, 1)) * p.rng.uniform(9, 13)
        z = p.rng.choice((-6.2, 5.2))
        length = p.rng.randint(4, 11)
        p.add(round(x), -25, z, 1, length, 1, 'moss' if p.rng.random() < 0.6 else 'mossd')
    # горб и спина
    p.stack(-28, -15, 12, 8, 4, 3, ROCK, cz=5.5, wobble=0.5)
    p.bumps(5, -27, -17, 6, 1.5, MOSSY, cz=6)
    # воротник вокруг шеи
    for _ in range(5):
        p.add(round(p.rng.uniform(-5, 3)), -33, round(p.rng.uniform(-3, 2)), 2, 2, 2, p.mat(ROCK))
    return p


def neck():
    p = Part('neck', 202)
    p.stack(0, -4, 4.5, 4, 4.5, 4, ROCK, lean_z=-1.0, wobble=0.5)
    return p


def head():
    p = Part('head', 303)
    p.add(-7, -11, -7, 14, 11, 14, 'head')
    # бугры на затылке и макушке (не на лице)
    for _ in range(9):
        w, h, d = p.rng.randint(2, 4), p.rng.randint(1, 3), p.rng.randint(2, 4)
        if p.rng.random() < 0.5:
            p.add(round(p.rng.uniform(-7, 7 - w)), -11 - h + 1, round(p.rng.uniform(-2, 7 - d)), w, h, d,
                  p.mat({'stone': 3, 'moss': 2, 'mossd': 1}))
        else:
            side = p.rng.choice((-1, 1))
            p.add(6.5 if side > 0 else -7.5 - 0, round(p.rng.uniform(-10, -2)), round(p.rng.uniform(-2, 6 - d)),
                  1, h + 1, d, p.mat(ROCK))
    # кривая «труба» слева сверху, как на референсе
    p.add(-6.5, -15, -1.5, 3, 4, 3, 'black')
    p.add(-7.0, -18, -1.0, 2.5, 3, 2.5, 'black')
    p.add(-6.5, -20, -0.5, 2, 2, 2, 'bark')
    p.add(-5.5, -21, 0.0, 1, 1, 1, 'black')
    return p


def jaw():
    p = Part('jaw', 404)
    p.add(-6.5, 0, -11, 13, 3, 12, 'jaw')
    return p


def censor():
    p = Part('censor', 505)
    p.add(-8, -8, -0.5, 16, 16, 1, 'censor')
    return p


def arm(prefix, seed, side):
    up = Part(prefix + '_arm', seed)
    up.add(-4, -4, -4, 8, 6, 8, 'stone')                                      # дельта
    up.add(-3.5 + side, -6, -3, 5, 2, 6, 'moss')                              # мох на плече
    up.add(-2 + side * 2, -7, -2, 2, 1, 3, 'mossd')
    up.stack(2, 20, 6, 5, 6, 5, ROCK, wobble=0.5)
    up.bumps(5, 3, 17, 3, 3, ROCK_BLOODY)
    up.add(-3.5, 18, -3.5, 7, 5, 7, 'stone')                                  # локоть
    up.add(-1 + side, 19, 2.5, 2, 3, 2, 'black')
    fore = Part(prefix + '_forearm', seed + 1)
    fore.stack(1, 15, 5, 4, 5, 4, ROCK, wobble=0.5)
    fore.bumps(4, 2, 14, 2.5, 2.5, ROCK_BLOODY)
    fore.add(-3, 15, -3, 6, 3, 6, 'iron')                                      # кандалы
    fore.add(-2.5, 18, -2.5, 5, 4, 5, 'stone')
    hand = Part(prefix + '_hand', seed + 2)
    hand.add(-3, 0, -2, 6, 3, 4, 'black')
    hand.add(-3.5, 2, -2.5, 7, 3, 5, 'stone')
    for i in range(4):
        hand.add(-3 + i * 1.6, 4.5, -2.8, 1.2, 1, 1.2, 'claw')                 # костяшки
    hand.add(-2.8 * side - 0.5, 1, -2.5, 1, 5, 1, 'claw')                       # большой палец
    fingers = Part(prefix + '_fingers', seed + 3)
    for i, x in enumerate((-2.25, -0.75, 0.75, 2.25)):
        length = fingers.rng.randint(7, 10)
        y = 0
        dz = 0.0
        while y < length:
            seg = min(fingers.rng.randint(2, 3), length - y)
            fingers.add(x - 0.5, y, -1.5 + dz, 1, seg, 1, 'claw')
            y += seg
            dz -= fingers.rng.choice((0, 0.25, 0.5))  # когти загибаются
    return up, fore, hand, fingers


def all_parts():
    parts = {}
    lt, ls = leg('left', 11, 1)
    rt, rs = leg('right', 21, -1)
    parts.update({'leftThigh': lt, 'leftShin': ls, 'rightThigh': rt, 'rightShin': rs})
    parts['torso'] = torso()
    parts['neck'] = neck()
    parts['head'] = head()
    parts['jaw'] = jaw()
    parts['censor'] = censor()
    a, f, h, fi = arm('left', 31, 1)
    parts.update({'leftArm': a, 'leftForearm': f, 'leftHand': h, 'leftFingers': fi})
    a, f, h, fi = arm('right', 41, -1)
    parts.update({'rightArm': a, 'rightForearm': f, 'rightHand': h, 'rightFingers': fi})
    return parts


def fmt(v):
    s = ('%.2f' % v).rstrip('0').rstrip('.')
    return (s if s not in ('-0', '') else '0') + 'F'


def write_java(parts):
    lines = [
        'package com.divinedread.client.render;',
        '',
        'import net.minecraft.client.model.geom.builders.CubeListBuilder;',
        'import net.minecraftforge.api.distmarker.Dist;',
        'import net.minecraftforge.api.distmarker.OnlyIn;',
        '',
        '/**',
        ' * СГЕНЕРИРОВАНО tools/hollow_god_shape.py - не править руками.',
        ' * Поблочная «билдерская» форма Пустого Бога: кубы каждой части модели.',
        ' */',
        '@OnlyIn(Dist.CLIENT)',
        'final class HollowGodShape {',
    ]
    for name, part in parts.items():
        lines.append('    static CubeListBuilder %s() {' % name)
        lines.append('        CubeListBuilder b = CubeListBuilder.create();')
        for x, y, z, w, h, d, u, v in part.boxes:
            lines.append('        b.texOffs(%d, %d).addBox(%s, %s, %s, %s, %s, %s);' % (
                u, v, fmt(x), fmt(y), fmt(z), fmt(w), fmt(h), fmt(d)))
        lines.append('        return b;')
        lines.append('    }')
        lines.append('')
    lines.append('    private HollowGodShape() {}')
    lines.append('}')
    with open(JAVA_OUT, 'w', encoding='utf-8') as f:
        f.write('\n'.join(lines) + '\n')
    return sum(len(p.boxes) for p in parts.values())


# ---------------------------------------------------------------- текстура
BLOCKS = {
    'deepslate': ((56, 56, 62), 7), 'blackstone': ((42, 38, 44), 6), 'tuff': ((72, 72, 68), 7),
    'moss': ((70, 104, 42), 12), 'moss_dark': ((50, 78, 32), 10), 'leaves': ((44, 70, 30), 14),
    'wart': ((118, 20, 24), 12), 'crimson': ((92, 16, 26), 10), 'redstone': ((176, 28, 22), 16),
    'mud': ((64, 50, 40), 8), 'iron': ((62, 64, 70), 6), 'rust': ((96, 56, 36), 10),
    'claw': ((60, 52, 48), 8), 'bone': ((170, 160, 138), 8), 'bark': ((58, 44, 34), 8),
}
MIXES = {
    'stoneA': {'deepslate': 6, 'blackstone': 3, 'tuff': 2, 'moss': 0.7, 'wart': 0.5},
    'stoneB': {'deepslate': 5, 'tuff': 2, 'moss': 1.8, 'moss_dark': 1, 'crimson': 0.4},
    'stoneC': {'deepslate': 5, 'blackstone': 2, 'wart': 1.3, 'crimson': 1, 'redstone': 0.25},
    'stoneD': {'blackstone': 5, 'deepslate': 3, 'mud': 1.5, 'moss_dark': 0.6},
    'moss': {'moss': 6, 'moss_dark': 3, 'leaves': 2},
    'mossd': {'moss_dark': 5, 'leaves': 4, 'moss': 1},
    'blood': {'wart': 5, 'crimson': 4, 'redstone': 0.6, 'deepslate': 1},
    'wart': {'wart': 6, 'crimson': 3},
    'mud': {'mud': 6, 'blackstone': 2},
    'black': {'blackstone': 7, 'deepslate': 2},
    'iron': {'iron': 6, 'rust': 3},
    'claw': {'claw': 6, 'bone': 1},
    'bark': {'bark': 5, 'blackstone': 2},
}


def pick(rng, mix):
    r = rng.random() * sum(mix.values())
    for k, w in mix.items():
        r -= w
        if r <= 0:
            return k
    return next(iter(mix))


def mini_block(img, x0, y0, kind, rng):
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


def box_faces(u, v, w, h, d):
    return [('up', u + d, v, w, d), ('down', u + d + w, v, w, d), ('east', u, v + d, d, h),
            ('north', u + d, v + d, w, h), ('west', u + d + w, v + d, d, h), ('south', u + 2 * d + w, v + d, w, h)]


def paint_chain(img, u, v, w, h, d, rng):
    for _, x0, y0, fw, fh in box_faces(u, v, w, h, d):
        for py in range(y0 * PX, (y0 + fh) * PX):
            k = py % 8
            for px in range(x0 * PX, (x0 + fw) * PX):
                e = px - x0 * PX
                if k in (6, 7) or (k in (2, 3) and e in (1, 2)):
                    img.set(px, py, (0, 0, 0, 0))
                else:
                    img.set(px, py, shade((92, 94, 104) if e < 2 else (58, 60, 68), rng.randint(-6, 6)))


def paint_texture():
    rng = random.Random(42)
    tex = Img(256 * PX, 128 * PX)
    for name, (ru, rv, rw, rh) in REGIONS.items():
        mix = MIXES[name]
        for uy in range(rh):
            for ux in range(rw):
                mini_block(tex, (ru + ux) * PX, (rv + uy) * PX, pick(rng, mix), rng)
        if name.startswith('stone'):  # потёки крови и лозы по атласу
            for _ in range(rw // 3):
                sx = (ru + rng.randrange(rw)) * PX + rng.randrange(PX)
                sy = (rv + rng.randrange(rh)) * PX
                color = (104, 10, 14) if rng.random() < 0.6 else (62, 98, 38)
                for yy in range(sy, min((rv + rh) * PX, sy + rng.randint(6, 24))):
                    tex.set(sx, yy, shade(color, rng.randint(-12, 10)))

    # голова: тёмная, лицевая грань - настоящее лицо
    hu, hv = EXACT['head']
    for _, x0, y0, fw, fh in box_faces(hu, hv, 14, 11, 14):
        for uy in range(fh):
            for ux in range(fw):
                mini_block(tex, (x0 + ux) * PX, (y0 + uy) * PX, pick(rng, MIXES['stoneB']), rng)
    fx, fy = (hu + 14) * PX, (hv + 14) * PX
    W, H = 14 * PX, 11 * PX
    for y in range(H):
        for x in range(W):
            c = shade((132, 124, 118), rng.randint(-8, 8))
            if y < 6:
                c = shade((70, 64, 60), rng.randint(-6, 6))
            tex.set(fx + x, fy + y, c)
    for _ in range(8):
        x, y = rng.randrange(W), rng.randrange(H)
        for _ in range(rng.randint(6, 14)):
            tex.set(fx + x, fy + y, (92, 70, 68))
            x = max(0, min(W - 1, x + rng.choice((-1, 0, 1))))
            y = max(0, min(H - 1, y + rng.choice((0, 1))))
    for ex in (16, 40):
        for y in range(10, 26):
            for x in range(ex - 8, ex + 8):
                ddx, ddy = (x - ex + 0.5) / 7.5, (y - 18) / 7.0
                if ddx * ddx + ddy * ddy < 1.0:
                    tex.set(fx + x, fy + y, (6, 2, 4))
        for dx in (-1, 0):
            for dy in (-1, 0):
                tex.set(fx + ex + dx, fy + 18 + dy, (230, 30, 24))
        for y in range(25, H):
            tex.set(fx + ex - 2 + (y // 7) % 2, fy + y, (120, 6, 10) if y % 3 else (160, 18, 18))
    for x in range(14, 42):
        for y in range(36, 44):
            if abs(x - 28) < 14 - (y - 36):
                tex.set(fx + x, fy + y, (10, 2, 4))

    # челюсть
    ju, jv = EXACT['jaw']
    for _, x0, y0, fw, fh in box_faces(ju, jv, 13, 3, 12):
        for uy in range(fh):
            for ux in range(fw):
                mini_block(tex, (x0 + ux) * PX, (y0 + uy) * PX, 'blackstone', rng)
    jx, jy = (ju + 12) * PX, (jv + 12) * PX
    for y in range(3 * PX):
        for x in range(13 * PX):
            tex.set(jx + x, jy + y, (12, 2, 6))
    for x in range(2, 13 * PX - 2, 3):
        for y in range(5):
            tex.set(jx + x, jy + y, (214, 204, 182))

    # цепи
    for key, h in (('tether', 12), ('backchain', 10), ('wristchain', 6)):
        u, v = EXACT[key]
        paint_chain(tex, u, v, 1, h, 1, rng)

    # квадрат, которым замазано лицо: мазки белой краски
    cu, cv = EXACT['censor']
    for _, x0, y0, fw, fh in box_faces(cu, cv, 16, 16, 1):
        for py in range(y0 * PX, (y0 + fh) * PX):
            stroke = rng.randint(-4, 4)
            for px in range(x0 * PX, (x0 + fw) * PX):
                c = 242 + stroke + rng.randint(-3, 3)
                tex.set(px, py, (min(255, c), min(255, c), min(255, c - 4)))
    tex.save(os.path.join(TEX, 'hollow_god.png'))

    glow = Img(256 * PX, 128 * PX)
    for _, x0, y0, fw, fh in box_faces(cu, cv, 16, 16, 1):
        for py in range(y0 * PX, (y0 + fh) * PX):
            for px in range(x0 * PX, (x0 + fw) * PX):
                glow.set(px, py, (150, 150, 146, 255))
    glow.save(os.path.join(TEX, 'hollow_god_glow.png'))

    eyes = Img(256 * PX, 128 * PX)
    for ex in (16, 40):
        for dx in range(-3, 3):
            for dy in range(-3, 3):
                if dx * dx + dy * dy < 9:
                    eyes.set(fx + ex + dx, fy + 18 + dy, (255, 40, 24) if dx * dx + dy * dy < 3 else (140, 0, 0))
    eyes.save(os.path.join(TEX, 'hollow_god_eyes.png'))


# ---------------------------------------------------------------- превью (вид спереди и сбоку)
PIVOTS = {  # положение опорной точки части в покое (сумма смещений родителей), единицы модели
    'leftThigh': (4.5, -26, 0), 'leftShin': (4.5, -2, 0), 'rightThigh': (-4.5, -26, 0), 'rightShin': (-4.5, -2, 0),
    'torso': (0, -26, 0), 'neck': (0, -55, -1.5), 'head': (0, -59, -2.5), 'jaw': (0, -59, 1.5),
    'censor': (0, -64.5, -10.1),
    'leftArm': (13, -52, 0), 'leftForearm': (13, -30, 0), 'leftHand': (13, -8, 0), 'leftFingers': (13, -3, 0),
    'rightArm': (-13, -52, 0), 'rightForearm': (-13, -30, 0), 'rightHand': (-13, -8, 0), 'rightFingers': (-13, -3, 0),
}


def preview(parts, out):
    from PIL import Image, ImageDraw
    tex = Image.open(os.path.join(TEX, 'hollow_god.png')).convert('RGBA')
    S = 5
    views = []
    for view in ('front', 'side'):
        W, H = 80 * S, 116 * S
        img = Image.new('RGBA', (W, H))
        d = ImageDraw.Draw(img)
        for y in range(H):
            c = int(70 + 60 * (1 - y / H))
            d.line([(0, y), (W, y)], fill=(c, c + 6, c + 18, 255))
        faces = []
        for name, part in parts.items():
            px, py, pz = PIVOTS[name]
            for x, y, z, w, h, dd, u, v in part.boxes:
                X, Y, Z = px + x, py + y, pz + z
                if view == 'front':  # грань north, глубина z
                    faces.append((Z, X, Y, w, h, (u + dd, v + dd, w, h)))
                else:  # вид слева: грань east (x+?) -> используем west/east по глубине x
                    faces.append((-(X + w), Z, Y, dd, h, (u, v + dd, dd, h)))
        faces.sort(key=lambda f: -f[0])
        ox, oy = 40, 90
        for _, X, Y, w, h, (tu, tv, tw, th) in faces:
            crop = tex.crop((int(tu * PX), int(tv * PX), int((tu + tw) * PX), int((tv + th) * PX)))
            crop = crop.resize((max(1, int(w * S)), max(1, int(h * S))), Image.NEAREST)
            img.alpha_composite(crop, (int((ox + X) * S), int((oy + Y) * S)))
        views.append(img)
    sheet = Image.new('RGBA', (views[0].width * 2 + 10, views[0].height), (30, 30, 34, 255))
    sheet.alpha_composite(views[0], (0, 0))
    sheet.alpha_composite(views[1], (views[0].width + 10, 0))
    sheet.save(out)


def build(preview_path=None):
    parts = all_parts()
    count = write_java(parts)
    paint_texture()
    if preview_path:
        preview(parts, preview_path)
    return count


if __name__ == '__main__':
    out = sys.argv[sys.argv.index('--preview') + 1] if '--preview' in sys.argv else None
    print('cubes:', build(out))
