package proyecto02progra02.juego.fisica;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Cuerda {
    private static final float LARGO_SEGMENTO = 28f;

    private final NodoCuerda ancla; 
    private final Particula bola;
    private final float longitud;
    private final float largoEnlace;
    private boolean cortada;
    private float desvanecer = 1f;
    public Cuerda(Particula anclaP, Particula bola, float holgura) {
        this.bola = bola;
        float dx = bola.x - anclaP.x;
        float dy = bola.y - anclaP.y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        this.longitud = dist * holgura;
        int segmentos = Math.max(4, Math.round(longitud / LARGO_SEGMENTO));
        this.largoEnlace = longitud / segmentos;

        anclaP.fija = true;
        anclaP.invMasa = 0;
        ancla = new NodoCuerda(anclaP);
        NodoCuerda actual = ancla;
        for (int i = 1; i < segmentos; i++) {
            float t = i / (float) segmentos;
            float comba = (holgura - 1f) * dist * 0.9f * (float) Math.sin(Math.PI * t);
            Particula p = new Particula(anclaP.x + dx * t, anclaP.y + dy * t - comba, 1f);
            actual.siguiente = new NodoCuerda(p);
            actual = actual.siguiente;
        }
        actual.siguiente = new NodoCuerda(bola);
    }

    public NodoCuerda getAncla() {
        return ancla;
    }

    public boolean estaCortada() {
        return cortada;
    }

    public float getLongitud() {
        return longitud;
    }

    public float getDesvanecer() {
        return desvanecer;
    }

    public void moverAncla(float x, float y) {
        ancla.p.colocar(x, y);
    }

    public void integrar(float gx, float gy, float dt) {
        NodoCuerda n = ancla.siguiente;
        while (n != null && n.p != bola) {
            n.p.integrar(gx, gy, dt, 0.985f);
            n = n.siguiente;
        }
    }

    public void resolver() {
        NodoCuerda a = ancla;
        while (a.siguiente != null) {
            NodoCuerda b = a.siguiente;
            if (!a.enlaceCortado && !(cortada && b.p == bola)) {
                restringir(a.p, b.p, largoEnlace);
            }
            a = b;
        }
    }

    private static void restringir(Particula a, Particula b, float largo) {
        float dx = b.x - a.x;
        float dy = b.y - a.y;
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        if (d < 1e-4f) {
            return;
        }
        float w = a.invMasa + b.invMasa;
        if (w <= 0) {
            return;
        }
        float dif = (d - largo) / (d * w);
        if (!a.fija) {
            a.x += dx * dif * a.invMasa;
            a.y += dy * dif * a.invMasa;
        }
        if (!b.fija) {
            b.x -= dx * dif * b.invMasa;
            b.y -= dy * dif * b.invMasa;
        }
    }

    public void restringirLongitud() {
        if (cortada) {
            return;
        }
        float dx = bola.x - ancla.p.x;
        float dy = bola.y - ancla.p.y;
        float d = (float) Math.sqrt(dx * dx + dy * dy);
        if (d > longitud && d > 1e-4f) {
            float k = longitud / d;
            bola.x = ancla.p.x + dx * k;
            bola.y = ancla.p.y + dy * k;
        }
    }
    public NodoCuerda buscarCruce(float x1, float y1, float x2, float y2) {
        if (cortada) {
            return null;
        }
        NodoCuerda a = ancla;
        while (a.siguiente != null) {
            NodoCuerda b = a.siguiente;
            if (!a.enlaceCortado && segmentosCruzan(x1, y1, x2, y2, a.p.x, a.p.y, b.p.x, b.p.y)) {
                return a;
            }
            a = b;
        }
        return null;
    }

    public int cortar(NodoCuerda nodo) {
        nodo.enlaceCortado = true;
        cortada = true;
        return propagarCorte(nodo.siguiente);
    }

    public int propagarCorte(NodoCuerda nodo) {
        if (nodo == null || nodo.p == bola) {
            return 0;
        }
        nodo.suelto = true;
        return 1 + propagarCorte(nodo.siguiente);
    }

    public int contarConectados(NodoCuerda nodo) {
        if (nodo == null || nodo.siguiente == null || nodo.enlaceCortado) {
            return 0;
        }
        return 1 + contarConectados(nodo.siguiente);
    }

    public void actualizarDesvanecer(float dt) {
        if (cortada && desvanecer > 0) {
            desvanecer = Math.max(0, desvanecer - dt * 1.6f);
        }
    }

    public boolean terminoDeDesvanecer() {
        return cortada && desvanecer <= 0;
    }

    public void dibujar(SpriteBatch batch, TextureRegion pixel) {
        float alfa = desvanecer;
        if (alfa <= 0) {
            return;
        }
        Color previo = batch.getColor().cpy();
        NodoCuerda a = ancla;
        batch.setColor(0, 0, 0, 0.25f * alfa);
        while (a.siguiente != null) {
            NodoCuerda b = a.siguiente;
            if (!a.enlaceCortado && !(cortada && b.p == bola)) {
                linea(batch, pixel, a.p.x + 4, a.p.y - 4, b.p.x + 4, b.p.y - 4, 9);
            }
            a = b;
        }
        a = ancla;
        batch.setColor(1f, 0.98f, 0.94f, alfa);
        while (a.siguiente != null) {
            NodoCuerda b = a.siguiente;
            if (!a.enlaceCortado && !(cortada && b.p == bola)) {
                linea(batch, pixel, a.p.x, a.p.y, b.p.x, b.p.y, 8);
            }
            a = b;
        }
        batch.setColor(previo);
    }

    private static void linea(SpriteBatch batch, TextureRegion pixel, float x1, float y1, float x2, float y2, float grosor) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float largo = (float) Math.sqrt(dx * dx + dy * dy) + grosor * 0.5f;
        float ang = (float) Math.toDegrees(Math.atan2(dy, dx));
        batch.draw(pixel, x1, y1 - grosor / 2, 0, grosor / 2, largo, grosor, 1, 1, ang);
    }

    static boolean segmentosCruzan(float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy) {
        float d1 = orientacion(cx, cy, dx, dy, ax, ay);
        float d2 = orientacion(cx, cy, dx, dy, bx, by);
        float d3 = orientacion(ax, ay, bx, by, cx, cy);
        float d4 = orientacion(ax, ay, bx, by, dx, dy);
        return ((d1 > 0 && d2 < 0) || (d1 < 0 && d2 > 0)) && ((d3 > 0 && d4 < 0) || (d3 < 0 && d4 > 0));
    }

    private static float orientacion(float ax, float ay, float bx, float by, float cx, float cy) {
        return (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    }
}
