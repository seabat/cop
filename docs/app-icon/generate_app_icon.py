"""C.O.P のアプリアイコン（アクリルケースに並ぶカットパイ3個）の SVG を、このフォルダに書き出す。

使い方は README.md を参照。
"""
import math
import os

LINE = "#6B3420"


def st(w):
    return f'stroke="{LINE}" stroke-width="{w}" stroke-linejoin="round" stroke-linecap="round"'


def poly(*ps):
    return "M" + "L".join(f"{x:.1f} {y:.1f}" for x, y in ps) + "Z"


def line(*ps):
    return "M" + "L".join(f"{x:.1f} {y:.1f}" for x, y in ps)


def edge(d, a=24, b=10):
    """太めのアクリルのふち"""
    return (f'<g fill="none" stroke-linejoin="round" stroke-linecap="round"><path d="{d}" stroke="#3F8796" stroke-width="{a}"/>'
            f'<path d="{d}" stroke="#F4FFFF" stroke-width="{b}"/></g>')


def cherry(x, y, r):
    """つや付きのさくらんぼ1粒"""
    return (f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r}" fill="#D7263D" stroke="#A3142B" stroke-width="{r*.12:.1f}"/>'
            f'<ellipse cx="{x-r*.32:.1f}" cy="{y-r*.38:.1f}" rx="{r*.26:.1f}" ry="{r*.17:.1f}" fill="#fff" opacity=".8" transform="rotate(-30 {x-r*.32:.1f} {y-r*.38:.1f})"/>')


def topping(cx, cy, r):
    """クリームに埋まったさくらんぼの飾り（影と重なりで接地させる）"""
    def lobes(ps, w):
        a = "".join(f'<ellipse cx="{cx+x*r:.1f}" cy="{cy+y*r:.1f}" rx="{q*r:.1f}" ry="{q*r*.8:.1f}" fill="#FFF8EC" stroke="{LINE}" stroke-width="{w}"/>' for x, y, q in ps)
        return a + "".join(f'<ellipse cx="{cx+x*r:.1f}" cy="{cy+y*r:.1f}" rx="{q*r:.1f}" ry="{q*r*.8:.1f}" fill="#FFF8EC"/>' for x, y, q in ps)
    tx, ty = cx-r*.1, cy-r*2.75
    o = [f'<ellipse cx="{cx+r*.12:.1f}" cy="{cy+r*.42:.1f}" rx="{r*2.45:.1f}" ry="{r*.85:.1f}" fill="#6B3420" opacity=".38"/>']
    o.append(lobes([(-1.45, -.1, .7), (1.45, -.1, .7), (0, -.35, .9)], 24))
    o.append(f'<path d="M{cx-r*.85} {cy-r*1.4} Q{cx-r*.8} {cy-r*2.2} {tx} {ty} Q{cx+r*.8} {cy-r*2.2} {cx+r*.85} {cy-r*1.4}" fill="none" stroke="#4E7D34" stroke-width="{r*.2}" stroke-linecap="round" stroke-linejoin="round"/>')
    o.append(f'<path d="M{tx} {ty} Q{tx-r*.9} {ty-r*1.0} {tx-r*2.0} {ty-r*.1} Q{tx-r*1.0} {ty+r*.8} {tx} {ty}Z" fill="#7DB84B" stroke="#4E7D34" stroke-width="{r*.14}" stroke-linejoin="round"/>')
    o.append(cherry(cx-r*.9, cy-r*.7, r) + cherry(cx+r*.9, cy-r*.7, r))
    # 手前のクリームでさくらんぼの下側を隠す
    o.append(lobes([(-1.65, .22, .55), (1.65, .22, .55), (-.85, .4, .62), (.85, .4, .62), (0, .5, .66)], 24))
    for x in (-.85, 0, .85):
        o.append(f'<path d="M{cx+(x-.3)*r:.1f} {cy+r*.62:.1f} Q{cx+x*r:.1f} {cy+r*.86:.1f} {cx+(x+.3)*r:.1f} {cy+r*.62:.1f}" fill="none" stroke="#EBCFAF" stroke-width="9" stroke-linecap="round"/>')
    return "".join(o)


def pie_slice(deco=None):
    """カットしたパイ。左手前が先端、右奥がふち"""
    X0, Y0, S, k, h = 150, 560, 650, .64, 185
    t0, t1 = -9, 47  # 切り口の角度（度）
    W = 16           # 輪郭線の太さ

    def P(r, t, z=0):
        t = math.radians(t)
        return X0 + S*r*math.cos(t), Y0 - S*r*math.sin(t)*k + z

    def poly(pts):
        return "M" + "L".join(f"{x:.1f} {y:.1f}" for x, y in pts) + "Z"

    def lerp(a, b, u):
        return a[0]+(b[0]-a[0])*u, a[1]+(b[1]-a[1])*u
    st = f'stroke="{LINE}" stroke-width="{W}" stroke-linejoin="round" stroke-linecap="round"'
    o = []
    # 影
    o.append(f'<ellipse cx="520" cy="{Y0+h+10}" rx="400" ry="62" fill="#8A3B2A" opacity=".18"/>')
    # ふちの外側の側面
    arc = range(t0, 31, 3)
    o.append(f'<path d="{poly([P(1, t) for t in arc] + [P(.9, t, h) for t in reversed(arc)])}" fill="#DB9440" {st}/>')
    # 上面（フィリング＋さくらんぼ＋格子）
    top = poly([P(0, 0)] + [P(1, t) for t in range(t0, t1+1, 2)])
    o.append(f'<clipPath id="top"><path d="{top}"/></clipPath><path d="{top}" fill="#A3142B"/><g clip-path="url(#top)">')
    ax = math.radians((t0+t1)/2)
    step, w = 205, 78
    for i in range(0, 5):
        for j in range(-2, 5):
            a, b = i*step+step*.5, j*step+step*.5
            c, s = math.cos(ax-math.pi/4), math.sin(ax-math.pi/4)
            x, y = a*c-b*s, a*s+b*c
            o.append(cherry(X0+x, Y0-y*k, 66))
    o.append(f'<g transform="translate({X0} {Y0}) scale(1 {-k}) rotate({math.degrees(ax)-45})">')

    def strip(p, q, L, horiz):
        d, g = (f'M{p} {q}h{L}', f'M{p-14} {q+14}h{L+28}') if horiz else (f'M{q} {p}v{L}', f'M{q-14} {p-14}v{L+28}')
        f = f'M{p-14} {q}h{L+28}' if horiz else f'M{q} {p-3}v{L+6}'
        return (f'<path d="{d}" stroke="{LINE}" stroke-width="{w+W*1.7}"/><path d="{f}" stroke="#F6BC68" stroke-width="{w}"/>'
                f'<path d="{g}" stroke="#FFDFA3" stroke-width="16"/>')
    n = range(0, 5)
    for i in n:
        o.append(strip(-300, i*step, 1400, True))
    for j in n:
        o.append(strip(-300, j*step, 1400, False))
    for i in n:
        for j in n:
            if (i+j) % 2:
                o.append(strip(j*step-w*.72, i*step, w*1.44, True))
    o.append(f'</g></g><path d="{top}" fill="none" {st}/>')
    # 手前の切り口
    A, B, C, D = P(0, 0), P(1, t0), P(.9, t0, h), P(0, 0, h)
    face = poly([A, B, C, D])
    o.append(f'<clipPath id="face"><path d="{face}"/></clipPath><path d="{face}" fill="#A3142B"/><g clip-path="url(#face)">')
    for u, v in [(.07, .42), (.25, .56), (.42, .40), (.59, .56), (.76, .42)]:
        x, y = lerp(lerp(A, B, u), lerp(D, C, u), v)
        o.append(cherry(x, y, 58))
    # 上の生地・底の生地・ふちの断面
    e1, e2 = lerp(A, D, .17), lerp(B, C, .17)
    b1, b2 = lerp(A, D, .78), lerp(B, C, .78)
    f1, f2 = lerp(A, B, .86), lerp(D, C, .90)
    o.append(f'<path d="{poly([A, B, e2, e1])}" fill="#F6BC68" {st}/>')
    o.append(f'<path d="{poly([f1, B, C, D, b1, lerp(b1, b2, .84)])}" fill="#F6BC68" {st}/>')
    o.append(f'</g><path d="{face}" fill="none" {st}/>')
    # 垂れるソース
    x, y = lerp(b1, b2, .30)
    o.append(f'<path d="M{x-62} {y-12} Q{x-40} {y} {x-36} {y+30} Q{x-34} {y+58} {x-14} {y+58} Q{x+6} {y+58} {x+8} {y+28} Q{x+12} {y+4} {x+30} {y+10} Q{x+48} {y+14} {x+66} {y-8}" fill="#D7263D" stroke="#A3142B" stroke-width="8" stroke-linejoin="round"/>')
    # 波形のふち（奥から手前へ描き、内側をつなげて一続きの生地にする）
    m = 7
    rim = [P(1.0, t0+(t1-t0)*i/(m-1)) for i in range(m)]
    for x, y in reversed(rim):
        o.append(f'<ellipse cx="{x:.1f}" cy="{y:.1f}" rx="66" ry="54" fill="#EDA84F" {st}/>')
    line = "M" + "L".join(f"{x:.1f} {y:.1f}" for x, y in rim)
    o.append(f'<path d="{line}" fill="none" stroke="#EDA84F" stroke-width="74" stroke-linejoin="round" stroke-linecap="round"/>')
    for x, y in rim:
        o.append(f'<ellipse cx="{x+4:.1f}" cy="{y-10:.1f}" rx="32" ry="19" fill="#FBD08A"/>')
    # 飾り
    x, y = P(.53, 19)
    o.append(deco(x, y+4) if deco else topping(x, y+4, 62))
    return '<g transform="translate(512 512) scale(1.08) translate(-508 -486)">' + "".join(o) + '</g>'


def recolor(svg, table):
    for a, b in table.items():
        svg = svg.replace(a, b)
    return svg

BLUE = {"#A3142B": "#33306E", "#D7263D": "#5566C8"}


def blueberry(x, y, r):
    pts = " ".join(f"{x+r*.42*(1 if i%2 else .5)*math.cos(math.pi*i/5):.1f},{y-r*.3+r*.32*(1 if i%2 else .5)*math.sin(math.pi*i/5):.1f}" for i in range(10))
    return (f'<circle cx="{x:.1f}" cy="{y:.1f}" r="{r}" fill="#5566C8" stroke="#33306E" stroke-width="{r*.14:.1f}"/>'
            f'<polygon points="{pts}" fill="#33306E"/>'
            f'<ellipse cx="{x-r*.5:.1f}" cy="{y+r*.1:.1f}" rx="{r*.14:.1f}" ry="{r*.24:.1f}" fill="#fff" opacity=".6"/>')


def cream(x, y, r):
    """しぼったクリーム1つ"""
    w = r * .16
    return (f'<ellipse cx="{x:.1f}" cy="{y+r*.35:.1f}" rx="{r*1.15:.1f}" ry="{r*.55:.1f}" fill="{LINE}" opacity=".25"/>'
            f'<path d="M{x-r:.1f} {y+r*.25:.1f} Q{x-r*1.05:.1f} {y-r*.2:.1f} {x-r*.62:.1f} {y-r*.28:.1f} Q{x-r*.6:.1f} {y-r*.75:.1f} {x-r*.12:.1f} {y-r*.78:.1f} Q{x+r*.02:.1f} {y-r*1.1:.1f} {x+r*.22:.1f} {y-r*1.12:.1f} Q{x+r*.18:.1f} {y-r*.9:.1f} {x+r*.36:.1f} {y-r*.7:.1f} Q{x+r*.72:.1f} {y-r*.6:.1f} {x+r*.64:.1f} {y-r*.26:.1f} Q{x+r*1.06:.1f} {y-r*.15:.1f} {x+r:.1f} {y+r*.25:.1f} Q{x:.1f} {y+r*.85:.1f} {x-r:.1f} {y+r*.25:.1f}Z" fill="#FFF8EC" {st(round(w,1))}/>'
            f'<path d="M{x-r*.55:.1f} {y-r*.18:.1f} Q{x:.1f} {y+r*.12:.1f} {x+r*.5:.1f} {y-r*.22:.1f}" fill="none" stroke="#E3C39C" stroke-width="{w*.8:.1f}" stroke-linecap="round"/>')


def leaf(x, y, r, a, c="#7DB84B", e="#4E7D34"):
    return (f'<g transform="translate({x:.1f} {y:.1f}) rotate({a})"><path d="M0 0 Q{r*.5} {-r*.5} {r} 0 Q{r*.5} {r*.5} 0 0Z" fill="{c}" stroke="{e}" stroke-width="{r*.1}" stroke-linejoin="round"/>'
            f'<path d="M{r*.15} 0H{r*.7}" stroke="{e}" stroke-width="{r*.06}"/></g>')


def s_blueberry():
    def deco(x, y):
        return (cream(x, y+6, 92) + leaf(x+6, y-88, 90, -25)
                + "".join(blueberry(x+a, y+b, 40) for a, b in [(-46, -62), (44, -62), (0, -34)]))
    # 飾り以外を青に置き換える（飾りはもともと青）
    return recolor(pie_slice(deco), BLUE)


def slice_plain(side, top, hi, deco, crust="#F6BC68"):
    """上面が平らなカットパイ。side=断面の色, top=上面の色"""
    X0, Y0, S, k, h, t0, t1 = 150, 560, 650, .64, 185, -9, 47

    def P(r, t, z=0):
        t = math.radians(t)
        return X0+S*r*math.cos(t), Y0-S*r*math.sin(t)*k+z

    def poly(p):
        return "M" + "L".join(f"{x:.1f} {y:.1f}" for x, y in p) + "Z"

    def lerp(a, b, u):
        return a[0]+(b[0]-a[0])*u, a[1]+(b[1]-a[1])*u
    e = st(16)
    arc = list(range(t0, 31, 3))
    A, B, C, D = P(0, 0), P(1, t0), P(.9, t0, h), P(0, 0, h)
    b1, b2 = lerp(A, D, .78), lerp(B, C, .78)
    m1, m2 = lerp(A, D, .2), lerp(B, C, .2)
    o = [f'<path d="{poly([P(1, t) for t in arc]+[P(.9, t, h) for t in reversed(arc)])}" fill="#DB9440" {e}/>']
    o.append(f'<path d="{poly([A]+[P(1, t) for t in range(t0, t1+1, 2)])}" fill="{top}" {e}/>')
    p, q, c = P(.2, 38), P(.8, 42), P(.5, 41)
    o.append(f'<path d="M{p[0]:.0f} {p[1]+8:.0f} L{q[0]:.0f} {q[1]+14:.0f}" stroke="{hi}" stroke-width="20" stroke-linecap="round"/>')
    o.append(f'<path d="{poly([A, B, C, D])}" fill="{side}"/><path d="{poly([A, B, m2, m1])}" fill="{top}"/>')
    x, y = lerp(m1, m2, .1), lerp(m1, m2, .62)
    o.append(f'<path d="M{x[0]:.0f} {x[1]+34:.0f} L{y[0]:.0f} {y[1]+34:.0f}" stroke="{hi}" stroke-width="15" stroke-linecap="round" opacity=".7"/>')
    o.append(f'<path d="{poly([lerp(A, B, .86), B, C, D, b1, lerp(b1, b2, .84)])}" fill="{crust}" {e}/><path d="{poly([A, B, C, D])}" fill="none" {e}/>')
    rim = [P(1, t0+(t1-t0)*i/6) for i in range(7)]
    for x, y in reversed(rim):
        o.append(f'<ellipse cx="{x:.1f}" cy="{y:.1f}" rx="66" ry="54" fill="#EDA84F" {e}/>')
    o.append('<path d="M' + "L".join(f"{x:.1f} {y:.1f}" for x, y in rim) + '" fill="none" stroke="#EDA84F" stroke-width="74" stroke-linejoin="round" stroke-linecap="round"/>')
    o += [f'<ellipse cx="{x+4:.1f}" cy="{y-10:.1f}" rx="32" ry="19" fill="#FBD08A"/>' for x, y in rim]
    o.append(deco(P))
    return '<g transform="translate(512 512) scale(1.08) translate(-508 -486)">' + "".join(o) + '</g>'


def s_lemon():
    def deco(P):
        """こんがり焼いたメレンゲを一面に"""
        ps = [P(r, t) for r, ts in [(.2, [20]), (.42, [4, 34]), (.64, [0, 20, 39]), (.84, [-2, 13, 27, 41])] for t in ts]
        o = ""
        for x, y in sorted(ps, key=lambda p: p[1]):
            y -= 14
            o += (f'<path d="M{x-74:.0f} {y+18:.0f} Q{x-70:.0f} {y-44:.0f} {x-22:.0f} {y-52:.0f} Q{x-6:.0f} {y-88:.0f} {x+22:.0f} {y-92:.0f} Q{x+18:.0f} {y-66:.0f} {x+36:.0f} {y-46:.0f} Q{x+76:.0f} {y-36:.0f} {x+74:.0f} {y+18:.0f} Q{x:.0f} {y+62:.0f} {x-74:.0f} {y+18:.0f}Z" fill="#FFF8EC" {st(13)}/>'
                  f'<path d="M{x-8:.0f} {y-56:.0f} Q{x+2:.0f} {y-78:.0f} {x+18:.0f} {y-84:.0f} Q{x+14:.0f} {y-64:.0f} {x+26:.0f} {y-48:.0f} Q{x+8:.0f} {y-36:.0f} {x-8:.0f} {y-56:.0f}Z" fill="#E0A052"/>'
                  f'<path d="M{x-40:.0f} {y+8:.0f} Q{x:.0f} {y+30:.0f} {x+40:.0f} {y+6:.0f}" fill="none" stroke="#EBCFAF" stroke-width="10" stroke-linecap="round"/>')
        return o
    return slice_plain("#FFD23F", "#FFE680", "#FFF3B8", deco)

SHRINK = .08         # 奥の縮み具合

ANCHOR = (528, 690)  # カットパイの中心（左右はふちの張り出しを含む見た目の中心、上下は底面の中心）


def icon(BW, BH, DX, DY, pies, sheet, zoom=1.0, shift=(0, 0), T=40, a=24, android=False):
    """BW/BH=ケースの幅/高さ, DX/DY=奥行きの向きと長さ
    pies=[(関数, 横位置0〜1, 奥行き0〜1, 倍率)] 0.5が中央。奥から順に並べる
    sheet=敷き紙の余白の割合。床と同じ中心に置く"""
    VX, VY = DX/SHRINK, -DY/SHRINK

    def P(u, v, z=0):  # u, v は 0〜1
        x, y, k = u*BW*.988, u*BW*.1 - z, SHRINK*v
        return x+(VX-x)*k, y+(VY-y)*k
    A, B, C, D = P(0, 0), P(1, 0), P(1, 1), P(0, 1)
    A2, B2, C2 = P(0, 0, -T), P(1, 0, -T), P(1, 1, -T)
    At, Bt, Ct, Dt = P(0, 0, BH), P(1, 0, BH), P(1, 1, BH), P(0, 1, BH)
    pts = [A, B, C, D, A2, B2, C2, At, Bt, Ct, Dt]
    x0, x1 = min(p[0] for p in pts), max(p[0] for p in pts)
    y0, y1 = min(p[1] for p in pts), max(p[1] for p in pts)
    side = max(x1-x0, y1-y0)*zoom
    vx, vy = (x0+x1)/2-side/2+shift[0], (y0+y1)/2-side/2+shift[1]  # ケース全体を画像の中央に
    o = [f'<rect x="{vx-9}" y="{vy-9}" width="{side+18}" height="{side+18}" fill="#8ED1C6"/>']
    if android:  # 背景は別レイヤー。108dp 全体（見える範囲72dpの1.5倍）を描く
        o = []
        vx, vy, side = vx-side*.25, vy-side*.25, side*1.5
    # 机に落ちる影
    sh = [(x+26, y+20) for x, y in (A2, B2, C2, P(0, 1, -T))]
    o.append(f'<path d="{poly(*sh)}" fill="#3F8796" opacity=".35" stroke="#3F8796" stroke-width="14" stroke-linejoin="round"/>')
    # 木の板
    o.append(f'<path d="{poly(A, B, B2, A2)}" fill="#C97F4E" {st(13)}/><path d="{poly(B, C, C2, B2)}" fill="#A9643A" {st(13)}/><path d="{poly(A, B, C, D)}" fill="#EDBD80" {st(13)}/>')
    # 奥・左・上の面（パイより後ろ）
    o.append(f'<path d="{poly(D, C, Ct, Dt)}" fill="#E4F6F3" opacity=".6"/><path d="{poly(A, D, Dt, At)}" fill="#3F8796" opacity=".16"/><path d="{poly(At, Bt, Ct, Dt)}" fill="#fff" opacity=".32"/>')
    o.append('<g opacity=".75">' + edge(line(Dt, D, C), a*.6, a*.26) + edge(line(A, D), a*.6, a*.26) + '</g>')
    g = [(.18, .42), (.5, .57)]
    o.append('<g fill="#fff" opacity=".5">' + "".join(f'<path d="{poly(P(p, .03, BH), P(q, .03, BH), P(q+.1, .97, BH), P(p+.1, .97, BH))}"/>' for p, q in g) + '</g>')
    # 敷き紙
    m, n = sheet
    o.append(f'<path d="{poly(P(m, n), P(1-m, n), P(1-m, 1-n), P(m, 1-n))}" fill="#fff" stroke="#C98F56" stroke-width="6" stroke-linejoin="round"/>')
    for fn, u, v, s in pies:
        x, y = P(u, v)
        shadow = '<ellipse cx="490" cy="800" rx="365" ry="60" fill="#8A3B2A" opacity=".18"/>' if fn is s_lemon else ""
        o.append(f'<g transform="translate({x-ANCHOR[0]*s:.1f} {y-ANCHOR[1]*s:.1f}) scale({s})">{shadow}{fn()}</g>')
    # 右の面と手前のふち
    o.append(f'<path d="{poly(B, C, Ct, Bt)}" fill="#5E9CA8" opacity=".3"/>')
    o.append(edge(line(Dt, At, Bt, Ct)+"Z", a, a*.42) + edge(line(Ct, C), a, a*.42) + edge(line(At, A2), a, a*.42) + edge(line(Bt, B2), a, a*.42))
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="{vx:.1f} {vy:.1f} {side:.1f} {side:.1f}" width="1024" height="1024">' + "".join(o) + '</svg>')

G2 = (800, 520, 140, 400, [(s_blueberry, .49, .74, .415), (pie_slice, .265, .28, .415), (s_lemon, .715, .28, .415)], (.045, .055))


def layer_svg(body, bg=""):
    return ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="-256 -256 1536 1536" width="1536" height="1536">'
            + bg + body + '</svg>')


def mono_pie():
    """テーマアイコン用。白=塗る, 黒=抜く（後で明るさを透明度に変換する）"""
    p = pie_slice()
    for c in ("#F6BC68", "#EDA84F", "#DB9440", "#FFDFA3", "#FBD08A", "#D7263D", "#7DB84B", "#4E7D34", "#FFF8EC", "#EBCFAF"):
        p = p.replace(c, "#ffffff")
    for c in (LINE, "#A3142B", "#8A3B2A"):
        p = p.replace(c, "#000000")
    return f'<g transform="translate(512 512) scale(.86) translate(-525 -528)">{p}</g>'


if __name__ == "__main__":
    here = os.path.dirname(os.path.abspath(__file__))
    files = {
        # iOS（余白は少なめ）
        "ios.svg": icon(*G2, 1.06),
        # Android アダプティブアイコン（丸く切り抜かれても欠けないよう余白を広げる）
        "android_foreground.svg": icon(*G2, 1.27, android=True),
        "android_background.svg": '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 1024 1024" width="1024" height="1024"><rect x="-9" y="-9" width="1042" height="1042" fill="#8ED1C6"/></svg>',
        # Android 13 以降のテーマアイコン（チェリーパイ1個の単色）
        "android_monochrome.svg": layer_svg(mono_pie(), '<rect x="-256" y="-256" width="1536" height="1536" fill="#000000"/>'),
    }
    for name, svg in files.items():
        with open(os.path.join(here, name), "w") as f:
            f.write(svg)
