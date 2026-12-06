package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.ui.Recursos;

public class Tabla extends Obstaculo {
    protected final boolean vertical;

    public Tabla(float x, float y, float largo, float grosor, boolean vertical) {
        super(x, y, vertical ? grosor : largo, vertical ? largo : grosor, true);
        this.vertical = vertical;
    }

    @Override
    public int capa() {
        return 1;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        TextureRegion t = r.region("caja_movible.png");
        if (vertical) {
            b.draw(t, x - alto / 2, y - ancho / 2, alto / 2, ancho / 2, alto, ancho, 1, 1, 90);
        } else {
            b.draw(t, x - ancho / 2, y - alto / 2, ancho, alto);
        }
    }
}
