package proyecto02progra02.hilos;

public abstract class HiloControlado extends Thread {
    private volatile boolean activo = true;
    private boolean pausado = false;
    private final Object monitorPausa = new Object();

    protected HiloControlado(String nombre) {
        super(nombre);
        setDaemon(true);
    }

    @Override
    public final void run() {
        try {
            alIniciar();
            while (activo) {
                esperarSiPausado();
                if (!activo) {
                    break;
                }
                ciclo();
            }
        } catch (InterruptedException e) {
        } finally {
            alTerminar();
        }
    }

    protected abstract void ciclo() throws InterruptedException;

    protected void alIniciar() {
    }

    protected void alTerminar() {
    }

    private void esperarSiPausado() throws InterruptedException {
        synchronized (monitorPausa) {
            while (pausado && activo) {
                monitorPausa.wait();
            }
        }
    }

    public void pausar() {
        synchronized (monitorPausa) {
            pausado = true;
        }
    }

    public void reanudar() {
        synchronized (monitorPausa) {
            pausado = false;
            monitorPausa.notifyAll();
        }
    }

    public boolean estaPausado() {
        synchronized (monitorPausa) {
            return pausado;
        }
    }

    public boolean estaActivo() {
        return activo;
    }

    public void detener() {
        activo = false;
        reanudar();
        interrupt();
        if (Thread.currentThread() != this) {
            try {
                join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
