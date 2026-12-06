package proyecto02progra02.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import proyecto02progra02.estructuras.ColaSincronizada;

public class ColaMensajes {
    private static final float DURACION = 2.2f;

    private final ColaSincronizada<String> cola = new ColaSincronizada<>();
    private final GlyphLayout layout = new GlyphLayout();
    private String actual;
    private float tiempo;

    public void mostrar(String texto) {
        cola.encolar(texto);
    }

    public void vaciar() {
        cola.vaciar();
        actual = null;
    }

    public void dibujar(SpriteBatch b, Estilos e, float dt, float anchoVirtual, float altoVirtual) {
        if (actual == null) {
            actual = cola.intentarDesencolar();
            tiempo = 0;
            if (actual == null) {
                return;
            }
        }
        tiempo += dt;
        if (tiempo > DURACION) {
            actual = null;
            return;
        }
        float alfa = Math.min(1, Math.min(tiempo / 0.25f, (DURACION - tiempo) / 0.35f));
        float sube = (1 - Math.min(1, tiempo / 0.25f)) * 40;
        BitmapFont f = e.f42;
        layout.setText(f, actual, Color.WHITE, anchoVirtual - 220, Align.center, true);
        float w = Math.max(400, layout.width + 90);
        float h = layout.height + 70;
        float x = (anchoVirtual - w) / 2;
        float y = altoVirtual - 300 - h + sube;
        Drawable fondo = e.redondeado(0.08f, 0.05f, 0.04f, 0.86f * alfa);
        fondo.draw(b, x, y, w, h);
        b.setColor(1f, 0.8f, 0.25f, 0.9f * alfa);
        b.draw(e.pixelRegion(), x + 30, y + 6, w - 60, 6);
        b.setColor(Color.WHITE);
        f.setColor(1, 1, 1, alfa);
        f.draw(b, layout, x + (w - layout.width) / 2 - (anchoVirtual - 220 - layout.width) / 2, y + h - 35);
        f.setColor(Color.WHITE);
    }
}
