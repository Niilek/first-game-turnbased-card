package se.william.firstgameturnbasedcard;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.net.URL;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

public class SoundManager {

    private static final Map<SoundEffect, AudioClip> CLIP_CACHE = new EnumMap<>(SoundEffect.class);
    private static final Random RAND = new Random();
    private static boolean muted = false;
    private static double masterVolume = 0.35; // Behaglig startvolym (35 %)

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
        REST_CAMPFIRE("rest.wav", 330, 220, false);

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
        if (muted || masterVolume <= 0.0) return;

        try {
            AudioClip clip = CLIP_CACHE.computeIfAbsent(effect, SoundManager::loadClip);
            if (clip != null) {
                double rate = effect.varyPitch ? (0.90 + RAND.nextDouble() * 0.20) : 1.0;
                double baseVol = 1.0;

                if (effect == SoundEffect.CARD_HOVER) {
                    rate = 1.08 + RAND.nextDouble() * 0.14; // Mjukt, lätt pappersglid
                    baseVol = 0.14;
                } else if (effect == SoundEffect.SHIELD_BASH) {
                    rate = 0.72; // Tyngre smäll
                }

                clip.setRate(rate);
                clip.setVolume(baseVol * masterVolume);
                clip.play();
                return;
            }
        } catch (Exception ignored) {
        }

        // Fallback: spelar en kort syntetisk ton (också med lätt pitch-variation!)
        double pitchMult = effect.varyPitch ? (0.93 + RAND.nextDouble() * 0.14) : 1.0;
        playSynthTone(effect.fallbackFreq * pitchMult, effect.fallbackMs);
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
    }

    public static boolean isMuted() {
        return muted;
    }

    public static void setMasterVolume(double volume) {
        masterVolume = Math.max(0.0, Math.min(1.0, volume));
        if (bgmPlayer != null) {
            bgmPlayer.setVolume(0.22 * masterVolume);
        }
    }

    public static double getMasterVolume() {
        return masterVolume;
    }

    private static void playSynthTone(double hz, int durationMs) {
        new Thread(() -> {
            try {
                float sampleRate = 22050f;
                byte[] buf = new byte[(int) (sampleRate * durationMs / 1000)];
                int amp = (int) (55 * masterVolume);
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
    private static MediaPlayer bgmPlayer;
    private static String currentBgmFile = "";

    public static void playActMusic(int act) {
        String fileName = switch (act) {
            case 1 -> "bgm_act1.mp3";
            case 2 -> "bgm_act2.mp3";
            case 3 -> "bgm_act3.mp3";
            default -> "bgm_act4.mp3";
        };
        playBgm(fileName);
    }

    public static void playBgm(String fileName) {
        if (fileName.equals(currentBgmFile) && bgmPlayer != null) {
            bgmPlayer.setMute(muted);
            return;
        }
        try {
            URL resource = SoundManager.class.getResource("/sounds/" + fileName);
            if (resource == null) {
                System.err.println("Hittar inte musikfilen: /sounds/" + fileName);
                return;
            }

            if (bgmPlayer != null) {
                bgmPlayer.stop();
                bgmPlayer.dispose();
            }

            currentBgmFile = fileName;
            Media media = new Media(resource.toExternalForm());
            bgmPlayer = new MediaPlayer(media);
            bgmPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            bgmPlayer.setVolume(0.22 * masterVolume);
            bgmPlayer.setMute(muted);
            bgmPlayer.setOnError(() -> System.err.println("MediaPlayer-fel: " + bgmPlayer.getError()));
            bgmPlayer.play();
        } catch (Exception e) {
            System.err.println("Musikfel (" + fileName + "): " + e.getMessage());
        }
    }

    public static void playActMusic(int act, boolean isBoss) {
        String base = switch (act) {
            case 1 -> "bgm_act1";
            case 2 -> "bgm_act2";
            case 3 -> "bgm_act3";
            default -> "bgm_act4";
        };
        String baseName = isBoss ? base + "_boss" : base;
        for (String ext : new String[]{".wav", ".mp3"}) {
            if (SoundManager.class.getResource("/sounds/" + baseName + ext) != null) {
                playBgm(baseName + ext);
                return;
            }
        }
        System.err.println("Hittar ingen musikfil för: " + baseName);
    }



}
