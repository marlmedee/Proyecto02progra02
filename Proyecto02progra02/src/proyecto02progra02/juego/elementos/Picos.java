package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.EventoJuego;
import proyecto02progra02.ui.Recursos;

public class Picos extends Obstaculo {
    private static final float ANCHO_PIEZA = 230f;

    public Picos(float x, float yBase, float ancho) {
        super(x, yBase + 70, ancho, 140, false);
    }

    @Override
    public void interactuar(BolaNavidad c, CutTheRope juego) {
        if (c.isVisible() && !c.isGolpeado() && distanciaRect(c.getX(), c.getY()) < BolaNavidad.RADIO * 0.8f) {
            c.setGolpeado(true);
            juego.encolar(new EventoJuego(EventoJuego.Tipo.CHOQUE_PICOS, this));
        }
    }

    @Override
    public int capa() {
        return 7;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        TextureRegion t = r.recorte("picos_01.png");
        float altoPieza = ANCHO_PIEZA * t.getRegionHeight() / t.getRegionWidth();
        int piezas = Math.max(1, Math.round(ancho / ANCHO_PIEZA));
        float paso = ancho / piezas;
        float base = y - alto / 2 - 8;
        for (int i = 0; i < piezas; i++) {
            float cx = x - ancho / 2 + paso * (i + 0.5f);
            b.draw(t, cx - ANCHO_PIEZA / 2, base, ANCHO_PIEZA, altoPieza);
        }
    }
}
