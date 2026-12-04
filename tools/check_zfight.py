"""Lists pairs of faces in an OBJ that lie in the same plane, face the same way and overlap: these z-fight.

Usage: python tools/check_zfight.py <model.obj> [...]
"""
import sys
from collections import defaultdict


def load(path):
    v, faces = [], []
    for line in open(path):
        p = line.split()
        if not p:
            continue
        if p[0] == "v":
            v.append(tuple(map(float, p[1:4])))
        elif p[0] == "f":
            faces.append([v[int(t.split("/")[0]) - 1] for t in p[1:]])
    return faces


def sub(a, b): return (a[0] - b[0], a[1] - b[1], a[2] - b[2])
def cross(a, b): return (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
def dot(a, b): return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]


def normal(f):
    n = cross(sub(f[1], f[0]), sub(f[2], f[0]))
    l = dot(n, n) ** 0.5
    return tuple(x / l for x in n) if l else None


def project(f, n):
    ax = max(range(3), key=lambda i: abs(n[i]))
    i, j = [k for k in range(3) if k != ax]
    pts = [(p[i], p[j]) for p in f]
    area = sum(pts[k][0] * pts[(k + 1) % len(pts)][1] - pts[(k + 1) % len(pts)][0] * pts[k][1] for k in range(len(pts)))
    return pts if area > 0 else pts[::-1]


def clip(subject, clipper):
    def inside(p, a, b): return (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0]) > 1e-9
    def inter(p, q, a, b):
        x1, y1, x2, y2, x3, y3, x4, y4 = *p, *q, *a, *b
        d = (x1 - x2) * (y3 - y4) - (y1 - y2) * (x3 - x4)
        t = ((x1 - x3) * (y3 - y4) - (y1 - y3) * (x3 - x4)) / d
        return (x1 + t * (x2 - x1), y1 + t * (y2 - y1))
    out = subject
    for k in range(len(clipper)):
        a, b = clipper[k], clipper[(k + 1) % len(clipper)]
        inp, out = out, []
        for m in range(len(inp)):
            p, q = inp[m], inp[(m + 1) % len(inp)]
            if inside(q, a, b):
                if not inside(p, a, b): out.append(inter(p, q, a, b))
                out.append(q)
            elif inside(p, a, b):
                out.append(inter(p, q, a, b))
        if not out: return 0
    return abs(sum(out[k][0] * out[(k + 1) % len(out)][1] - out[(k + 1) % len(out)][0] * out[k][1] for k in range(len(out)))) / 2


for path in sys.argv[1:]:
    groups = defaultdict(list)
    for f in load(path):
        n = normal(f)
        if n:
            groups[(round(n[0], 3), round(n[1], 3), round(n[2], 3), round(dot(n, f[0]), 4))].append(f)
    bad = 0
    for key, fs in groups.items():
        n = key[:3]
        for a in range(len(fs)):
            pa = project(fs[a], n)
            for b in range(a + 1, len(fs)):
                if clip(pa, project(fs[b], n)) > 1e-5:
                    bad += 1
    print(path, "overlapping coplanar face pairs:", bad)
