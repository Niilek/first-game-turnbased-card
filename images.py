import os
from collections import deque
from PIL import Image

BASE_PROJECT = r"C:\Users\Wille (admin)\Desktop\Projekt Intellij\first-game-turnbased-card"
RES_IMAGES = os.path.join(BASE_PROJECT, r"src\main\resources\images")

FORCE_OVERWRITE = False  # Ändra tillbaka till False efter att du skrivit över de gamla bilderna

RAW_FULL = os.path.join(BASE_PROJECT, "raw_full")
RAW_CUT = os.path.join(BASE_PROJECT, "raw_cut")

# (Källmapp i projektet, Målmapp i Maven, Läge, Målhöjd, Mål-bredd)
JOBS = [
    (os.path.join(RAW_FULL, "raw_backgrounds"), os.path.join(RES_IMAGES, "backgrounds"), "BG_JPG", 1440, 2560),
    (os.path.join(RAW_FULL, "raw_overlays"), os.path.join(RES_IMAGES, "overlays"), "OVERLAY_PNG", 1440, 2560),
    (os.path.join(RAW_FULL, "raw_cards"), os.path.join(RES_IMAGES, "cards"), "KEEP_RATIO_PNG", 512, None),
    (os.path.join(RAW_FULL, "raw_vfx"), os.path.join(RES_IMAGES, "vfx"), "VFX_SOFT_BLACK", 360, None),
    (os.path.join(RAW_FULL, "raw_icons"), os.path.join(RES_IMAGES, "icons"), "ICON_SQUARE", 128, 128),
    (os.path.join(RAW_FULL, "raw_portraits"), os.path.join(RES_IMAGES, "portraits"), "BG_JPG", 1024, 768),
    (os.path.join(RAW_CUT, "raw_enemies"), os.path.join(RES_IMAGES, "enemies"), "SPRITE_CUTOUT", 1024, None),
    (os.path.join(RAW_CUT, "raw_hero"), os.path.join(RES_IMAGES, "hero"), "SPRITE_CUTOUT", 1024, None),
    (os.path.join(RAW_CUT, "raw_props"), os.path.join(RES_IMAGES, "props"), "SPRITE_CUTOUT", 1024, None),
]

def color_distance(c1, c2):
    return max(abs(c1[0] - c2[0]), abs(c1[1] - c2[1]), abs(c1[2] - c2[2]))

def has_transparency(img):
    rgba = img.convert("RGBA")
    return rgba.getextrema()[3][0] < 255

def clean_white_frame_overlay(img):
    img = img.convert("RGBA")
    w, h = img.size
    pixels = img.load()
    target_bg = (255, 255, 255)
    visited, queue = set(), deque()

    # 1. Starta flood-fill från mitten av bilden (och längs kanter där det är vitt)
    cx, cy = w // 2, h // 2
    if color_distance(pixels[cx, cy][:3], target_bg) <= 65:
        queue.append((cx, cy))
        visited.add((cx, cy))

    for x in range(w):
        for y in [0, h - 1]:
            if (x, y) not in visited and color_distance(pixels[x, y][:3], target_bg) <= 55:
                queue.append((x, y))
                visited.add((x, y))
    for y in range(h):
        for x in [0, w - 1]:
            if (x, y) not in visited and color_distance(pixels[x, y][:3], target_bg) <= 55:
                queue.append((x, y))
                visited.add((x, y))

    while queue:
        x, y = queue.popleft()
        r, g, b, a = pixels[x, y]
        if color_distance((r, g, b), target_bg) <= 65:
            pixels[x, y] = (0, 0, 0, 0)
            for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny))

    # 2. Ta bort instängda vita hål (inuti lampgaller, kedjor & grenar)
    for y in range(h):
        for x in range(w):
            r, g, b, a = pixels[x, y]
            if a > 0 and min(r, g, b) >= 215 and (max(r, g, b) - min(r, g, b)) <= 35:
                pixels[x, y] = (0, 0, 0, 0)

    # 3. 2-pass defringe längs kanterna så ingen vit halo syns mot mörk bakgrund
    for _ in range(2):
        updates = []
        for y in range(1, h - 1):
            for x in range(1, w - 1):
                r, g, b, a = pixels[x, y]
                if a == 0:
                    continue
                if (pixels[x - 1, y][3] == 0 or pixels[x + 1, y][3] == 0 or
                    pixels[x, y - 1][3] == 0 or pixels[x, y + 1][3] == 0):
                    lum = (r + g + b) // 3
                    if lum > 145:
                        updates.append((x, y, (0, 0, 0, 0)))
                    elif lum > 75:
                        updates.append((x, y, (int(r * 0.35), int(g * 0.35), int(b * 0.35), int(a * 0.55))))
        for x, y, rgba in updates:
            pixels[x, y] = rgba

    return img

def remove_black_bg_soft(img, cutoff=12, soft_max=48):
    img = img.convert("RGBA")
    w, h = img.size
    pixels = img.load()
    for y in range(h):
        for x in range(w):
            r, g, b, _ = pixels[x, y]
            lum = max(r, g, b)
            if lum <= cutoff:
                pixels[x, y] = (0, 0, 0, 0)
            elif lum < soft_max:
                alpha = int(((lum - cutoff) / (soft_max - cutoff)) * 255)
                scale = 255.0 / max(alpha, 1)
                pixels[x, y] = (
                    min(255, int(r * scale)),
                    min(255, int(g * scale)),
                    min(255, int(b * scale)),
                    alpha,
                )
    return img

def remove_black_icon_bg(img, tol=45):
    img = img.convert("RGBA")
    w, h = img.size
    pixels = img.load()
    visited, queue = set(), deque()
    for corner in [(0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)]:
        queue.append(corner)
        visited.add(corner)
    while queue:
        x, y = queue.popleft()
        r, g, b, _ = pixels[x, y]
        if max(r, g, b) <= tol:
            pixels[x, y] = (0, 0, 0, 0)
            for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny))
    return img

def process_job(input_dir, output_dir, mode, target_h, target_w):
    os.makedirs(input_dir, exist_ok=True)
    os.makedirs(output_dir, exist_ok=True)
    count = 0
    skipped = 0

    for filename in os.listdir(input_dir):
        if not filename.lower().endswith((".png", ".jpg", ".jpeg", ".webp", ".avif")):
            continue

        in_file = os.path.join(input_dir, filename)
        base_name = os.path.splitext(filename)[0]

        ext = ".jpg" if mode == "BG_JPG" else ".png"
        out_file = os.path.join(output_dir, base_name + ext)

        if not FORCE_OVERWRITE and os.path.exists(out_file):
            skipped += 1
            continue

        img = Image.open(in_file)

        if mode == "BG_JPG":
            final_img = img.convert("RGB").resize((target_w, target_h), Image.Resampling.LANCZOS)
            final_img.save(out_file, "JPEG", quality=92, optimize=True)

        elif mode == "OVERLAY_PNG":
            img = clean_white_frame_overlay(img)
            img = img.resize((target_w, target_h), Image.Resampling.LANCZOS)
            img.save(out_file, "PNG", optimize=True)

        elif mode == "SPRITE_CUTOUT":
            if not has_transparency(img):
                print(f"[VARNING - {mode}] Saknar transparens (glömd i chaiNNer?): {filename}")
            img = img.convert("RGBA")
            if img.getbbox():
                img = img.crop(img.getbbox())
            new_w = int(img.width * (target_h / img.height))
            img.resize((new_w, target_h), Image.Resampling.LANCZOS).save(out_file, "PNG", optimize=True)

        elif mode == "VFX_SOFT_BLACK":
            cleaned = img.convert("RGBA") if has_transparency(img) else remove_black_bg_soft(img)
            if cleaned.getbbox():
                cleaned = cleaned.crop(cleaned.getbbox())
            padded = Image.new("RGBA", (cleaned.width + 16, cleaned.height + 16), (0, 0, 0, 0))
            padded.paste(cleaned, (8, 8))
            padded.thumbnail((target_h, target_h), Image.Resampling.LANCZOS)
            padded.save(out_file, "PNG", optimize=True)

        elif mode == "ICON_SQUARE":
            img = img.convert("RGBA") if has_transparency(img) else remove_black_icon_bg(img)
            if img.getbbox():
                img = img.crop(img.getbbox())
            padded_size = int(max(img.width, img.height) * 1.12)
            square = Image.new("RGBA", (padded_size, padded_size), (0, 0, 0, 0))
            square.paste(img, ((padded_size - img.width) // 2, (padded_size - img.height) // 2))
            square.resize((target_w, target_h), Image.Resampling.LANCZOS).save(out_file, "PNG", optimize=True)

        elif mode == "KEEP_RATIO_PNG":
            new_w = int(img.width * (target_h / img.height))
            img.convert("RGBA").resize((new_w, target_h), Image.Resampling.LANCZOS).save(out_file, "PNG", optimize=True)

        print(f"[{mode}] NY BILD SPARAD: {out_file}")
        count += 1

    print(f"[{mode}] Klart: {count} nya sparade ({skipped} befintliga hoppades över)")

if __name__ == "__main__":
    for job in JOBS:
        process_job(*job)
    print("\nAlla nya bilder är klara och inlagda i projektet!")
