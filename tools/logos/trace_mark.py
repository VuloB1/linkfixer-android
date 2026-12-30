"""Trace the exact silhouette of a reference PNG and write the app logo.

Usage: /tmp/lv/bin/python tools/logos/trace_mark.py path/to/reference.png

It picks the bright mark pixels, follows the real edge, fits the mark box to 68%
of the 256 viewBox and rewrites the Android icons.
"""
import os
import sys

import numpy as np
from PIL import Image, ImageDraw
from shapely.geometry import LineString, Polygon
from shapely.ops import polygonize, unary_union

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT = os.path.join(ROOT, "tools", "logos", "x")
ANDROID = os.path.join(ROOT, "app", "src", "main", "res", "drawable")

VB = 256.0
FILL = 0.68   # mark width as a share of the icon box
EPS = 1.4     # simplification tolerance, in image pixels


def load_mask(path):
    im = Image.open(path).convert("RGB")
    if max(im.size) > 1024:
        im = im.resize((1024, int(im.height * 1024 / im.width)), Image.LANCZOS)
    a = np.asarray(im).astype(np.int16)
    r, g, b = a[..., 0], a[..., 1], a[..., 2]
    # The mark is a bright cyan/turquoise; the background is dark.
    mask = (g > 90) & (g + b > r * 2 + 60)
    core = mask & np.roll(mask, 2, 0) & np.roll(mask, -2, 0) & np.roll(mask, 2, 1) & np.roll(mask, -2, 1)
    if not core.any():
        core = mask
    if not core.any():
        raise SystemExit("No encontré la marca en la imagen (píxeles turquesa).")
    # Median of the solid core: no anti-aliased pixels, so the color is exact.
    color = tuple(int(np.median(a[..., c][core])) for c in range(3))
    return mask, color


def polygons(mask):
    """Border edges of the mask, merged into closed polygons (holes included)."""
    m = mask
    pad = np.zeros((m.shape[0] + 2, m.shape[1] + 2), bool)
    pad[1:-1, 1:-1] = m
    up = pad[:-2, 1:-1]
    down = pad[2:, 1:-1]
    left = pad[1:-1, :-2]
    right = pad[1:-1, 2:]
    core = pad[1:-1, 1:-1]

    segs = []
    ys, xs = np.nonzero(core & ~up)
    segs += [LineString([(x, y), (x + 1, y)]) for x, y in zip(xs, ys)]
    ys, xs = np.nonzero(core & ~right)
    segs += [LineString([(x + 1, y), (x + 1, y + 1)]) for x, y in zip(xs, ys)]
    ys, xs = np.nonzero(core & ~down)
    segs += [LineString([(x + 1, y + 1), (x, y + 1)]) for x, y in zip(xs, ys)]
    ys, xs = np.nonzero(core & ~left)
    segs += [LineString([(x, y + 1), (x, y)]) for x, y in zip(xs, ys)]

    return list(polygonize(unary_union(segs)))


def mark_shape(path):
    mask, color = load_mask(path)
    polys = polygons(mask)
    if not polys:
        raise SystemExit("No pude cerrar la silueta.")
    shape = unary_union([Polygon(p.exterior) for p in polys])
    if shape.geom_type == "MultiPolygon":
        shape = max(shape.geoms, key=lambda p: p.area)
    return shape.simplify(EPS, preserve_topology=True), color


def to_viewbox(shape):
    minx, miny, maxx, maxy = shape.bounds
    side = max(maxx - minx, maxy - miny)
    s = VB * FILL / side
    cx, cy = (minx + maxx) / 2, (miny + maxy) / 2

    def tx(x, y):
        return VB / 2 + (x - cx) * s, VB / 2 + (y - cy) * s

    return [[tx(x, y) for x, y in ring.coords[:-1]]
            for ring in [shape.exterior] + list(shape.interiors)]


def path_data(rings, scale=1.0, off=0.0):
    parts = []
    for pts in rings:
        seq = " L ".join(f"{x * scale + off:.2f} {y * scale + off:.2f}" for x, y in pts)
        parts.append("M " + seq + " Z")
    return " ".join(parts)


def vector(data, size_dp, color):
    return (
        '<?xml version="1.0" encoding="utf-8"?>\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        f'    android:width="{size_dp}dp"\n'
        f'    android:height="{size_dp}dp"\n'
        '    android:viewportWidth="256"\n'
        '    android:viewportHeight="256">\n'
        f'    <path android:pathData="{data}" android:fillColor="{color}"/>\n'
        "</vector>\n"
    )


def main():
    if len(sys.argv) < 2:
        raise SystemExit("Uso: trace_mark.py imagen.png")
    shape, color = mark_shape(sys.argv[1])
    hexcolor = "#{:02X}{:02X}{:02X}".format(*color)
    rings = to_viewbox(shape)
    data = path_data(rings)

    os.makedirs(OUT, exist_ok=True)
    with open(os.path.join(OUT, "traced.svg"), "w") as f:
        f.write(
            '<svg xmlns="http://www.w3.org/2000/svg" width="512" height="512" '
            'viewBox="0 0 256 256"><rect width="256" height="256" rx="52" fill="#05070A"/>'
            f'<path d="{data}" fill="{hexcolor}" fill-rule="evenodd"/></svg>'
        )

    ss = 4
    img = Image.new("RGB", (512 * ss, 512 * ss), (5, 7, 10))
    d = ImageDraw.Draw(img)
    k = 512 * ss / VB
    for i, pts in enumerate(rings):
        d.polygon([(x * k, y * k) for x, y in pts], fill=tuple(color) if i == 0 else (5, 7, 10))
    img.resize((512, 512), Image.LANCZOS).save(os.path.join(OUT, "logo_x_512.png"))

    with open(os.path.join(ANDROID, "ic_logo.xml"), "w") as f:
        f.write(vector(data, 64, hexcolor))
    # Adaptive icon: the 108dp layer shows a centered circle of 72dp.
    # Center the mark in the 256 viewport and size it to 60% of that circle.
    s = 0.588
    off = VB / 2 * (1 - s)
    fg = path_data(rings, s, off)
    with open(os.path.join(ANDROID, "ic_launcher_foreground.xml"), "w") as f:
        f.write(vector(fg, 108, hexcolor))
    with open(os.path.join(ANDROID, "ic_launcher_monochrome.xml"), "w") as f:
        f.write(vector(fg, 108, "#FFFFFF"))
    with open(os.path.join(ANDROID, "ic_notify.xml"), "w") as f:
        f.write(vector(path_data(rings, 0.75, 32), 24, "#FFFFFF"))
    print("traced", hexcolor, "rings", len(rings), "points", sum(len(r) for r in rings))


if __name__ == "__main__":
    main()
