package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.EventoJuego;
import proyecto02progra02.ui.Recursos;

public class Burbuja extends ElementoJuego {
    public static final float RADIO = 90f;
    private boolean usada;

    public Burbuja(float x, float y) {
        super(x, y);
    }

    @Override
    public void interactuar(BolaNavidad c, CutTheRope juego) {
        if (!usada && !c.isEnBurbuja() && c.isVisible()
                && distancia(c.getX(), c.getY(), x, y) < RADIO + BolaNavidad.RADIO * 0.5f) {
            usada = true;
            juego.encolar(new EventoJuego(EventoJuego.Tipo.BURBUJA_ATRAPA, this));
        }
    }

    @Override
    public int capa() {
        return 3;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        if (usada) {
            return;
        }
        float s = 1f + 0.05f * (float) Math.sin(tiempo * 3);
        float dy = (float) Math.sin(tiempo * 1.7f) * 8;
        centradoRotado(b, r.generada("burbuja"), x, y + dy, RADIO * 2.1f, s, 0);
    }
}
