package proyecto02progra02.datos;

import java.io.Serializable;

public class Partida implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int NIVELES = 5;
    public static final int VIDAS_INICIALES = 3;

    private final int numero;
    private final long fechaCreacion;
    private long fechaUltimoAcceso;
    private int vidas = VIDAS_INICIALES;
    private float tiempoJugado;
    private final int[] mejorPuntaje = new int[NIVELES];
    private final int[] estrellas = new int[NIVELES];
    private final boolean[] completado = new boolean[NIVELES];
    private int nivelesRevelados = 1;
    private int posicionMapa = 0;
    private boolean juegoCompletado;

    public Partida(int numero) {
        this.numero = numero;
        this.fechaCreacion = System.currentTimeMillis();
        this.fechaUltimoAcceso = fechaCreacion;
    }

    public int getNumero() {
        return numero;
    }

    public long getFechaCreacion() {
        return fechaCreacion;
    }

    public long getFechaUltimoAcceso() {
        return fechaUltimoAcceso;
    }

    public void tocar() {
        fechaUltimoAcceso = System.currentTimeMillis();
    }

    public boolean estaDesbloqueado(int nivel) {
        return nivel == 0 || (nivel < NIVELES && completado[nivel - 1]);
    }

    public boolean estaCompletado(int nivel) {
        return completado[nivel];
    }

    public int getNivelAlcanzado() {
        int n = 1;
        for (int i = 1; i < NIVELES; i++) {
            if (estaDesbloqueado(i)) {
                n = i + 1;
            }
        }
        return n;
    }

    public int getNivelesDesbloqueados() {
        return getNivelAlcanzado();
    }

    public int getPuntaje() {
        int s = 0;
        for (int p : mejorPuntaje) {
            s += p;
        }
        return s;
    }

    public int getMejorPuntaje(int nivel) {
        return mejorPuntaje[nivel];
    }

    public int getEstrellas(int nivel) {
        return estrellas[nivel];
    }

    public boolean registrarVictoria(int nivel, int puntaje, int estrellasObtenidas) {
        boolean record = puntaje > mejorPuntaje[nivel];
        completado[nivel] = true;
        mejorPuntaje[nivel] = Math.max(mejorPuntaje[nivel], puntaje);
        estrellas[nivel] = Math.max(estrellas[nivel], estrellasObtenidas);
        if (nivel == NIVELES - 1) {
            juegoCompletado = true;
        }
        return record;
    }

    public int getVidas() {
        return vidas;
    }

    public void setVidas(int vidas) {
        this.vidas = vidas;
    }

    public float getTiempoJugado() {
        return tiempoJugado;
    }

    public void sumarTiempo(float segundos) {
        tiempoJugado += segundos;
    }

    public int getNivelesRevelados() {
        return nivelesRevelados;
    }

    public void setNivelesRevelados(int n) {
        nivelesRevelados = n;
    }

    public int getPosicionMapa() {
        return posicionMapa;
    }

    public void setPosicionMapa(int posicionMapa) {
        this.posicionMapa = posicionMapa;
    }

    public boolean isJuegoCompletado() {
        return juegoCompletado;
    }
}
