package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.ui.Recursos;

public abstract class ElementoJuego {
    protected float x, y;

    protected ElementoJuego(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void actualizar(float dt, float tiempo) {
    }

    public void interactuar(BolaNavidad bola, CutTheRope juego) {
    }

    public abstract void dibujar(SpriteBatch batch, Recursos r, float tiempo);

    public int capa() {
        return 0;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    protected static void centrado(SpriteBatch b, TextureRegion t, float cx, float cy, float ancho) {
        float alto = ancho * t.getRegionHeight() / t.getRegionWidth();
        b.draw(t, cx - ancho / 2, cy - alto / 2, ancho, alto);
    }

    protected static void centradoRotado(SpriteBatch b, TextureRegion t, float cx, float cy, float ancho, float escala, float grados) {
        float alto = ancho * t.getRegionHeight() / t.getRegionWidth();
        b.draw(t, cx - ancho / 2, cy - alto / 2, ancho / 2, alto / 2, ancho, alto, escala, escala, grados);
    }

    protected static float distancia(float ax, float ay, float bx, float by) {
        float dx = ax - bx;
        float dy = ay - by;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
}
