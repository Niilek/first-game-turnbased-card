package se.william.firstgameturnbasedcard;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.net.URL;
import java.util.*;

public class SoundManager {


    private static long lastHoverPlayMs = 0L;
    private static final Map<SoundEffect, AudioClip> CLIP_CACHE = new EnumMap<>(SoundEffect.class);
    private static final Random RAND = new Random();
    private static boolean muted = false;

    // Separata volymer för musik och ljudeffekter (musiken något höjd)
    private static double musicVolume = 0.45;
    private static double sfxVolume = 0.50;

    private static MediaPlayer bgmPlayer;
    private static MediaPlayer ambientPlayer;
    private static String currentBgmFile = "";
    private static final List<String> currentActTracks = new ArrayList<>();
    private static int currentTrackIndex = 0;
    private static final Random trackRandom = new Random();

    public enum SoundEffect {
        CARD_HOVER("card_hover.wav", 1150, 20, true),
        CARD_PICK("card_pick.wav", 640, 65, true),
        CARD_FAN("card_fan.wav", 500, 180, false),
        ATTACK("attack.wav", 220, 90, true),
        SHIELD_BASH("attack.wav", 150, 160, false),
        BLOCK("block.wav", 440, 110, true),
        POISON("poison.wav", 680, 140, true),
        DODGE("dodge.wav", 880, 80, true),
        HEAL("heal.wav", 520, 150, false),
        ENERGY("energy.wav", 740, 100, true),
        COIN("coin.wav", 980, 75, true),
        HIT_TAKEN("hit.wav", 130, 140, true),
        VICTORY("victory.wav", 580, 260, false),
        SHOP_OPEN("shop.wav", 440, 180, false),
        REST_CAMPFIRE("rest.wav", 330, 220, false),
        // Environment
        THUNDER("rainthunder.wav", 95, 450, true);

        private final String fileName;
        private final double fallbackFreq;
        private final int fallbackMs;
        private final boolean varyPitch;

        SoundEffect(String fileName, double fallbackFreq, int fallbackMs, boolean varyPitch) {
            this.fileName = fileName;
            this.fallbackFreq = fallbackFreq;
            this.fallbackMs = fallbackMs;
            this.varyPitch = varyPitch;
        }
    }

    public static void play(SoundEffect effect) {
        if (muted || sfxVolume <= 0.0) return;
        if (effect == SoundEffect.CARD_HOVER) {
            long now = System.currentTimeMillis();
            if (now - lastHoverPlayMs < 35L) {
                return;
            }
            lastHoverPlayMs = now;
        }
        // Långa miljöljud (som thunder.wav på 32s) spelas via MediaPlayer istället för AudioClip
        if (effect == SoundEffect.THUNDER) {
            playLongAmbientEffect(effect.fileName, 0.55);
            return;
        }
        if (effect == SoundEffect.SHOP_OPEN) {
            playBgm("shop.wav");
            return;
        }
        if (effect == SoundEffect.REST_CAMPFIRE) {
            playBgm("rest.wav");
            return;
        }


        try {
            AudioClip clip = CLIP_CACHE.computeIfAbsent(effect, SoundManager::loadClip);
            if (clip != null) {
                double rate = effect.varyPitch ? (0.90 + RAND.nextDouble() * 0.20) : 1.0;
                double baseVol = 1.0;

                if (effect == SoundEffect.CARD_HOVER) {
                    rate = 1.08 + RAND.nextDouble() * 0.14;
                    baseVol = 0.14;
                } else if (effect == SoundEffect.SHIELD_BASH) {
                    rate = 0.72;
                }

                clip.setRate(rate);
                clip.setVolume(baseVol * sfxVolume);
                clip.play();
                return;
            }
        } catch (Exception ignored) {
        }

        double pitchMult = effect.varyPitch ? (0.93 + RAND.nextDouble() * 0.14) : 1.0;
        playSynthTone(effect.fallbackFreq * pitchMult, effect.fallbackMs);
    }

    private static void playLongAmbientEffect(String fileName, double volumeScale) {
        try {
            URL resource = SoundManager.class.getResource("/sounds/" + fileName);
            if (resource == null) return;

            if (ambientPlayer != null) {
                ambientPlayer.stop();
                ambientPlayer.dispose();
            }

            Media media = new Media(resource.toExternalForm());
            ambientPlayer = new MediaPlayer(media);
            ambientPlayer.setVolume(volumeScale * sfxVolume);
            ambientPlayer.setMute(muted);
            ambientPlayer.setOnEndOfMedia(() -> {
                ambientPlayer.dispose();
                ambientPlayer = null;
            });
            ambientPlayer.play();
        } catch (Exception ignored) {
        }
    }

    private static AudioClip loadClip(SoundEffect effect) {
        URL resource = SoundManager.class.getResource("/sounds/" + effect.fileName);
        return resource != null ? new AudioClip(resource.toExternalForm()) : null;
    }

    public static void setMuted(boolean isMuted) {
        muted = isMuted;
        if (bgmPlayer != null) {
            bgmPlayer.setMute(isMuted);
        }
        if (ambientPlayer != null) {
            ambientPlayer.setMute(isMuted);
        }
    }

    public static boolean isMuted() {
        return muted;
    }

    public static void setMusicVolume(double volume) {
        musicVolume = Math.max(0.0, Math.min(1.0, volume));
        if (bgmPlayer != null) {
            bgmPlayer.setVolume(0.35 * musicVolume);
        }
    }

    public static double getMusicVolume() {
        return musicVolume;
    }

    public static void setSfxVolume(double volume) {
        sfxVolume = Math.max(0.0, Math.min(1.0, volume));
        if (ambientPlayer != null) {
            ambientPlayer.setVolume(0.55 * sfxVolume);
        }
    }

    public static double getSfxVolume() {
        return sfxVolume;
    }

    public static void setMasterVolume(double volume) {
        setMusicVolume(volume);
        setSfxVolume(volume);
    }

    private static void playSynthTone(double hz, int durationMs) {
        new Thread(() -> {
            try {
                float sampleRate = 22050f;
                byte[] buf = new byte[(int) (sampleRate * durationMs / 1000)];
                int amp = (int) (55 * sfxVolume);
                for (int i = 0; i < buf.length; i++) {
                    double angle = 2.0 * Math.PI * i * hz / sampleRate;
                    double fade = 1.0 - ((double) i / buf.length);
                    buf[i] = (byte) (Math.sin(angle) * amp * fade);
                }
                AudioFormat af = new AudioFormat(sampleRate, 8, 1, true, false);
                try (SourceDataLine sdl = AudioSystem.getSourceDataLine(af)) {
                    sdl.open(af);
                    sdl.start();
                    sdl.write(buf, 0, buf.length);
                    sdl.drain();
                }
            } catch (Exception ignored) {
            }
        }).start();
    }

    private static void addTrackIfExists(List<String> pool, String baseName) {
        for (String ext : new String[]{".mp3", ".wav"}) {
            if (SoundManager.class.getResource("/sounds/" + baseName + ext) != null) {
                pool.add(baseName + ext); // <-- Bara filnamnet, t.ex. "bgm_act1.mp3"
                return;
            }
        }
    }

    private static List<String> buildTrackPool(String baseName) {
        List<String> pool = new ArrayList<>();
        addTrackIfExists(pool, baseName);
        addTrackIfExists(pool, baseName + "_alt");
        for (int i = 2; i <= 5; i++) {
            addTrackIfExists(pool, baseName + "_alt" + i);
        }
        return pool;
    }

    public static void playActMusic(int act, boolean isBoss, boolean isElite) {
        String baseName;
        if (isBoss) {
            baseName = "bgm_act" + act + "_boss";
        } else if (isElite) {
            baseName = "bgm_act" + act + "_elite";
        } else {
            baseName = "bgm_act" + act;
        }

        List<String> pool = buildTrackPool(baseName);

        // Om elite- eller boss-spår saknas, fall tillbaka på vanliga akt-musiken
        if (pool.isEmpty() && (isBoss || isElite)) {
            pool = buildTrackPool("bgm_act" + act);
        }

        if (pool.isEmpty()) return;

        currentActTracks.clear();
        currentActTracks.addAll(pool);
        currentTrackIndex = trackRandom.nextInt(currentActTracks.size());
        playBgm(currentActTracks.get(currentTrackIndex));
    }

    public static void cycleNextTrack() {
        if (currentActTracks.size() <= 1) return;
        currentTrackIndex = (currentTrackIndex + 1) % currentActTracks.size();
        playBgm(currentActTracks.get(currentTrackIndex));
    }
    public static List<String> getCurrentActTracks() {
        return new ArrayList<>(currentActTracks);
    }

    public static int getCurrentTrackIndex() {
        return currentTrackIndex;
    }

    public static void playTrackByIndex(int index) {
        if (index < 0 || index >= currentActTracks.size()) return;
        currentTrackIndex = index;
        playBgm(currentActTracks.get(currentTrackIndex));
    }

    // Gör filnamnet snyggt att visa i menyn, t.ex. "bgm_act1_alt.mp3" -> "Act 1 (Alt)"
    public static String formatTrackName(String fileName) {
        String name = fileName.replace(".mp3", "").replace(".wav", "");
        name = name.replace("bgm_", "").replace("_", " ");
        // Gör första bokstaven stor
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }

    public static int getCurrentTrackCount() {
        return currentActTracks.size();
    }

    public static void stopAmbientEffect() {
        if (ambientPlayer != null) {
            ambientPlayer.stop();
            ambientPlayer.dispose();
            ambientPlayer = null;
        }
    }

    public static synchronized void stopBgm() {
        currentBgmFile = "";
        if (bgmPlayer != null) {
            MediaPlayer oldBgm = bgmPlayer;
            bgmPlayer = null;
            try {
                oldBgm.setVolume(0.0);
                oldBgm.setMute(true);
                oldBgm.pause();
                oldBgm.stop();
                javafx.animation.PauseTransition cleanup = new javafx.animation.PauseTransition(javafx.util.Duration.millis(400));
                cleanup.setOnFinished(_ -> {
                    try {
                        oldBgm.dispose();
                    } catch (Exception ignored) {
                    }
                });
                cleanup.play();
            } catch (Exception ignored) {
            }
        }
    }

    public static synchronized void playBgm(String fileName) {
        stopAmbientEffect();
        if (fileName.equals(currentBgmFile) && bgmPlayer != null
                && bgmPlayer.getStatus() != MediaPlayer.Status.STOPPED
                && bgmPlayer.getStatus() != MediaPlayer.Status.DISPOSED) {
            bgmPlayer.setMute(muted);
            bgmPlayer.setVolume(0.35 * musicVolume);
            if (bgmPlayer.getStatus() != MediaPlayer.Status.PLAYING) {
                bgmPlayer.play();
            }
            return;
        }
        try {
            URL resource = SoundManager.class.getResource("/sounds/" + fileName);
            if (resource == null) {
                System.err.println("Hittar inte musikfilen: /sounds/" + fileName);
                return;
            }

            stopBgm();
            currentBgmFile = fileName;

            Media media = new Media(resource.toExternalForm());
            MediaPlayer newPlayer = new MediaPlayer(media);
            bgmPlayer = newPlayer;
            newPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            newPlayer.setVolume(0.35 * musicVolume);
            newPlayer.setMute(muted);
            newPlayer.setOnReady(() -> {
                if (bgmPlayer == newPlayer && !muted) {
                    newPlayer.play();
                }
            });
            newPlayer.setOnError(() -> System.err.println("MediaPlayer-fel: " + newPlayer.getError()));
            newPlayer.play();
        } catch (Exception e) {
            System.err.println("Musikfel (" + fileName + "): " + e.getMessage());
        }
    }

    public static void playTitleMusic() {
        for (String ext : new String[]{".wav", ".mp3"}) {
            if (SoundManager.class.getResource("/sounds/bgm_title" + ext) != null) {
                playBgm("bgm_title" + ext);
                return;
            }
        }
        playActMusic(1, false);
    }

    public static void playActMusic(int act, boolean isBoss) {
        playActMusic(act, isBoss, false);
    }
}
