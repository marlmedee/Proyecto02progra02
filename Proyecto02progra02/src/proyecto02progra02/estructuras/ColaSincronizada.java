package proyecto02progra02.estructuras;

public class ColaSincronizada<T> {
    private final Cola<T> cola = new Cola<>();

    public synchronized void encolar(T dato) {
        cola.encolar(dato);
        notifyAll();
    }

    public synchronized T intentarDesencolar() {
        return cola.desencolar();
    }

    public synchronized T desencolar(long esperaMs) throws InterruptedException {
        long limite = System.currentTimeMillis() + esperaMs;
        while (cola.estaVacia()) {
            long resta = limite - System.currentTimeMillis();
            if (resta <= 0) {
                return null;
            }
            wait(resta);
        }
        return cola.desencolar();
    }

    public synchronized T frente() {
        return cola.frente();
    }

    public synchronized boolean estaVacia() {
        return cola.estaVacia();
    }

    public synchronized int tamano() {
        return cola.tamano();
    }

    public synchronized void vaciar() {
        cola.vaciar();
    }
}
