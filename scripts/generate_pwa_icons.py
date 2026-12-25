"""Generates anti-aliased 4x-supersampled institutional PNG icons for Unity Bank PWA."""
import math
import os
from PIL import Image, ImageDraw

OUT_DIR = r"D:\BankManagementSystem\src\main\webapp\icons"
os.makedirs(OUT_DIR, exist_ok=True)


def lerp(a, b, t):
    return int(round(a + (b - a) * t))


def make_gradient(size, c1, c2):
    img = Image.new("RGBA", (size, size))
    px = img.load()
    denom = max(1, (size - 1) * 2)
    for y in range(size):
        for x in range(size):
            t = (x + y) / denom
            px[x, y] = (lerp(c1[0], c2[0], t), lerp(c1[1], c2[1], t), lerp(c1[2], c2[2], t), 255)
    return img


def star_points(cx, cy, r_outer, r_inner):
    pts = []
    for i in range(8):
        angle = math.radians(i * 45 - 90)
        r = r_outer if i % 2 == 0 else r_inner
        pts.append((cx + r * math.cos(angle), cy + r * math.sin(angle)))
    return pts


def draw_bank_icon(final_size, maskable=False):
    scale = 4
    s = final_size * scale
    bg = make_gradient(s, (12, 27, 48), (26, 59, 104))

    # Rounded mask unless maskable (Android adaptive icons want full-bleed background)
    if not maskable:
        mask = Image.new("L", (s, s), 0)
        md = ImageDraw.Draw(mask)
        md.rounded_rectangle([0, 0, s - 1, s - 1], radius=int(s * 0.22), fill=255)
        canvas = Image.new("RGBA", (s, s), (0, 0, 0, 0))
        canvas.paste(bg, (0, 0), mask)
    else:
        canvas = bg.copy()

    d = ImageDraw.Draw(canvas)
    pad = int(s * (0.20 if maskable else 0.08))
    inner_r = int(s * 0.16)
    if not maskable:
        d.rounded_rectangle([pad, pad, s - pad, s - pad], radius=inner_r,
                            outline=(221, 190, 122, 95), width=max(2, int(s * 0.022)))

    # Scale inner emblem coordinates into safe box
    box_scale = 0.66 if maskable else 1.0
    ox = s * (1 - box_scale) / 2
    oy = s * (1 - box_scale) / 2

    def pt(vx, vy):
        return (ox + (vx / 64.0) * s * box_scale, oy + (vy / 64.0) * s * box_scale)

    # White architectural "U" vault pillars (seamless cutout using alpha mask)
    lw = pt(18, 19)[0]
    rw = pt(46, 19)[0]
    pw = pt(26, 19)[0] - lw
    top_y = pt(18, 19)[1]
    curve_y = pt(18, 37.5)[1]
    bot_y = pt(18, 51)[1]

    u_mask = Image.new("L", (s, s), 0)
    ud = ImageDraw.Draw(u_mask)
    ud.rectangle([lw, top_y, rw, curve_y], fill=255)
    ud.pieslice([lw, curve_y - (rw - lw) / 2, rw, bot_y], start=0, end=180, fill=255)
    inner_r_x = (rw - lw) / 2 - pw
    ud.rectangle([lw + pw, top_y - 4, rw - pw, curve_y + 2], fill=0)
    ud.pieslice([lw + pw, curve_y - inner_r_x, rw - pw, curve_y + inner_r_x], start=0, end=180, fill=0)
    white_layer = Image.new("RGBA", (s, s), (255, 255, 255, 255))
    canvas.paste(white_layer, (0, 0), u_mask)

    # Antique heritage gold 4-point crest star
    cx, cy = pt(32, 22)
    ro = (9.2 / 64.0) * s * box_scale
    ri = (2.7 / 64.0) * s * box_scale
    d.polygon(star_points(cx, cy, ro, ri), fill=(224, 188, 110, 255))

    out = canvas.resize((final_size, final_size), Image.Resampling.LANCZOS)
    return out


def draw_pay_icon(final_size):
    scale = 4
    s = final_size * scale
    bg = make_gradient(s, (20, 27, 25), (21, 105, 71))
    mask = Image.new("L", (s, s), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, s - 1, s - 1], radius=int(s * 0.22), fill=255)
    canvas = Image.new("RGBA", (s, s), (0, 0, 0, 0))
    canvas.paste(bg, (0, 0), mask)
    d = ImageDraw.Draw(canvas)
    pad = int(s * 0.08)
    d.rounded_rectangle([pad, pad, s - pad, s - pad], radius=int(s * 0.16),
                        outline=(236, 215, 168, 100), width=max(2, int(s * 0.022)))
    cx, cy = s / 2, s * 0.45
    d.polygon(star_points(cx, cy, s * 0.28, s * 0.075), fill=(238, 216, 168, 255))
    d.rounded_rectangle([s * 0.30, s * 0.78, s * 0.70, s * 0.835], radius=int(s * 0.03),
                        fill=(255, 255, 255, 225))
    return canvas.resize((final_size, final_size), Image.Resampling.LANCZOS)


draw_bank_icon(192, maskable=False).save(os.path.join(OUT_DIR, "icon-192.png"))
draw_bank_icon(512, maskable=False).save(os.path.join(OUT_DIR, "icon-512.png"))
draw_bank_icon(512, maskable=True).save(os.path.join(OUT_DIR, "icon-maskable-512.png"))
draw_bank_icon(180, maskable=True).save(os.path.join(OUT_DIR, "apple-touch-icon.png"))
draw_pay_icon(192).save(os.path.join(OUT_DIR, "icon-pay-192.png"))
print("PWA icons generated successfully in", OUT_DIR)
