package proyecto02progra02.hilos;

import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;
import proyecto02progra02.datos.GestorArchivos;
import proyecto02progra02.estructuras.ColaSincronizada;

public class HiloGuardado extends HiloControlado {
    private static final long INTERVALO_AUTOGUARDADO = 30_000;

    private static class Tarea {
        final File destino;
        final byte[] datos;

        Tarea(File destino, byte[] datos) {
            this.destino = destino;
            this.datos = datos;
        }
    }

    private final ColaSincronizada<Tarea> cola = new ColaSincronizada<>();
    private final AtomicInteger pendientes = new AtomicInteger();
    private volatile Runnable solicitudAutoguardado;
    private long ultimoAutoguardado = System.currentTimeMillis();

    public HiloGuardado() {
        super("hilo-guardado");
    }

    public void guardar(File destino, byte[] datos) {
        if (!isAlive()) {
            GestorArchivos.escribirBytes(destino, datos);
            return;
        }
        pendientes.incrementAndGet();
        cola.encolar(new Tarea(destino, datos));
    }

    public void setSolicitudAutoguardado(Runnable r) {
        solicitudAutoguardado = r;
        ultimoAutoguardado = System.currentTimeMillis();
    }

    @Override
    protected void ciclo() throws InterruptedException {
        Tarea t = cola.desencolar(1000);
        if (t != null) {
            GestorArchivos.escribirBytes(t.destino, t.datos);
            pendientes.decrementAndGet();
        }
        Runnable r = solicitudAutoguardado;
        if (r != null && System.currentTimeMillis() - ultimoAutoguardado > INTERVALO_AUTOGUARDADO) {
            ultimoAutoguardado = System.currentTimeMillis();
            r.run();
        }
    }

    @Override
    protected void alTerminar() {
        Tarea t;
        while ((t = cola.intentarDesencolar()) != null) {
            GestorArchivos.escribirBytes(t.destino, t.datos);
            pendientes.decrementAndGet();
        }
    }

    public void vaciarPendientes() {
        long limite = System.currentTimeMillis() + 3000;
        while (pendientes.get() > 0 && isAlive() && System.currentTimeMillis() < limite) {
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
