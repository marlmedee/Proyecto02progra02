package proyecto02progra02.pantallas;

import proyecto02progra02.Juego;
import proyecto02progra02.estructuras.Pila;

public class Navegador {
    private final Juego juego;
    private final Pila<PantallaBase> pila = new Pila<>();

    public Navegador(Juego juego) {
        this.juego = juego;
    }

    public void ir(PantallaBase p) {
        pila.apilar(p);
        juego.setScreen(p);
    }

    public void regresar() {
        if (pila.tamano() <= 1) {
            return;
        }
        PantallaBase actual = pila.desapilar();
        juego.setScreen(pila.cima());
        actual.liberar();
    }

    public void reiniciarCon(PantallaBase p) {
        Pila<PantallaBase> viejas = new Pila<>();
        while (!pila.estaVacia()) {
            viejas.apilar(pila.desapilar());
        }
        pila.apilar(p);
        juego.setScreen(p);
        while (!viejas.estaVacia()) {
            viejas.desapilar().liberar();
        }
    }

    public PantallaBase actual() {
        return pila.cima();
    }

    public int profundidad() {
        return pila.tamano();
    }

    public void liberarTodo() {
        while (!pila.estaVacia()) {
            pila.desapilar().liberar();
        }
    }
}
