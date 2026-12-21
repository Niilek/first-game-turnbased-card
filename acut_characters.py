import os
from collections import deque
from PIL import Image

INPUT_DIR = r"C:\Users\Wille (admin)\Desktop\Projekt Intellij\first-game-turnbased-card\raw_characters"
OUTPUT_DIR = r"C:\Users\Wille (admin)\Desktop\Projekt Intellij\first-game-turnbased-card\src\main\resources\images\characters"
TARGET_HEIGHT = 512
TOLERANCE = 34        # För ytterkanterna
INNER_TOLERANCE = 22  # Fångar instängda grå fickor mellan armar och kropp

os.makedirs(INPUT_DIR, exist_ok=True)
os.makedirs(OUTPUT_DIR, exist_ok=True)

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

for filename in os.listdir(INPUT_DIR):
    if filename.lower().endswith((".png", ".jpg", ".jpeg", ".webp")):
        in_file = os.path.join(INPUT_DIR, filename)
        out_name = os.path.splitext(filename)[0] + ".png"
        out_file = os.path.join(OUTPUT_DIR, out_name)

        img = Image.open(in_file)
        img = remove_bg_clean(img)

        bbox = img.getbbox()
        if bbox:
            img = img.crop(bbox)

        ratio = TARGET_HEIGHT / img.height
        new_width = int(img.width * ratio)
        final_char = img.resize((new_width, TARGET_HEIGHT), Image.Resampling.LANCZOS)

        final_char.save(out_file, "PNG")
        print(f"Helt rensad karaktär sparad: {out_file}")
