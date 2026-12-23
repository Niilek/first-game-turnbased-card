import os
from collections import deque
from PIL import Image

BASE_PROJECT = r"C:\Users\Wille (admin)\Desktop\Projekt Intellij\first-game-turnbased-card"

# Lägg till eller justera mapp-par här om du får fler kategorier framöver
JOBS = [
    (
        os.path.join(BASE_PROJECT, "raw_enemies"),
        os.path.join(BASE_PROJECT, r"src\main\resources\images\enemies"),
        512,  # TARGET_HEIGHT för fiender
    ),
    (
        os.path.join(BASE_PROJECT, "raw_props"),
        os.path.join(BASE_PROJECT, r"src\main\resources\images\props"),
        512,  # TARGET_HEIGHT för props (högupplösta)
    ),
]

TOLERANCE = 34        # För ytterkanterna
INNER_TOLERANCE = 22  # Fångar instängda grå fickor mellan armar och kropp


def color_distance(c1, c2):
    return max(abs(c1[0] - c2[0]), abs(c1[1] - c2[1]), abs(c1[2] - c2[2]))


def is_neutral_grey(r, g, b):
    # Kontrollerar att pixeln saknar färgstick (är ren grå) så vi inte råkar ta bort rustning
    return max(r, g, b) - min(r, g, b) <= 12


def remove_bg_clean(img):
    img = img.convert("RGBA")
    w, h = img.size
    pixels = img.load()
    bg_color = pixels[0, 0][:3]

    visited = set()
    queue = deque()

    for x in range(w):
        for y in [0, h - 1]:
            queue.append((x, y))
            visited.add((x, y))
    for y in range(h):
        for x in [0, w - 1]:
            if (x, y) not in visited:
                queue.append((x, y))
                visited.add((x, y))

    # Steg 1: Floodfill utifrån kanterna
    while queue:
        x, y = queue.popleft()
        r, g, b, a = pixels[x, y]
        if color_distance((r, g, b), bg_color) <= TOLERANCE:
            pixels[x, y] = (0, 0, 0, 0)
            for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny))

    # Steg 2: Rensa instängda fickor med exakt bakgrundsgrå
    for y in range(h):
        for x in range(w):
            r, g, b, a = pixels[x, y]
            if a > 0 and is_neutral_grey(r, g, b) and color_distance((r, g, b), bg_color) <= INNER_TOLERANCE:
                pixels[x, y] = (0, 0, 0, 0)

    return img


def process_folder(input_dir, output_dir, target_height):
    os.makedirs(input_dir, exist_ok=True)
    os.makedirs(output_dir, exist_ok=True)

    count = 0
    for filename in os.listdir(input_dir):
        if filename.lower().endswith((".png", ".jpg", ".jpeg", ".webp")):
            in_file = os.path.join(input_dir, filename)
            out_name = os.path.splitext(filename)[0] + ".png"
            out_file = os.path.join(output_dir, out_name)

            img = Image.open(in_file)
            img = remove_bg_clean(img)

            bbox = img.getbbox()
            if bbox:
                img = img.crop(bbox)

            ratio = target_height / img.height
            new_width = int(img.width * ratio)
            final_img = img.resize((new_width, target_height), Image.Resampling.LANCZOS)

            final_img.save(out_file, "PNG")
            print(f"Sparad: {out_file}")
            count += 1

    if count == 0:
        print(f"Inga bilder hittades i {input_dir}")


if __name__ == "__main__":
    for in_dir, out_dir, height in JOBS:
        process_folder(in_dir, out_dir, height)