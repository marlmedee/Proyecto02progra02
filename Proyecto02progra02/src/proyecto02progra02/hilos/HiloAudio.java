package proyecto02progra02.hilos;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import proyecto02progra02.estructuras.ColaSincronizada;

public class HiloAudio extends HiloControlado {
    public enum Efecto {
        CLIC("clic"), ACIERTO("acierto"), FALLO("fallo"), VICTORIA("victoria"),
        CORTE("corte"), BURBUJA("burbuja"), VIDA("vida");

        final String archivo;

        Efecto(String archivo) {
            this.archivo = archivo;
        }
    }

    private final ColaSincronizada<Efecto> cola = new ColaSincronizada<>();
    private final Map<Efecto, Clip> clips = new EnumMap<>(Efecto.class);
    private volatile float volumen = 0.8f;
    private volatile boolean silencio;

    public HiloAudio() {
        super("hilo-audio");
    }

    public void reproducir(Efecto e) {
        if (!silencio && volumen > 0.01f) {
            cola.encolar(e);
        }
    }

    public void configurar(float volumen, boolean silencio) {
        this.volumen = volumen;
        this.silencio = silencio;
    }

    @Override
    protected void alIniciar() {
        for (Efecto e : Efecto.values()) {
            try (InputStream in = HiloAudio.class.getResourceAsStream("/assets/sfx/" + e.archivo + ".wav")) {
                if (in == null) {
                    continue;
                }
                AudioInputStream audio = AudioSystem.getAudioInputStream(new BufferedInputStream(in));
                Clip clip = AudioSystem.getClip();
                clip.open(audio);
                clips.put(e, clip);
            } catch (Exception ex) {
                System.err.println("No se pudo cargar el efecto " + e + ": " + ex.getMessage());
            }
        }
    }

    @Override
    protected void ciclo() throws InterruptedException {
        Efecto e = cola.desencolar(500);
        if (e == null || silencio) {
            return;
        }
        Clip clip = clips.get(e);
        if (clip == null) {
            return;
        }
        try {
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl g = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                float db = (float) (20 * Math.log10(Math.max(0.0001, volumen)));
                g.setValue(Math.max(g.getMinimum(), Math.min(g.getMaximum(), db)));
            }
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        } catch (Exception ex) {
            System.err.println("Error de audio: " + ex.getMessage());
        }
    }

    @Override
    protected void alTerminar() {
        for (Clip c : clips.values()) {
            c.close();
        }
        clips.clear();
    }
}
