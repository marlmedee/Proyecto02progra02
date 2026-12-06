package proyecto02progra02.estructuras;

public class Pila<T> {
    private static class Nodo<T> {
        T dato;
        Nodo<T> abajo;

        Nodo(T dato, Nodo<T> abajo) {
            this.dato = dato;
            this.abajo = abajo;
        }
    }

    private Nodo<T> cima;
    private int tamano;

    public void apilar(T dato) {
        cima = new Nodo<>(dato, cima);
        tamano++;
    }

    public T desapilar() {
        if (cima == null) {
            return null;
        }
        T dato = cima.dato;
        cima = cima.abajo;
        tamano--;
        return dato;
    }

    public T cima() {
        return cima == null ? null : cima.dato;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int tamano() {
        return tamano;
    }

    public void vaciar() {
        cima = null;
        tamano = 0;
    }
}
