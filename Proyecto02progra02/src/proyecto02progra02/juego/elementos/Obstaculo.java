package proyecto02progra02.juego.elementos;

import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.fisica.Particula;

public abstract class Obstaculo extends ElementoJuego {
    protected float ancho;
    protected float alto;
    protected final boolean solido;

    protected Obstaculo(float x, float y, float ancho, float alto, boolean solido) {
        super(x, y);
        this.ancho = ancho;
        this.alto = alto;
        this.solido = solido;
    }

    @Override
    public void interactuar(BolaNavidad c, CutTheRope juego) {
        if (solido && c.isVisible()) {
            rebotar(c.getParticula(), BolaNavidad.RADIO * 0.92f, x, y, ancho, alto, 0.25f);
        }
    }

    public static boolean rebotar(Particula p, float radio, float cx, float cy, float w, float h, float rebote) {
        float minX = cx - w / 2, maxX = cx + w / 2;
        float minY = cy - h / 2, maxY = cy + h / 2;
        float qx = Math.max(minX, Math.min(p.x, maxX));
        float qy = Math.max(minY, Math.min(p.y, maxY));
        float dx = p.x - qx;
        float dy = p.y - qy;
        float d2 = dx * dx + dy * dy;
        if (d2 >= radio * radio) {
            return false;
        }
        float nx, ny, pen;
        if (d2 > 1e-6f) {
            float d = (float) Math.sqrt(d2);
            nx = dx / d;
            ny = dy / d;
            pen = radio - d;
        } else {
            float izq = p.x - minX, der = maxX - p.x, aba = p.y - minY, arr = maxY - p.y;
            float m = Math.min(Math.min(izq, der), Math.min(aba, arr));
            if (m == izq) {
                nx = -1; ny = 0;
            } else if (m == der) {
                nx = 1; ny = 0;
            } else if (m == aba) {
                nx = 0; ny = -1;
            } else {
                nx = 0; ny = 1;
            }
            pen = m + radio;
        }
        float vx = p.x - p.px;
        float vy = p.y - p.py;
        p.x += nx * pen;
        p.y += ny * pen;
        float vn = vx * nx + vy * ny;
        if (vn < 0) {
            vx -= (1 + rebote) * vn * nx;
            vy -= (1 + rebote) * vn * ny;
            vx *= 0.97f;
            vy *= 0.97f;
        }
        p.px = p.x - vx;
        p.py = p.y - vy;
        return true;
    }

    protected float distanciaRect(float px, float py) {
        float qx = Math.max(x - ancho / 2, Math.min(px, x + ancho / 2));
        float qy = Math.max(y - alto / 2, Math.min(py, y + alto / 2));
        return distancia(px, py, qx, qy);
    }
}
