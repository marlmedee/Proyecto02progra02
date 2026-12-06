package proyecto02progra02.juego;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import proyecto02progra02.estructuras.ColaSincronizada;
import proyecto02progra02.ui.Recursos;

public abstract class JuegoBase {
    public interface Oyente {
        void sonido(String efecto);

        void mensaje(String clave);
    }

    protected final ColaSincronizada<EventoJuego> eventos = new ColaSincronizada<>();
    protected final Object candado = new Object();
    protected EstadoNivel estado;
    protected Oyente oyente;
    public abstract void iniciar();
    public abstract void actualizar(float dt);
    public abstract void dibujar(SpriteBatch batch, Recursos recursos);
    public abstract boolean verificarVictoria();
    protected abstract void procesarEvento(EventoJuego e);
    public void procesarEventos() {
        EventoJuego e;
        while ((e = eventos.intentarDesencolar()) != null) {
            synchronized (candado) {
                procesarEvento(e);
            }
        }
    }

    public void encolar(EventoJuego e) {
        eventos.encolar(e);
    }

    public ColaSincronizada<EventoJuego> getEventos() {
        return eventos;
    }

    public Object getCandado() {
        return candado;
    }

    public EstadoNivel getEstado() {
        return estado;
    }

    public void setOyente(Oyente o) {
        oyente = o;
    }

    protected void sonido(String s) {
        if (oyente != null) {
            oyente.sonido(s);
        }
    }

    protected void mensaje(String clave) {
        if (oyente != null) {
            oyente.mensaje(clave);
        }
    }
}
