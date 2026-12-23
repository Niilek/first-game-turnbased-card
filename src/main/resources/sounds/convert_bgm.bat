@echo off
cd /d "%~dp0"
echo Konverterar alla bgm_*.wav till MP3 (192 kbps)...
echo.

for %%f in (bgm_*.wav) do (
    echo Konverterar: %%f
    ffmpeg -y -i "%%f" -codec:a libmp3lame -b:a 192k "%%~nf.mp3"
)

echo.
echo Klar! Tryck valfri tangent for att stanga.
pause