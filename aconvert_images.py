from pathlib import Path
from PIL import Image

RAW_DIR = Path("raw_images")
OUT_DIR = Path("src/main/resources/images")

# Maxstorlek i pixlar (bakgrunder 1920px, kort/karaktärer skalas ner snyggt till max 900px)
MAX_SIZE_DEFAULT = 900
MAX_SIZE_BG = 1920

def convert_all():
    if not RAW_DIR.exists():
        print("Hittar inte mappen raw_images!")
        return

    count = 0
    for file_path in RAW_DIR.rglob("*"):
        if file_path.suffix.lower() in {".jpg", ".jpeg", ".png", ".webp"}:
            # Behåller samma undermappstruktur (t.ex. raw_images/enemies -> resources/images/enemies)
            rel_path = file_path.relative_to(RAW_DIR).with_suffix(".png")
            target_path = OUT_DIR / rel_path
            target_path.parent.mkdir(parents=True, exist_ok=True)

            with Image.open(file_path) as img:
                img = img.convert("RGBA")
                max_dim = MAX_SIZE_BG if "bg" in file_path.stem.lower() or "background" in str(rel_path).lower() else MAX_SIZE_DEFAULT
                img.thumbnail((max_dim, max_dim), Image.Resampling.LANCZOS)
                img.save(target_path, "PNG", optimize=True)

            print(f"Konverterad: {file_path} -> {target_path}")
            count += 1

    print(f"\nKlart! {count} bilder konverterades till riktiga PNG-filer.")

if __name__ == "__main__":
    convert_all()
