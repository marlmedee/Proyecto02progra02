package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.ui.Recursos;

public class Personaje extends ElementoJuego {
    public static final float ALTO = 230f;
    public static final float RADIO_ATRAPAR = 120f;

    private final int avatar;
    private boolean celebrando;
    private float tiempoCelebrar;

    public Personaje(float x, float pies, int avatar) {
        super(x, pies);
        this.avatar = avatar;
    }

    public float objetivoX() {
        return x;
    }

    public float objetivoY() {
        return y + ALTO * 0.55f;
    }

    public void celebrar() {
        celebrando = true;
        tiempoCelebrar = 0;
    }

    public boolean isCelebrando() {
        return celebrando;
    }

    @Override
    public void actualizar(float dt, float tiempo) {
        if (celebrando) {
            tiempoCelebrar += dt;
        }
    }

    @Override
    public int capa() {
        return 4;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        TextureRegion t = r.frameAvatar(avatar, celebrando ? 3 : 0);
        float alto = ALTO;
        float salto = 0;
        if (celebrando) {
            alto = ALTO * 1.04f;
            salto = Math.abs((float) Math.sin(tiempoCelebrar * 9)) * 26f;
        } else {
            alto = ALTO * (1f + 0.015f * (float) Math.sin(tiempo * 3));
        }
        float ancho = alto * t.getRegionWidth() / t.getRegionHeight();
        b.draw(t, x - ancho / 2, y + salto, ancho, alto);
    }
}
