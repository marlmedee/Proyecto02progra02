package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.ui.Recursos;

public class Plataforma extends Obstaculo {
    private final String imagen;
    private final float anchoDibujo;
    private final float altoDibujo;
    private float tr = 1, tg = 1, tb = 1;

    public Plataforma(float x, float base, float anchoDibujo, float proporcion, String imagen, boolean solida) {
        super(x, base + anchoDibujo * proporcion / 2, anchoDibujo * 0.86f, anchoDibujo * proporcion * 0.9f, solida);
        this.imagen = imagen;
        this.anchoDibujo = anchoDibujo;
        this.altoDibujo = anchoDibujo * proporcion;
    }

    public void setTinte(float r, float g, float b) {
        tr = r;
        tg = g;
        tb = b;
    }

    public float getTope() {
        return y + altoDibujo / 2 - altoDibujo * 0.06f;
    }

    @Override
    public int capa() {
        return 3;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        TextureRegion t = r.recorte(imagen);
        b.setColor(tr, tg, tb, 1);
        b.draw(t, x - anchoDibujo / 2, y - altoDibujo / 2, anchoDibujo, altoDibujo);
        b.setColor(1, 1, 1, 1);
    }
}
