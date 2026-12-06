package proyecto02progra02.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import proyecto02progra02.datos.Preferencias;

public class GestorAudio implements Disposable {
    public static final String[] PISTAS_MENU = {"navidad_01.mp3", "navidad_02.mp3", "navidad_03.mp3","navidad_04.mp3", "navidad_05.mp3", "navidad_06.mp3"};
    private static final float FUNDIDO = 1.0f;

    private static class Pista {
        final String nombre;
        final Music musica;
        float nivel;
        boolean saliendo;

        Pista(String nombre, Music musica) {
            this.nombre = nombre;
            this.musica = musica;
        }
    }

    private final List<Pista> pistas = new ArrayList<>();
    private Pista actual;
    private float volumen = 0.7f;
    private boolean silencio;
    private boolean activa = true;

    public void aplicar(Preferencias p) {
        volumen = p.getVolumenMusica();
        silencio = p.isSilencio();
        activa = p.isMusicaActiva();
    }

    public void setVolumen(float v, boolean silencio, boolean activa) {
        this.volumen = v;
        this.silencio = silencio;
        this.activa = activa;
    }

    private float volumenEfectivo() {
        return (silencio || !activa) ? 0f : volumen;
    }

    public void reproducir(String archivo) {
        if (actual != null && actual.nombre.equals(archivo) && !actual.saliendo) {
            return;
        }
        if (actual != null) {
            actual.saliendo = true;
        }
        try {
            Music m = Gdx.audio.newMusic(Gdx.files.internal("assets/musica/" + archivo));
            m.setLooping(true);
            m.setVolume(0);
            m.play();
            actual = new Pista(archivo, m);
            pistas.add(actual);
        } catch (Exception e) {
            System.err.println("No se pudo reproducir " + archivo + ": " + e.getMessage());
            actual = null;
        }
    }

    public String getPistaActual() {
        return actual == null ? null : actual.nombre;
    }

    public void actualizar(float dt) {
        float objetivo = volumenEfectivo();
        Iterator<Pista> it = pistas.iterator();
        while (it.hasNext()) {
            Pista p = it.next();
            if (p.saliendo) {
                p.nivel -= dt / FUNDIDO;
                if (p.nivel <= 0) {
                    p.musica.stop();
                    p.musica.dispose();
                    it.remove();
                    continue;
                }
            } else if (p.nivel < 1) {
                p.nivel = Math.min(1, p.nivel + dt / FUNDIDO);
            }
            p.musica.setVolume(objetivo * p.nivel * p.nivel);
        }
    }

    @Override
    public void dispose() {
        for (Pista p : pistas) {
            p.musica.stop();
            p.musica.dispose();
        }
        pistas.clear();
        actual = null;
    }
}
