package proyecto02progra02.juego.fisica;

public class Particula {
    public float x, y;
    public float px, py;
    public float invMasa;
    public boolean fija;

    public Particula(float x, float y, float invMasa) {
        this.x = x;
        this.y = y;
        this.px = x;
        this.py = y;
        this.invMasa = invMasa;
    }

    public void integrar(float ax, float ay, float dt, float amortiguacion) {
        if (fija) {
            px = x;
            py = y;
            return;
        }
        float vx = (x - px) * amortiguacion;
        float vy = (y - py) * amortiguacion;
        px = x;
        py = y;
        x += vx + ax * dt * dt;
        y += vy + ay * dt * dt;
    }

    public void mover(float nx, float ny) {
        x = nx;
        y = ny;
    }

    public void colocar(float nx, float ny) {
        x = px = nx;
        y = py = ny;
    }

    public float velX(float dt) {
        return (x - px) / dt;
    }

    public float velY(float dt) {
        return (y - py) / dt;
    }

    public void setVelocidad(float vx, float vy, float dt) {
        px = x - vx * dt;
        py = y - vy * dt;
    }
}
