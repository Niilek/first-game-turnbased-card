from pathlib import Path
from PIL import Image

RAW_DIR = Path("raw_images")
OUT_DIR = Path("src/main/resources/images")

MAX_SIZE_DEFAULT = 900
MAX_SIZE_BG = 2560
JPG_QUALITY = 90

def has_transparency(img: Image.Image) -> bool:
    if img.mode in ("RGBA", "LA") or (img.mode == "P" and "transparency" in img.info):
        alpha = img.convert("RGBA").getchannel("A")
        return alpha.getextrema()[0] < 255
    return False

def convert_all():
    if not RAW_DIR.exists():
        print("Hittar inte mappen raw_images!")
        return

    count = 0
    for file_path in RAW_DIR.rglob("*"):
        if file_path.suffix.lower() in {".jpg", ".jpeg", ".png", ".webp"}:
            rel_path = file_path.relative_to(RAW_DIR)
            is_bg = any(k in file_path.stem.lower() for k in ("bg", "transition")) or "background" in str(rel_path).lower()
            max_dim = MAX_SIZE_BG if is_bg else MAX_SIZE_DEFAULT

            with Image.open(file_path) as img:
                use_png = not is_bg and has_transparency(img)
                img.thumbnail((max_dim, max_dim), Image.Resampling.LANCZOS)

                if use_png:
                    target_path = (OUT_DIR / rel_path).with_suffix(".png")
                    target_path.parent.mkdir(parents=True, exist_ok=True)
                    img.convert("RGBA").save(target_path, "PNG", optimize=True)
                else:
                    target_path = (OUT_DIR / rel_path).with_suffix(".jpg")
                    target_path.parent.mkdir(parents=True, exist_ok=True)
                    rgb_img = Image.new("RGB", img.size, (14, 17, 28))
                    if img.mode in ("RGBA", "LA"):
                        rgb_img.paste(img, mask=img.getchannel("A"))
                    else:
                        rgb_img.paste(img.convert("RGB"))
                    rgb_img.save(target_path, "JPEG", quality=JPG_QUALITY, optimize=True)

            print(f"Konverterad: {file_path} -> {target_path}")
            count += 1

    print(f"\nKlart! {count} bilder konverterades.")

if __name__ == "__main__":
    convert_all()
