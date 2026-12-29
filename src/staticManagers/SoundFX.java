package staticManagers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

/**
 * Lightweight synthesized 16-bit retro sound effects (no external audio files required).
 */
public class SoundFX {
    private static final float SAMPLE_RATE = 22050f;
    private static final ExecutorService AUDIO_POOL = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SoundFX-Thread");
        t.setDaemon(true);
        return t;
    });
    private static volatile boolean muted = false;

    public static void toggleMute() {
        muted = !muted;
    }

    public static boolean isMuted() {
        return muted;
    }

    public static void playLaser(boolean isPlayer) {
        if (muted) return;
        if (isPlayer) {
            playSweep(880, 260, 75, 0.16, false);
        } else {
            playSweep(520, 180, 85, 0.10, false);
        }
    }

    public static void playExplosion(boolean large) {
        if (muted) return;
        playNoise(large ? 280 : 140, large ? 0.25 : 0.16);
    }

    public static void playPowerup() {
        if (muted) return;
        AUDIO_POOL.submit(() -> {
            writeTone(523, 523, 60, 0.15, true);
            writeTone(659, 659, 60, 0.15, true);
            writeTone(784, 1046, 110, 0.18, true);
        });
    }

    public static void playSpecial() {
        if (muted) return;
        playSweep(300, 1200, 220, 0.20, true);
    }

    public static void playHit() {
        if (muted) return;
        playNoise(70, 0.18);
    }

    private static void playSweep(double startFreq, double endFreq, int ms, double volume, boolean square) {
        AUDIO_POOL.submit(() -> writeTone(startFreq, endFreq, ms, volume, square));
    }

    private static void playNoise(int ms, double volume) {
        AUDIO_POOL.submit(() -> {
            int samples = (int) (SAMPLE_RATE * ms / 1000.0);
            byte[] buf = new byte[samples];
            for (int i = 0; i < samples; i++) {
                double env = 1.0 - ((double) i / samples);
                double val = (Math.random() * 2.0 - 1.0) * env * volume;
                buf[i] = (byte) (val * 127);
            }
            playBuffer(buf);
        });
    }

    private static void writeTone(double startFreq, double endFreq, int ms, double volume, boolean square) {
        int samples = (int) (SAMPLE_RATE * ms / 1000.0);
        byte[] buf = new byte[samples];
        double phase = 0;
        for (int i = 0; i < samples; i++) {
            double t = (double) i / samples;
            double freq = startFreq + (endFreq - startFreq) * t;
            double env = 1.0 - t;
            phase += 2.0 * Math.PI * freq / SAMPLE_RATE;
            double wave = square ? (Math.sin(phase) >= 0 ? 1.0 : -1.0) : Math.sin(phase);
            buf[i] = (byte) (wave * env * volume * 127);
        }
        playBuffer(buf);
    }

    private static void playBuffer(byte[] buf) {
        AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
        try (SourceDataLine line = AudioSystem.getSourceDataLine(fmt)) {
            line.open(fmt, buf.length);
            line.start();
            line.write(buf, 0, buf.length);
            line.drain();
        } catch (Exception ignored) {
            // Audio device unavailable on headless systems
        }
    }
}
