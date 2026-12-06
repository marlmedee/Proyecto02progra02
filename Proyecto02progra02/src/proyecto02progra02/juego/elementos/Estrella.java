package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.EventoJuego;
import proyecto02progra02.ui.Recursos;

public class Estrella extends ElementoJuego {
    public static final float RADIO = 52f;
    private boolean pendiente;
    private boolean recogida;
    private float tiempoRecogida;

    public Estrella(float x, float y) {
        super(x, y);
    }

    public boolean isRecogida() {
        return recogida;
    }

    public void recoger() {
        recogida = true;
        tiempoRecogida = 0;
    }

    @Override
    public void actualizar(float dt, float tiempo) {
        if (recogida) {
            tiempoRecogida += dt;
        }
    }

    @Override
    public void interactuar(BolaNavidad c, CutTheRope juego) {
        if (!pendiente && !recogida && c.isVisible()
                && distancia(c.getX(), c.getY(), x, y) < RADIO + BolaNavidad.RADIO) {
            pendiente = true;
            juego.encolar(new EventoJuego(EventoJuego.Tipo.ESTRELLA, this));
        }
    }

    @Override
    public int capa() {
        return 2;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        Color previo = b.getColor().cpy();
        if (recogida) {
            if (tiempoRecogida > 0.5f) {
                return;
            }
            float k = tiempoRecogida / 0.5f;
            b.setColor(1, 1, 1, 1 - k);
            centradoRotado(b, r.generada("brillo"), x, y, 260, 1 + k, 0);
            centradoRotado(b, r.recorte("estrella_01.png"), x, y + k * 90, 110, 1 + k * 0.6f, k * 180);
            b.setColor(previo);
            return;
        }
        float bob = (float) Math.sin(tiempo * 2.5f + x * 0.01f) * 6;
        b.setColor(1f, 0.85f, 0.4f, 0.55f);
        centradoRotado(b, r.generada("brillo"), x, y + bob, 230, 1f + 0.08f * (float) Math.sin(tiempo * 4), 0);
        b.setColor(previo);
        centradoRotado(b, r.recorte("estrella_01.png"), x, y + bob, 105, 1, (float) Math.sin(tiempo * 1.8f) * 8);
    }
}
