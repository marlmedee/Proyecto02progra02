package proyecto02progra02.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import java.util.HashMap;
import java.util.Map;

public class Recursos implements Disposable {
    public static final String IMG = "assets/img/";
    public static final String GEN = "assets/gen/";

    private final Map<String, Texture> texturas = new HashMap<>();
    private final Map<String, TextureRegion> regiones = new HashMap<>();
    private final Map<String, TextureRegion> recortes = new HashMap<>();
    private TextureRegion pixel;

    public Texture textura(String ruta) {
        Texture t = texturas.get(ruta);
        if (t == null) {
            t = new Texture(Gdx.files.internal(ruta), true);
            filtrar(t);
            texturas.put(ruta, t);
        }
        return t;
    }

    private static void filtrar(Texture t) {
        t.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
        t.setWrap(Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge);
    }

    public TextureRegion region(String nombre) {
        TextureRegion r = regiones.get(nombre);
        if (r == null) {
            r = new TextureRegion(textura(IMG + nombre));
            regiones.put(nombre, r);
        }
        return r;
    }

    public TextureRegion recorte(String nombre) {
        TextureRegion r = recortes.get(nombre);
        if (r == null) {
            String ruta = IMG + nombre;
            Pixmap pm = new Pixmap(Gdx.files.internal(ruta));
            int minX = pm.getWidth(), minY = pm.getHeight(), maxX = -1, maxY = -1;
            boolean conAlfa = pm.getFormat() == Pixmap.Format.RGBA8888 || pm.getFormat() == Pixmap.Format.RGBA4444
                    || pm.getFormat() == Pixmap.Format.LuminanceAlpha || pm.getFormat() == Pixmap.Format.Alpha;
            if (conAlfa) {
                for (int y = 0; y < pm.getHeight(); y++) {
                    for (int x = 0; x < pm.getWidth(); x++) {
                        if ((pm.getPixel(x, y) & 0xff) > 20) {
                            if (x < minX) minX = x;
                            if (x > maxX) maxX = x;
                            if (y < minY) minY = y;
                            if (y > maxY) maxY = y;
                        }
                    }
                }
            }
            Texture t = texturas.get(ruta);
            if (t == null) {
                t = new Texture(pm, true);
                filtrar(t);
                texturas.put(ruta, t);
            }
            if (maxX < 0) {
                r = new TextureRegion(t);
            } else {
                r = new TextureRegion(t, minX, minY, maxX - minX + 1, maxY - minY + 1);
            }
            pm.dispose();
            recortes.put(nombre, r);
        }
        return r;
    }

    public TextureRegion generada(String nombre) {
        String clave = "gen:" + nombre;
        TextureRegion r = regiones.get(clave);
        if (r == null) {
            r = new TextureRegion(textura(GEN + nombre + ".png"));
            regiones.put(clave, r);
        }
        return r;
    }

    public TextureRegion pixel() {
        if (pixel == null) {
            Texture t = textura(GEN + "blanco.png");
            t.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            pixel = new TextureRegion(t, 1, 1, 2, 2);
        }
        return pixel;
    }

    public static final int AVATARES = 7;

    public static String archivoAvatar(int avatar, int cuadro) {
        int color = Math.max(0, Math.min(AVATARES - 1, avatar)) + 1;
        String base = "chico_0" + color;
        return cuadro == 0 ? base + ".png" : base + (cuadro + 1) + ".png";
    }

    public TextureRegion frameAvatar(int avatar, int cuadro) {
        return recorte(archivoAvatar(avatar, cuadro));
    }

    public void dibujarFondo(SpriteBatch b, String nombre, float ancho, float alto) {
        TextureRegion t = region(nombre);
        float escala = Math.max(ancho / t.getRegionWidth(), alto / t.getRegionHeight());
        float w = t.getRegionWidth() * escala;
        float h = t.getRegionHeight() * escala;
        b.draw(t, (ancho - w) / 2, (alto - h) / 2, w, h);
    }

    @Override
    public void dispose() {
        for (Texture t : texturas.values()) {
            t.dispose();
        }
        texturas.clear();
        regiones.clear();
        recortes.clear();
        pixel = null;
    }
}
