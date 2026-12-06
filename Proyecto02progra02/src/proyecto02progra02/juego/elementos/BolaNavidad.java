package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.juego.fisica.Particula;
import proyecto02progra02.ui.Recursos;

public class BolaNavidad extends ElementoJuego {
    public static final float RADIO = 62f;
    private static final float ANCHO = 150f;

    private final Particula particula;
    private final String imagen;
    private boolean enBurbuja;
    private boolean visible = true;
    private boolean golpeado;

    public BolaNavidad(float x, float y, String imagen) {
        super(x, y);
        this.imagen = imagen;
        this.particula = new Particula(x, y, 0.25f);
    }

    public Particula getParticula() {
        return particula;
    }

    @Override
    public float getX() {
        return particula.x;
    }

    @Override
    public float getY() {
        return particula.y;
    }

    public boolean isEnBurbuja() {
        return enBurbuja;
    }

    public void setEnBurbuja(boolean b) {
        enBurbuja = b;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean v) {
        visible = v;
    }

    public boolean isGolpeado() {
        return golpeado;
    }

    public void setGolpeado(boolean g) {
        golpeado = g;
    }

    @Override
    public int capa() {
        return 6;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        if (!visible) {
            return;
        }
        float px = particula.x;
        float py = particula.y;
        TextureRegion t = r.recorte(imagen);
        float alto = ANCHO * t.getRegionHeight() / t.getRegionWidth();
        b.draw(t, px - ANCHO / 2, py - alto * 0.47f, ANCHO, alto);
        if (enBurbuja) {
            float s = 1f + 0.04f * (float) Math.sin(tiempo * 6);
            centradoRotado(b, r.generada("burbuja"), px, py + 4, 220, s, 0);
        }
    }
}
