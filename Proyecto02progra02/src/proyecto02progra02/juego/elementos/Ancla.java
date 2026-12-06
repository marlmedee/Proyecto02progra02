package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.ui.Recursos;

public class Ancla extends ElementoJuego {
    public enum Tipo {
        MONO("chongo_01.png", 230, 0.06f), CLAVO("circulo_01.png", 120, 0.02f);

        final String imagen;
        final float ancho;
        final float ajusteY;

        Tipo(String imagen, float ancho, float ajusteY) {
            this.imagen = imagen;
            this.ancho = ancho;
            this.ajusteY = ajusteY;
        }
    }

    private final Tipo tipo;

    public Ancla(float x, float y, Tipo tipo) {
        super(x, y);
        this.tipo = tipo;
    }

    @Override
    public int capa() {
        return 5;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        TextureRegion t = r.recorte(tipo.imagen);
        float alto = tipo.ancho * t.getRegionHeight() / t.getRegionWidth();
        b.draw(t, x - tipo.ancho / 2, y - alto / 2 - alto * tipo.ajusteY, tipo.ancho, alto);
    }
}
