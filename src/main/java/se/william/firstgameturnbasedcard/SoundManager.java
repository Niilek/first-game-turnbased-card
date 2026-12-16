package se.william.firstgameturnbasedcard;

import javafx.scene.media.AudioClip;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.net.URL;

public class SoundManager {

    public enum SoundEffect {
        ATTACK("attack.wav", 220, 90),
        BLOCK("block.wav", 440, 110),
        POISON("poison.wav", 680, 140),
        DODGE("dodge.wav", 880, 80),
        HIT_TAKEN("hit.wav", 130, 140),
        VICTORY("victory.wav", 580, 220);

        private final String fileName;
        private final double fallbackFreq;
        private final int fallbackMs;

        SoundEffect(String fileName, double fallbackFreq, int fallbackMs) {
            this.fileName = fileName;
            this.fallbackFreq = fallbackFreq;
            this.fallbackMs = fallbackMs;
        }
    }

    public static void play(SoundEffect effect) {
        try {
            URL resource = SoundManager.class.getResource("/sounds/" + effect.fileName);
            if (resource != null) {
                AudioClip clip = new AudioClip(resource.toExternalForm());
                clip.setVolume(0.65);
                clip.play();
                return;
            }
        } catch (Exception ignored) {
        }
        // Fallback: spelar en kort syntetisk ton om .wav-filen inte finns ännu
        playSynthTone(effect.fallbackFreq, effect.fallbackMs);
    }

    private static void playSynthTone(double hz, int durationMs) {
        new Thread(() -> {
            try {
                float sampleRate = 22050f;
                byte[] buf = new byte[(int) (sampleRate * durationMs / 1000)];
                for (int i = 0; i < buf.length; i++) {
                    double angle = 2.0 * Math.PI * i * hz / sampleRate;
                    double fade = 1.0 - ((double) i / buf.length);
                    buf[i] = (byte) (Math.sin(angle) * 60 * fade);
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
