package proyecto02progra02.hilos;

import proyecto02progra02.juego.EstadoNivel;
import proyecto02progra02.juego.EventoJuego;
import proyecto02progra02.estructuras.ColaSincronizada;

public class HiloTemporizador extends HiloControlado {
    private final EstadoNivel estado;
    private final ColaSincronizada<EventoJuego> eventos;
    private boolean avisado;

    public HiloTemporizador(EstadoNivel estado, ColaSincronizada<EventoJuego> eventos) {
        super("hilo-temporizador");
        this.estado = estado;
        this.eventos = eventos;
    }

    @Override
    protected void ciclo() throws InterruptedException {
        Thread.sleep(100);
        if (estado.getFase() != EstadoNivel.Fase.JUGANDO) {
            return;
        }
        float resta = estado.descontarTiempo(0.1f);
        if (resta <= 0 && !avisado) {
            avisado = true;
            eventos.encolar(new EventoJuego(EventoJuego.Tipo.TIEMPO_AGOTADO));
        } else if (resta > 0) {
            avisado = false;
        }
    }
}
