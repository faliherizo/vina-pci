from pathlib import Path
import cairosvg

BASE = Path(__file__).resolve().parent
SVG_DIR = BASE / "svg"
PNG_DIR = BASE / "png"
PNG_DIR.mkdir(exist_ok=True)

files = sorted(SVG_DIR.glob("*.svg"))
if not files:
    raise SystemExit("Aucun SVG trouvé dans le dossier svg/")

for source in files:
    target = PNG_DIR / (source.stem + ".png")
    # Preserve the source SVG aspect ratio; set width only.
    cairosvg.svg2png(url=str(source), write_to=str(target), output_width=1440)

print(f"{len(files)} maquettes rendues dans {PNG_DIR}")
