package se.william.firstgameturnbasedcard;

import javafx.scene.media.AudioClip;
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

    public enum SoundEffect {
        ATTACK("attack.wav", 220, 90, true),
        SHIELD_BASH("shield_bash.wav", 150, 160, true),
        BLOCK("block.wav", 440, 110, true),
        POISON("poison.wav", 680, 140, true),
        DODGE("dodge.wav", 880, 80, true),
        HEAL("heal.wav", 520, 150, false),
        ENERGY("energy.wav", 740, 100, true),
        COIN("coin.wav", 980, 75, true),
        HIT_TAKEN("hit.wav", 130, 140, true),
        VICTORY("victory.wav", 580, 260, false);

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
        if (muted) return;

        try {
            AudioClip clip = CLIP_CACHE.computeIfAbsent(effect, SoundManager::loadClip);
            if (clip != null) {
                double rate = effect.varyPitch ? (0.90 + RAND.nextDouble() * 0.20) : 1.0;
                clip.setRate(rate);
                clip.setVolume(0.65);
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
    }

    public static boolean isMuted() {
        return muted;
    }

    private static void playSynthTone(double hz, int durationMs) {
        new Thread(() -> {
            try {
                float sampleRate = 22050f;
                byte[] buf = new byte[(int) (sampleRate * durationMs / 1000)];
                for (int i = 0; i < buf.length; i++) {
                    double angle = 2.0 * Math.PI * i * hz / sampleRate;
                    double fade = 1.0 - ((double) i / buf.length);
                    buf[i] = (byte) (Math.sin(angle) * 55 * fade);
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
}
