from pathlib import Path
from PIL import Image

BASE_DIR = Path(
    r"C:\Users\Wille (admin)\Desktop\Projekt Intellij\first-game-turnbased-card\src\main\resources\images"
)

FOLDERS = [
    ("backgrounds", 2560),  # (mappnamn, maxbredd)
    ("portraits", 900),
]

JPG_QUALITY = 90
DELETE_ORIGINAL_PNG = False  # Ändra till True när du testat spelet och vill rensa PNG


def convert_folder(folder_name: str, max_size: int) -> int:
    target_dir = BASE_DIR / folder_name
    if not target_dir.exists():
        print(f"Hittar inte mappen: {target_dir}")
        return 0

    count = 0
    for png_path in target_dir.glob("*.png"):
        jpg_path = png_path.with_suffix(".jpg")

        with Image.open(png_path) as img:
            img.thumbnail((max_size, max_size), Image.Resampling.LANCZOS)

            rgb_img = Image.new("RGB", img.size, (14, 17, 28))
            if img.mode in ("RGBA", "LA"):
                rgb_img.paste(img, mask=img.getchannel("A"))
            else:
                rgb_img.paste(img.convert("RGB"))

            rgb_img.save(jpg_path, "JPEG", quality=JPG_QUALITY, optimize=True)

        print(f"[{folder_name}] {png_path.name} -> {jpg_path.name}")
        if DELETE_ORIGINAL_PNG:
            png_path.unlink()
        count += 1

    return count


if __name__ == "__main__":
    total = 0
    for name, max_dim in FOLDERS:
        total += convert_folder(name, max_dim)

    print(f"\nKlart! Totalt {total} bilder konverterades till JPG.")