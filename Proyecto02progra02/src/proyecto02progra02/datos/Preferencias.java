package proyecto02progra02.datos;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public class Preferencias implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int TECLA_ESCAPE = 111;
    public static final int TECLA_P = 44;
    public static final int TECLA_R = 46;

    private float volumenMusica = 0.7f;
    private float volumenEfectos = 0.8f;
    private boolean silencio = false;
    private boolean musicaActiva = true;
    private int pistaMenu = 0;
    private int pistaMapa = 1;
    private String idioma = "es";
    private final Map<String, Integer> controles = new LinkedHashMap<>();

    public Preferencias() {
        controles.put("pausa", TECLA_ESCAPE);
        controles.put("pausa2", TECLA_P);
        controles.put("reiniciar", TECLA_R);
    }

    public float getVolumenMusica() {
        return volumenMusica;
    }

    public void setVolumenMusica(float v) {
        volumenMusica = Math.max(0, Math.min(1, v));
    }

    public float getVolumenEfectos() {
        return volumenEfectos;
    }

    public void setVolumenEfectos(float v) {
        volumenEfectos = Math.max(0, Math.min(1, v));
    }

    public boolean isSilencio() {
        return silencio;
    }

    public void setSilencio(boolean silencio) {
        this.silencio = silencio;
    }

    public boolean isMusicaActiva() {
        return musicaActiva;
    }

    public void setMusicaActiva(boolean musicaActiva) {
        this.musicaActiva = musicaActiva;
    }

    public int getPistaMenu() {
        return pistaMenu;
    }

    public void setPistaMenu(int pistaMenu) {
        this.pistaMenu = pistaMenu;
    }

    public int getPistaMapa() {
        return pistaMapa;
    }

    public void setPistaMapa(int pistaMapa) {
        this.pistaMapa = pistaMapa;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) {
        this.idioma = idioma;
    }

    public int getControl(String accion) {
        Integer k = controles.get(accion);
        return k == null ? -1 : k;
    }

    public Map<String, Integer> getControles() {
        return controles;
    }
}
