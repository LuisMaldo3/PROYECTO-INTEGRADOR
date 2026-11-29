"""Genera la ilustración del login como SVG (para revisar) y como VectorDrawable de Android (claro y oscuro).
Solo usa <path> con relleno, para que la conversión sea exacta."""
import sys

W, H = 320, 240

def rr(x, y, w, h, r):
    r = min(r, w / 2, h / 2)
    return (f"M{x+r},{y} H{x+w-r} A{r},{r} 0 0 1 {x+w},{y+r} V{y+h-r} A{r},{r} 0 0 1 {x+w-r},{y+h} "
            f"H{x+r} A{r},{r} 0 0 1 {x},{y+h-r} V{y+r} A{r},{r} 0 0 1 {x+r},{y} Z")

def circ(cx, cy, r):
    return f"M{cx-r},{cy} A{r},{r} 0 1 0 {cx+r},{cy} A{r},{r} 0 1 0 {cx-r},{cy} Z"

def estrella(cx, cy, R, r):
    import math
    pts = []
    for i in range(10):
        a = -math.pi / 2 + i * math.pi / 5
        rad = R if i % 2 == 0 else r
        pts.append((cx + rad * math.cos(a), cy + rad * math.sin(a)))
    return "M" + " L".join(f"{x:.2f},{y:.2f}" for x, y in pts) + " Z"

def destello(cx, cy, s):
    # destello de 4 puntas
    return (f"M{cx},{cy-s} Q{cx+s*0.18},{cy-s*0.18} {cx+s},{cy} Q{cx+s*0.18},{cy+s*0.18} {cx},{cy+s} "
            f"Q{cx-s*0.18},{cy+s*0.18} {cx-s},{cy} Q{cx-s*0.18},{cy-s*0.18} {cx},{cy-s} Z")

def check(x, y, s, grosor):
    # check como polígono relleno
    return (f"M{x},{y} L{x+s*0.38},{y+s*0.38} L{x+s},{y-s*0.32} L{x+s+grosor*0.7},{y-s*0.32+grosor*0.7} "
            f"L{x+s*0.38},{y+s*0.38+grosor*1.4} L{x-grosor*0.7},{y+grosor*0.7} Z")

def pin(cx, cy, r):
    # gota de ubicación: círculo con punta abajo
    return (f"M{cx},{cy+r*2.05} C{cx-r*0.35},{cy+r*1.55} {cx-r},{cy+r*0.9} {cx-r},{cy} "
            f"A{r},{r} 0 1 1 {cx+r},{cy} C{cx+r},{cy+r*0.9} {cx+r*0.35},{cy+r*1.55} {cx},{cy+r*2.05} Z")

def escena(c):
    s = []
    add = lambda d, col, a=1.0: s.append((d, col, a))
    # Fondo: dos manchas suaves
    add(circ(160, 124, 104), c["halo"])
    add(circ(246, 74, 30), c["halo2"], 0.8)
    # Sombra y tarjeta calendario
    add(rr(88, 64, 150, 150, 18), c["sombra"], 0.10)
    add(rr(84, 56, 150, 150, 18), c["tarjeta"])
    # Cabecera de la tarjeta
    add(f"M84,74 A18,18 0 0 1 102,56 H216 A18,18 0 0 1 234,74 V92 H84 Z", c["azul"])
    # Anillas
    for x in (116, 202):
        add(rr(x - 4, 46, 8, 20, 4), c["anilla"])
    # Línea de texto en la cabecera
    add(rr(100, 70, 54, 7, 3.5), c["textoCab"], 0.9)
    add(rr(198, 70, 20, 7, 3.5), c["textoCab"], 0.55)
    # Rejilla de días 5x3
    cols, filas = 5, 3
    x0, y0, cw, ch, gap = 98, 104, 20, 20, 7
    destacados = {(1, 0): "celeste", (3, 1): "verde", (0, 2): "amarillo", (2, 1): "azul"}
    for j in range(filas):
        for i in range(cols):
            x = x0 + i * (cw + gap); y = y0 + j * (ch + gap)
            clave = destacados.get((i, j))
            add(rr(x, y, cw, ch, 6), c[clave] if clave else c["celda"])
    # Check en el día azul
    add(check(156.5, 141, 9, 2.6), "#FFFFFF")
    # Insignia de trofeo/estrella (izquierda)
    add(circ(70, 92, 23), c["sombra"], 0.08)
    add(circ(66, 88, 22), c["insignia"])
    add(estrella(66, 88, 11, 4.8), c["amarillo"])
    # Pin de ubicación (derecha)
    add(f"M246,180 A12,3.5 0 1 0 270,180 A12,3.5 0 1 0 246,180 Z", c["sombra"], 0.12)
    add(pin(258, 140, 17), c["rojo"])
    add(circ(258, 140, 6.5), "#FFFFFF")
    # Chip flotante abajo a la izquierda
    add(rr(46, 176, 88, 30, 15), c["sombra"], 0.08)
    add(rr(42, 170, 88, 30, 15), c["tarjeta"])
    add(circ(58, 185, 6), c["verde"])
    add(rr(70, 180, 46, 5, 2.5), c["linea"])
    add(rr(70, 189, 30, 4, 2), c["linea"], 0.6)
    # Destellos
    add(destello(256, 40, 8), c["celeste"])
    add(destello(44, 50, 5), c["azul"], 0.6)
    add(destello(286, 204, 5), c["amarillo"])
    add(circ(28, 136, 3), c["celeste"], 0.7)
    add(circ(296, 112, 2.5), c["azul"], 0.5)
    return s

CLARO = dict(halo="#E8F0FD", halo2="#E3F6FD", sombra="#0B2A5B", tarjeta="#FFFFFF", azul="#1557D0", anilla="#0B2A5B",
             textoCab="#FFFFFF", celda="#EEF2F8", celeste="#1AA9DC", verde="#12A150", amarillo="#F5B700",
             insignia="#0B2A5B", rojo="#DC2626", linea="#C9D3E1")
OSCURO = dict(halo="#14284A", halo2="#0F2A3A", sombra="#000000", tarjeta="#18243A", azul="#2F6FE4", anilla="#9AAAC2",
              textoCab="#FFFFFF", celda="#22324D", celeste="#45CDF7", verde="#3FCB93", amarillo="#F5B700",
              insignia="#0B2A5B", rojo="#F05252", linea="#2E3F5C")

def svg(c):
    cuerpo = "\n".join(f'  <path d="{d}" fill="{col}" fill-opacity="{a}"/>' for d, col, a in escena(c))
    return f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W*2}" height="{H*2}">\n{cuerpo}\n</svg>\n'

def vector(c):
    cuerpo = "\n".join(
        f'    <path\n        android:fillColor="{col}"\n' + (f'        android:fillAlpha="{a}"\n' if a != 1.0 else "") +
        f'        android:pathData="{d}" />' for d, col, a in escena(c))
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<!-- Ilustración del acceso de VYNK (generada por tools/ilustracion.py). -->\n'
            f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            f'    android:width="{W}dp"\n    android:height="{H}dp"\n'
            f'    android:viewportWidth="{W}"\n    android:viewportHeight="{H}">\n{cuerpo}\n</vector>\n')

if __name__ == "__main__":
    salida_svg, salida_res = sys.argv[1], sys.argv[2]
    open(f"{salida_svg}/ilustracion_login_claro.svg", "w").write(svg(CLARO))
    open(f"{salida_svg}/ilustracion_login_oscuro.svg", "w").write(svg(OSCURO))
    open(f"{salida_res}/ilustracion_login_claro.xml", "w").write(vector(CLARO))
    open(f"{salida_res}/ilustracion_login_oscuro.xml", "w").write(vector(OSCURO))
    print("ok")
