import os
from collections import deque
from PIL import Image

INPUT_DIR = "raw_icons"
OUTPUT_DIR = "src/main/resources/images/icons"
TARGET_SIZE = (128, 128)
TOLERANCE = 45  # Fångar upp JPG-brus runt svart (0-255)

os.makedirs(OUTPUT_DIR, exist_ok=True)

def remove_bg_floodfill(img):
    img = img.convert("RGBA")
    w, h = img.size
    pixels = img.load()
    visited = set()
    queue = deque()

    # Starta från alla fyra hörn
    for corner in [(0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)]:
        queue.append(corner)
        visited.add(corner)

    while queue:
        x, y = queue.popleft()
        r, g, b, a = pixels[x, y]
        if max(r, g, b) <= TOLERANCE:
            pixels[x, y] = (0, 0, 0, 0)
            for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                nx, ny = x + dx, y + dy
                if 0 <= nx < w and 0 <= ny < h and (nx, ny) not in visited:
                    visited.add((nx, ny))
                    queue.append((nx, ny))
    return img

for filename in os.listdir(INPUT_DIR):
    if filename.lower().endswith((".png", ".jpg", ".jpeg", ".webp")):
        in_file = os.path.join(INPUT_DIR, filename)
        out_name = os.path.splitext(filename)[0] + ".png"
        out_file = os.path.join(OUTPUT_DIR, out_name)

        img = Image.open(in_file)
        img = remove_bg_floodfill(img)

        bbox = img.getbbox()
        if bbox:
            img = img.crop(bbox)

        max_side = max(img.width, img.height)
        padded_size = int(max_side * 1.12)
        square = Image.new("RGBA", (padded_size, padded_size), (0, 0, 0, 0))
        square.paste(img, ((padded_size - img.width) // 2, (padded_size - img.height) // 2))

        final_icon = square.resize(TARGET_SIZE, Image.Resampling.LANCZOS)
        final_icon.save(out_file, "PNG")
        print(f"Klar med transparens: {out_file}")
