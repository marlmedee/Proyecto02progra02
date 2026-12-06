package proyecto02progra02.hilos;

import proyecto02progra02.juego.JuegoBase;

public class HiloLogica extends HiloControlado {
    public static final float PASO = 1f / 120f;
    private static final long PASO_NS = (long) (PASO * 1_000_000_000L);

    private final JuegoBase juego;
    private long ultimo;

    public HiloLogica(JuegoBase juego) {
        super("hilo-logica");
        this.juego = juego;
    }

    @Override
    protected void alIniciar() {
        ultimo = System.nanoTime();
    }

    @Override
    protected void ciclo() throws InterruptedException {
        long inicio = System.nanoTime();
        if (inicio - ultimo > 250_000_000L) {
            ultimo = inicio - PASO_NS;
        }
        juego.procesarEventos();
        while (ultimo + PASO_NS <= inicio) {
            synchronized (juego.getCandado()) {
                juego.actualizar(PASO);
            }
            ultimo += PASO_NS;
        }
        long espera = (ultimo + PASO_NS - System.nanoTime()) / 1_000_000L;
        Thread.sleep(Math.max(1, espera));
    }
}
