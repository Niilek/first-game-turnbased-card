import glob, os, soundfile as sf

os.makedirs("src/main/resources/sounds", exist_ok=True)
for f in glob.glob("raw_sounds/*.ogg"):
    name = os.path.splitext(os.path.basename(f))[0]
    data, sr = sf.read(f)
    sf.write(f"src/main/resources/sounds/{name}.wav", data, sr, subtype="PCM_16")
    print(f"Konverterade: {name}.wav")
