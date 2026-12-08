"""Génère les visuels de présentation de Par cœur, dans le style des fiches Play Store.

Chaque capture brute (docs/screenshots/raw), obligatoirement une vraie capture de l'app,
est placée dans un cadre de téléphone sur un fond en dégradé, avec un titre et un
sous-titre. La mise en page change d'un visuel à l'autre (champ "layout") :

- top     : texte en haut, téléphone qui déborde en bas
- bottom  : téléphone entier en haut, texte en bas
- tilted  : texte aligné à gauche, téléphone incliné qui déborde en bas à droite
- duo     : texte en haut, deux téléphones décalés ("raw" est alors une liste)

Le script produit aussi une bannière 1280 x 640 pour le haut du README et l'aperçu
social du dépôt GitHub.

Les textes, les couleurs et la liste des captures sont dans screens.json.

Usage (depuis la racine du dépôt) :
    python tool/store_screenshots/generate.py

Dépendance : Pillow (pip install pillow).
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

try:
    from PIL import Image, ImageDraw, ImageFilter, ImageFont
except ImportError:
    sys.exit("Pillow est introuvable. Installez-le avec : pip install pillow")

TOOL_DIR = Path(__file__).resolve().parent
ROOT = TOOL_DIR.parents[1]
FONT_BOLD = TOOL_DIR / "fonts" / "Inter-Bold.otf"
FONT_MEDIUM = TOOL_DIR / "fonts" / "Inter-Medium.otf"

BEZEL_COLOR = (18, 18, 22)
BEZEL_EDGE = (60, 60, 68)
WHITE = (255, 255, 255, 255)
SUBTITLE = (255, 255, 255, 215)


# --------------------------------------------------------------------------- #
# Outils de dessin
# --------------------------------------------------------------------------- #


def hex_to_rgb(value: str) -> tuple[int, int, int]:
    value = value.lstrip("#")
    return tuple(int(value[i : i + 2], 16) for i in (0, 2, 4))  # type: ignore[return-value]


def gradient(size: tuple[int, int], top: str, bottom: str, angle: float = -8) -> Image.Image:
    """Dégradé vertical, légèrement incliné pour éviter un rendu trop plat."""
    width, height = size
    top_rgb, bottom_rgb = hex_to_rgb(top), hex_to_rgb(bottom)
    column = Image.new("RGB", (1, 256))
    for y in range(256):
        t = y / 255
        column.putpixel((0, y), tuple(round(a + (b - a) * t) for a, b in zip(top_rgb, bottom_rgb)))
    big = column.resize((width * 2, height * 2), Image.BICUBIC).rotate(angle, resample=Image.BICUBIC)
    left, upper = (big.width - width) // 2, (big.height - height) // 2
    return big.crop((left, upper, left + width, upper + height))


def rounded_mask(size: tuple[int, int], radius: int) -> Image.Image:
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size[0] - 1, size[1] - 1), radius=radius, fill=255)
    return mask


def font(path: Path, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(str(path), size)


def wrap(draw: ImageDraw.ImageDraw, text: str, fnt: ImageFont.FreeTypeFont, max_width: int) -> list[str]:
    """Découpe sur l'espace simple et équilibre deux lignes (pas de mot isolé).

    Une espace insécable (\\u00a0) dans screens.json garde deux mots ensemble.
    """
    words = text.split(" ")
    lines: list[str] = []
    current = ""
    for word in words:
        candidate = f"{current} {word}".strip()
        if draw.textlength(candidate, font=fnt) <= max_width or not current:
            current = candidate
        else:
            lines.append(current)
            current = word
    if current:
        lines.append(current)
    if len(lines) != 2:
        return lines
    best, best_width = lines, max(draw.textlength(line, font=fnt) for line in lines)
    for cut in range(1, len(words)):
        candidate = [" ".join(words[:cut]), " ".join(words[cut:])]
        width = max(draw.textlength(line, font=fnt) for line in candidate)
        if width <= max_width and width < best_width:
            best, best_width = candidate, width
    return best


def text_block(
    canvas: Image.Image,
    entry: dict,
    accent: tuple[int, int, int],
    top: int,
    box: tuple[int, int],
    scale: float = 1.0,
    align: str = "center",
) -> int:
    """Titre, trait d'accent et sous-titre. box = (gauche, largeur). Renvoie le bas du bloc."""
    draw = ImageDraw.Draw(canvas)
    width = canvas.width
    left, box_width = box
    title_font = font(FONT_BOLD, round(width * 0.074 * scale))
    subtitle_font = font(FONT_MEDIUM, round(width * 0.04 * scale))

    def line_x(line: str, fnt: ImageFont.FreeTypeFont) -> float:
        if align == "left":
            return left
        return left + (box_width - draw.textlength(line, font=fnt)) / 2

    y = top
    for line in wrap(draw, entry["title"], title_font, box_width):
        draw.text((line_x(line, title_font), y), line, font=title_font, fill=WHITE)
        y += round(title_font.size * 1.18)

    bar_width, bar_height = round(width * 0.09), round(width * 0.009)
    bar_y = y + round(width * 0.02)
    bar_x = left if align == "left" else left + (box_width - bar_width) / 2
    draw.rounded_rectangle((bar_x, bar_y, bar_x + bar_width, bar_y + bar_height), radius=4, fill=accent + (255,))

    y = bar_y + round(width * 0.045)
    for line in wrap(draw, entry["subtitle"], subtitle_font, box_width):
        draw.text((line_x(line, subtitle_font), y), line, font=subtitle_font, fill=SUBTITLE)
        y += round(subtitle_font.size * 1.35)
    return y


# --------------------------------------------------------------------------- #
# Téléphone
# --------------------------------------------------------------------------- #


def build_phone(raw_path: Path, screen_width: int) -> Image.Image:
    """Renvoie un téléphone (RGBA) contenant la capture, à la largeur d'écran demandée."""
    shot = Image.open(raw_path).convert("RGB")
    screen_height = round(screen_width * shot.height / shot.width)
    screen = shot.resize((screen_width, screen_height), Image.LANCZOS)

    bezel = max(10, screen_width // 34)
    screen_radius = screen_width // 11
    size = (screen_width + bezel * 2, screen_height + bezel * 2)

    phone = Image.new("RGBA", size, (0, 0, 0, 0))
    phone.paste(Image.new("RGBA", size, BEZEL_COLOR + (255,)), (0, 0), rounded_mask(size, screen_radius + bezel))
    ImageDraw.Draw(phone).rounded_rectangle(
        (0, 0, size[0] - 1, size[1] - 1),
        radius=screen_radius + bezel,
        outline=BEZEL_EDGE + (255,),
        width=max(2, bezel // 5),
    )
    phone.paste(screen, (bezel, bezel), rounded_mask(screen.size, screen_radius))
    return phone


def paste_with_shadow(canvas: Image.Image, item: Image.Image, position: tuple[int, int]) -> None:
    blur = max(12, item.width // 18)
    shadow = Image.new("RGBA", (item.width + blur * 4, item.height + blur * 4), (0, 0, 0, 0))
    shadow.paste((0, 0, 0, 255), (blur * 2, blur * 2), item.getchannel("A").point(lambda a: a * 0.55))
    shadow = shadow.filter(ImageFilter.GaussianBlur(blur))
    canvas.alpha_composite(shadow, (position[0] - blur * 2, position[1] - blur * 2 + blur // 2))
    canvas.alpha_composite(item, position)


# --------------------------------------------------------------------------- #
# Mises en page
# --------------------------------------------------------------------------- #


def layout_top(canvas: Image.Image, entry: dict, raws: list[Path], accent: tuple[int, int, int]) -> None:
    width, height = canvas.size
    margin = round(width * 0.08)
    y = text_block(canvas, entry, accent, round(height * 0.065), (margin, width - margin * 2))
    phone = build_phone(raws[0], round(width * 0.70))
    top = max(round(height * 0.29), y + round(height * 0.03))
    paste_with_shadow(canvas, phone, ((width - phone.width) // 2, top))


def layout_bottom(canvas: Image.Image, entry: dict, raws: list[Path], accent: tuple[int, int, int]) -> None:
    width, height = canvas.size
    margin = round(width * 0.08)
    phone = build_phone(raws[0], round(width * 0.56))
    phone_top = round(height * 0.045)
    paste_with_shadow(canvas, phone, ((width - phone.width) // 2, phone_top))
    text_block(
        canvas, entry, accent, phone_top + phone.height + round(height * 0.035),
        (margin, width - margin * 2), scale=0.86,
    )


def layout_tilted(canvas: Image.Image, entry: dict, raws: list[Path], accent: tuple[int, int, int]) -> None:
    width, height = canvas.size
    margin = round(width * 0.09)
    y = text_block(
        canvas, entry, accent, round(height * 0.075), (margin, round(width * 0.78)), align="left",
    )
    phone = build_phone(raws[0], round(width * 0.68)).rotate(-7, resample=Image.BICUBIC, expand=True)
    top = max(round(height * 0.30), y + round(height * 0.02))
    paste_with_shadow(canvas, phone, (round(width * 0.17), top))


def layout_duo(canvas: Image.Image, entry: dict, raws: list[Path], accent: tuple[int, int, int]) -> None:
    width, height = canvas.size
    margin = round(width * 0.08)
    y = text_block(canvas, entry, accent, round(height * 0.065), (margin, width - margin * 2))
    top = max(round(height * 0.28), y + round(height * 0.03))
    back = build_phone(raws[1], round(width * 0.54))
    front = build_phone(raws[0], round(width * 0.54))
    # Le second téléphone, derrière, est décalé vers le haut et la droite.
    paste_with_shadow(canvas, back, (round(width * 0.42), top))
    paste_with_shadow(canvas, front, (round(width * 0.04), top + round(height * 0.07)))


LAYOUTS = {"top": layout_top, "bottom": layout_bottom, "tilted": layout_tilted, "duo": layout_duo}


def raws_of(entry: dict) -> list[str]:
    raw = entry["raw"]
    return raw if isinstance(raw, list) else [raw]


def render_screen(entry: dict, config: dict, raw_dir: Path) -> Image.Image:
    canvas = gradient(tuple(config["size"]), *config["background"]).convert("RGBA")
    layout = LAYOUTS[entry.get("layout", "top")]
    layout(canvas, entry, [raw_dir / name for name in raws_of(entry)], hex_to_rgb(config["accent"]))
    return canvas.convert("RGB")


def render_banner(banner: dict, config: dict, raw_dir: Path) -> Image.Image:
    width, height = banner["size"]
    canvas = gradient((width, height), *config["background"]).convert("RGBA")
    draw = ImageDraw.Draw(canvas)

    left = round(width * 0.07)
    text_width = round(width * 0.40)
    title_font = font(FONT_BOLD, round(height * 0.16))
    subtitle_font = font(FONT_MEDIUM, round(height * 0.052))
    subtitle_lines = wrap(draw, banner["subtitle"], subtitle_font, text_width)

    logo = None
    logo_path = ROOT / banner["logo"] if banner.get("logo") else None
    if logo_path and logo_path.exists():
        logo = Image.open(logo_path).convert("RGBA")
        logo_height = round(height * 0.20)
        logo = logo.resize((round(logo.width * logo_height / logo.height), logo_height), Image.LANCZOS)

    gap = height * 0.04
    block = (logo.height + gap if logo else 0) + title_font.size * 1.1 + height * 0.05
    block += len(subtitle_lines) * subtitle_font.size * 1.35
    y = (height - block) / 2

    if logo:
        # Pastille claire derrière le logo, qui est sombre et se perdrait sur le fond.
        pad = round(height * 0.025)
        draw.rounded_rectangle(
            (left, y, left + logo.width + pad * 2, y + logo.height + pad * 2),
            radius=round(height * 0.05),
            fill=(255, 247, 245, 255),
        )
        canvas.alpha_composite(logo, (left + pad, round(y) + pad))
        y += logo.height + pad * 2 + gap

    draw.text((left, y), banner["title"], font=title_font, fill=WHITE)
    y += title_font.size * 1.1 + height * 0.02
    accent = hex_to_rgb(config["accent"])
    draw.rounded_rectangle((left + 4, y, left + 4 + width * 0.06, y + height * 0.012), radius=4, fill=accent + (255,))
    y += height * 0.03
    for line in subtitle_lines:
        draw.text((left, y), line, font=subtitle_font, fill=SUBTITLE)
        y += subtitle_font.size * 1.35

    # Trois téléphones en éventail, la première capture de la liste au centre, devant.
    names = banner["screens"][:3]
    phone_width = round(height * 0.38)
    center_x = round(width * 0.76)
    placements = [(1, -0.62, 0.20, 8, 1.0), (2, 0.62, 0.20, -8, 1.0), (0, 0.0, 0.10, 0, 1.08)]
    for index, dx, dy, angle, scale in placements:
        if index >= len(names):
            continue
        phone = build_phone(raw_dir / names[index], round(phone_width * scale))
        rotated = phone.rotate(angle, resample=Image.BICUBIC, expand=True)
        paste_with_shadow(canvas, rotated, (round(center_x + dx * phone_width - rotated.width / 2), round(height * dy)))
    return canvas.convert("RGB")


def main() -> None:
    config = json.loads((TOOL_DIR / "screens.json").read_text(encoding="utf-8"))
    raw_dir = ROOT / config["raw_dir"]
    output_dir = ROOT / config["output_dir"]

    # Aucun visuel n'est généré tant qu'une capture manque : le README ne doit
    # montrer que de vraies captures de l'app.
    needed = [name for entry in config["screens"] for name in raws_of(entry)]
    needed += config.get("banner", {}).get("screens", [])
    missing = sorted({name for name in needed if not (raw_dir / name).exists()})
    if missing:
        listed = "\n".join(f"  - {raw_dir.relative_to(ROOT) / name}" for name in missing)
        sys.exit(f"Captures manquantes, rien n'a été généré :\n{listed}")

    output_dir.mkdir(parents=True, exist_ok=True)
    for entry in config["screens"]:
        target = output_dir / entry["file"]
        print(f"- {target.relative_to(ROOT)}")
        render_screen(entry, config, raw_dir).save(target, optimize=True)

    banner = config.get("banner")
    if banner:
        target = output_dir / banner["file"]
        print(f"- {target.relative_to(ROOT)}")
        render_banner(banner, config, raw_dir).save(target, optimize=True)
    print("Terminé.")


if __name__ == "__main__":
    main()
