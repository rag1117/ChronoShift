package chronoshift.sound;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

/**
 * Pure Java sound manager using javax.sound.sampled.
 * Generates all SFX procedurally — no external audio files needed.
 *
 * To replace with real WAV files:
 *   AudioInputStream ais = AudioSystem.getAudioInputStream(
 *       getClass().getResourceAsStream("/sounds/collect.wav"));
 *   Clip clip = AudioSystem.getClip();
 *   clip.open(ais);
 */
public class SoundManager {

    public enum SFX {
        COLLECT,    // orb collected
        POWERUP,    // power-up picked up
        GHOST_SPAWN,// new ghost spawned
        SHIELD_HIT, // shield absorbed a hit
        DEATH,      // player died
        BOOST,      // speed boost activated
        FREEZE      // freeze activated
    }

    private final Map<SFX, byte[]> pcmCache = new EnumMap<>(SFX.class);
    private boolean muted = false;

    private static final int SAMPLE_RATE = 44100;

    public SoundManager() {
        generateAll();
    }

    private void generateAll() {
        pcmCache.put(SFX.COLLECT,     genTone(880, 80,  0.35f, ToneShape.SINE));
        pcmCache.put(SFX.POWERUP,     genChord(new int[]{523, 659, 784}, 200, 0.3f));
        pcmCache.put(SFX.GHOST_SPAWN, genTone(220, 180, 0.4f,  ToneShape.SAWTOOTH));
        pcmCache.put(SFX.SHIELD_HIT,  genTone(440, 120, 0.5f,  ToneShape.SQUARE));
        pcmCache.put(SFX.DEATH,       genDeath());
        pcmCache.put(SFX.BOOST,       genSweep(300, 900, 160, 0.35f));
        pcmCache.put(SFX.FREEZE,      genSweep(700, 200, 160, 0.35f));
    }

    public void play(SFX sfx) {
        if (muted) return;
        byte[] pcm = pcmCache.get(sfx);
        if (pcm == null) return;
        new Thread(() -> {
            try {
                AudioFormat fmt = new AudioFormat(SAMPLE_RATE, 8, 1, true, false);
                AudioInputStream ais = new AudioInputStream(
                    new ByteArrayInputStream(pcm), fmt, pcm.length);
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                clip.start();
                // Auto-close after playback
                clip.addLineListener(e -> {
                    if (e.getType() == LineEvent.Type.STOP) clip.close();
                });
            } catch (LineUnavailableException | IOException e) {
                // Sound unavailable — silently ignore
            }
        }, "sfx-" + sfx).start();
    }

    public void setMuted(boolean muted) { this.muted = muted; }
    public boolean isMuted() { return muted; }
    public void toggleMute() { muted = !muted; }

    // -------------------------------------------------------------------------
    //  PCM generators
    // -------------------------------------------------------------------------

    private enum ToneShape { SINE, SQUARE, SAWTOOTH }

    private byte[] genTone(int freq, int durationMs, float amp, ToneShape shape) {
        int samples = SAMPLE_RATE * durationMs / 1000;
        byte[] buf = new byte[samples];
        for (int i = 0; i < samples; i++) {
            double t     = (double) i / SAMPLE_RATE;
            double phase = 2 * Math.PI * freq * t;
            double fade  = 1.0 - (double) i / samples;    // linear fade out
            double sample = switch (shape) {
                case SINE     -> Math.sin(phase);
                case SQUARE   -> Math.signum(Math.sin(phase));
                case SAWTOOTH -> 2.0 * ((freq * t) - Math.floor(freq * t)) - 1.0;
            };
            buf[i] = (byte)(sample * amp * fade * 127);
        }
        return buf;
    }

    private byte[] genSweep(int freqStart, int freqEnd, int durationMs, float amp) {
        int samples = SAMPLE_RATE * durationMs / 1000;
        byte[] buf  = new byte[samples];
        for (int i = 0; i < samples; i++) {
            double t     = (double) i / samples;
            double freq  = freqStart + (freqEnd - freqStart) * t;
            double phase = 2 * Math.PI * freq * i / SAMPLE_RATE;
            double fade  = 1.0 - t;
            buf[i] = (byte)(Math.sin(phase) * amp * fade * 127);
        }
        return buf;
    }

    private byte[] genChord(int[] freqs, int durationMs, float amp) {
        int samples = SAMPLE_RATE * durationMs / 1000;
        byte[] buf  = new byte[samples];
        for (int i = 0; i < samples; i++) {
            double t    = (double) i / SAMPLE_RATE;
            double fade = 1.0 - (double) i / samples;
            double sum  = 0;
            for (int f : freqs) sum += Math.sin(2 * Math.PI * f * t);
            buf[i] = (byte)(sum / freqs.length * amp * fade * 127);
        }
        return buf;
    }

    private byte[] genDeath() {
        int durationMs = 500;
        int samples    = SAMPLE_RATE * durationMs / 1000;
        byte[] buf     = new byte[samples];
        for (int i = 0; i < samples; i++) {
            double t     = (double) i / samples;
            double freq  = 400 * (1.0 - t * 0.8);   // descending pitch
            double phase = 2 * Math.PI * freq * i / SAMPLE_RATE;
            double fade  = 1.0 - t;
            // Mix sine + noise for a crunchy effect
            double noise = (Math.random() * 2 - 1) * 0.15;
            buf[i] = (byte)((Math.sin(phase) * 0.6 + noise) * fade * 0.5f * 127);
        }
        return buf;
    }
}
