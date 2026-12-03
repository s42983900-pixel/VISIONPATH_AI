package navassist.speech;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Voice output. Always prints to the console; when voice is enabled it also calls the
 * operating system's text-to-speech (Windows SAPI, macOS "say", Linux "espeak").
 */
public class SpeechOutput {
    private final boolean voiceEnabled;
    private final ExecutorService queue = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "tts");
        t.setDaemon(true);
        return t;
    });

    public SpeechOutput(boolean voiceEnabled) { this.voiceEnabled = voiceEnabled; }

    public void speak(String text) {
        System.out.println("[VOICE] " + text);
        if (!voiceEnabled) return;
        queue.submit(() -> {
            try {
                Process p = new ProcessBuilder(command(text)).redirectErrorStream(true).start();
                p.getInputStream().readAllBytes();
                p.waitFor();
            } catch (IOException | InterruptedException e) {
                // TTS engine not available: console output is the fallback.
            }
        });
    }

    private String[] command(String text) {
        String os = System.getProperty("os.name", "").toLowerCase();
        String safe = text.replace("'", "").replace("\"", "");
        if (os.contains("win")) {
            return new String[] {"powershell", "-Command",
                "Add-Type -AssemblyName System.Speech; "
                + "(New-Object System.Speech.Synthesis.SpeechSynthesizer).Speak('" + safe + "')"};
        } else if (os.contains("mac")) {
            return new String[] {"say", safe};
        }
        return new String[] {"espeak", safe};
    }
}
