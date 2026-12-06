package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import proyecto02progra02.ui.Recursos;

public class TablaMovil extends Tabla {
    private final float centro;
    private final float amplitud;
    private final float velocidad;
    private final float fase;

    public TablaMovil(float centro, float y, float largo, float grosor, float amplitud, float periodo, float fase) {
        super(centro, y, largo, grosor, false);
        this.centro = centro;
        this.amplitud = amplitud;
        this.velocidad = (float) (2 * Math.PI / periodo);
        this.fase = fase;
    }

    @Override
    public void actualizar(float dt, float tiempo) {
        x = centro + amplitud * (float) Math.sin(tiempo * velocidad + fase);
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        Guia.dibujar(b, r, centro - amplitud - ancho / 2 - 20, centro + amplitud + ancho / 2 + 20, y);
        super.dibujar(b, r, tiempo);
    }

    static final class Guia {
        private Guia() {
        }

        static void dibujar(SpriteBatch b, Recursos r, float desde, float hasta, float y) {
            Color previo = b.getColor().cpy();
            b.setColor(1, 1, 1, 0.55f);
            for (float px = desde + 30; px < hasta - 30; px += 46) {
                b.draw(r.pixel(), px, y - 4, 26, 8);
            }
            b.draw(r.pixel(), desde, y - 4, 0, 4, 34, 8, 1, 1, 35);
            b.draw(r.pixel(), desde, y - 4, 0, 4, 34, 8, 1, 1, -35);
            b.draw(r.pixel(), hasta, y + 4, 0, -4, 34, 8, 1, 1, 145);
            b.draw(r.pixel(), hasta, y - 4, 0, 4, 34, 8, 1, 1, 215);
            b.setColor(previo);
        }
    }
}
