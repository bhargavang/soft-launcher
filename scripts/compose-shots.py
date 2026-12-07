"""Puts emulator screenshots side by side for the README: home-both.png and all-screens.png."""
from pathlib import Path
from PIL import Image

SHOTS = Path(__file__).resolve().parent.parent / "docs" / "screenshots"
BG = (235, 231, 225)


def row(names, out, scale=0.5, gap=40, pad=40):
    ims = [Image.open(SHOTS / f"{n}.png").convert("RGB") for n in names]
    ims = [im.resize((int(im.width * scale), int(im.height * scale)), Image.LANCZOS) for im in ims]
    w = sum(im.width for im in ims) + gap * (len(ims) - 1) + pad * 2
    h = max(im.height for im in ims) + pad * 2
    canvas = Image.new("RGB", (w, h), BG)
    x = pad
    for im in ims:
        canvas.paste(im, (x, pad))
        x += im.width + gap
    canvas.save(SHOTS / out, optimize=True)
    print("wrote", out, canvas.size)


row(["home-light", "home-dark"], "home-both.png")
row(["home-light", "home-dark", "page2-dark", "search-dark", "actions-light", "settings-light"], "all-screens.png", scale=0.36)
