package proyecto02progra02.datos;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Estadisticas implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int MAX_HISTORIAL = 200;

    private int partidasJugadas;
    private int nivelesCompletados;
    private float segundosNivelesCompletados;
    private float tiempoTotalJugado;
    private int puntajeGeneral;
    private final List<RegistroHistorial> historial = new ArrayList<>();

    public void registrar(RegistroHistorial r, int puntajePartida) {
        partidasJugadas++;
        tiempoTotalJugado += r.getSegundos();
        if (r.getResultado() == RegistroHistorial.Resultado.GANADO) {
            nivelesCompletados++;
            segundosNivelesCompletados += r.getSegundos();
        }
        puntajeGeneral = Math.max(puntajeGeneral, puntajePartida);
        historial.add(0, r);
        while (historial.size() > MAX_HISTORIAL) {
            historial.remove(historial.size() - 1);
        }
    }

    public int getPartidasJugadas() {
        return partidasJugadas;
    }

    public int getNivelesCompletados() {
        return nivelesCompletados;
    }

    public float getTiempoPromedioNivel() {
        return nivelesCompletados == 0 ? 0 : segundosNivelesCompletados / nivelesCompletados;
    }

    public float getTiempoTotalJugado() {
        return tiempoTotalJugado;
    }

    public int getPuntajeGeneral() {
        return puntajeGeneral;
    }

    public void actualizarPuntajeGeneral(int puntaje) {
        puntajeGeneral = Math.max(puntajeGeneral, puntaje);
    }

    public List<RegistroHistorial> getHistorial() {
        return historial;
    }
}
