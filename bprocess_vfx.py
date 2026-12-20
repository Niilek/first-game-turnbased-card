from pathlib import Path
from PIL import Image

RAW_DIR = Path("raw_vfx")
OUT_DIR = Path("src/main/resources/images/vfx")

MAX_DIM = 360        # Perfekt storlek för JavaFX GPU-cache
BLACK_CUTOFF = 12    # Allt under detta blir 100 % genomskinligt
SOFT_EDGE_MAX = 48   # Mjuk övergång (anti-aliasing) för glöd, runor och gnistor


def remove_black_bg_soft(img: Image.Image) -> Image.Image:
    img = img.convert("RGBA")
    w, h = img.size
    pixels = img.load()

    for y in range(h):
        for x in range(w):
            r, g, b, _ = pixels[x, y]
            lum = max(r, g, b)

            if lum <= BLACK_CUTOFF:
                pixels[x, y] = (0, 0, 0, 0)
            elif lum < SOFT_EDGE_MAX:
                alpha = int(((lum - BLACK_CUTOFF) / (SOFT_EDGE_MAX - BLACK_CUTOFF)) * 255)
                scale = 255.0 / max(alpha, 1)
                nr = min(255, int(r * scale))
                ng = min(255, int(g * scale))
                nb = min(255, int(b * scale))
                pixels[x, y] = (nr, ng, nb, alpha)

    return img


def process_all():
    if not RAW_DIR.exists():
        print("Hittar inte mappen raw_vfx!")
        return

    OUT_DIR.mkdir(parents=True, exist_ok=True)
    count = 0

    for file_path in RAW_DIR.iterdir():
        if file_path.suffix.lower() in {".jpg", ".jpeg", ".png", ".webp"}:
            target_path = OUT_DIR / f"{file_path.stem}.png"

            with Image.open(file_path) as img:
                cleaned = remove_black_bg_soft(img)

                bbox = cleaned.getbbox()
                if bbox:
                    cleaned = cleaned.crop(bbox)

                padded = Image.new("RGBA", (cleaned.width + 16, cleaned.height + 16), (0, 0, 0, 0))
                padded.paste(cleaned, (8, 8))

                padded.thumbnail((MAX_DIM, MAX_DIM), Image.Resampling.LANCZOS)
                padded.save(target_path, "PNG", optimize=True)

            print(f"VFX-sprite klar: {file_path} -> {target_path} ({padded.width}x{padded.height})")
            count += 1

    print(f"\nKlart! {count} VFX-bilder konverterades och sparades i {OUT_DIR}.")


if __name__ == "__main__":
    process_all()
