package proyecto02progra02.datos;

import java.io.Serializable;

public class RegistroHistorial implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Resultado {
        GANADO, PERDIDO, ABANDONADO
    }

    private final long fecha;
    private final int partida;
    private final int nivel;
    private final Resultado resultado;
    private final float segundos;
    private final int estrellas;
    private final int puntaje;
    private final int fallos;

    public RegistroHistorial(int partida, int nivel, Resultado resultado, float segundos,
            int estrellas, int puntaje, int fallos) {
        this.fecha = System.currentTimeMillis();
        this.partida = partida;
        this.nivel = nivel;
        this.resultado = resultado;
        this.segundos = segundos;
        this.estrellas = estrellas;
        this.puntaje = puntaje;
        this.fallos = fallos;
    }

    public long getFecha() {
        return fecha;
    }

    public int getPartida() {
        return partida;
    }

    public int getNivel() {
        return nivel;
    }

    public Resultado getResultado() {
        return resultado;
    }

    public float getSegundos() {
        return segundos;
    }

    public int getEstrellas() {
        return estrellas;
    }

    public int getPuntaje() {
        return puntaje;
    }

    public int getFallos() {
        return fallos;
    }
}
