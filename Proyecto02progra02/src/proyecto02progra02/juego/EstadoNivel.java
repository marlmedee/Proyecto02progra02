package proyecto02progra02.juego;

public class EstadoNivel {
    public enum Fase {
        JUGANDO, PERDIENDO_VIDA, REINICIANDO, VICTORIA, DERROTA_VIDAS, DERROTA_TIEMPO
    }

    private Fase fase = Fase.JUGANDO;
    private float tiempoFase;
    private int vidas;
    private final int vidasIniciales;
    private int fallos;
    private int estrellas;
    private final int maxEstrellas;
    private final float tiempoLimite;
    private float tiempoRestante;
    private float tiempoUsado;
    private int cortes;

    public EstadoNivel(int vidas, int maxEstrellas, float tiempoLimite) {
        this.vidas = vidas;
        this.vidasIniciales = vidas;
        this.maxEstrellas = maxEstrellas;
        this.tiempoLimite = tiempoLimite;
        this.tiempoRestante = tiempoLimite;
    }

    public synchronized Fase getFase() {
        return fase;
    }

    public synchronized void setFase(Fase f) {
        fase = f;
        tiempoFase = 0;
    }

    public synchronized float avanzarTiempoFase(float dt) {
        tiempoFase += dt;
        return tiempoFase;
    }

    public synchronized float getTiempoFase() {
        return tiempoFase;
    }

    public synchronized int getVidas() {
        return vidas;
    }

    public synchronized int getVidasIniciales() {
        return vidasIniciales;
    }

    public synchronized int perderVida() {
        vidas = Math.max(0, vidas - 1);
        fallos++;
        return vidas;
    }

    public synchronized int getFallos() {
        return fallos;
    }

    public synchronized int getEstrellas() {
        return estrellas;
    }

    public synchronized void sumarEstrella() {
        estrellas = Math.min(maxEstrellas, estrellas + 1);
    }

    public synchronized void reiniciarEstrellas() {
        estrellas = 0;
    }

    public int getMaxEstrellas() {
        return maxEstrellas;
    }

    public float getTiempoLimite() {
        return tiempoLimite;
    }

    public synchronized float getTiempoRestante() {
        return tiempoRestante;
    }

    public synchronized float getTiempoUsado() {
        return tiempoUsado;
    }

    public synchronized float descontarTiempo(float dt) {
        tiempoRestante = Math.max(0, tiempoRestante - dt);
        tiempoUsado += dt;
        return tiempoRestante;
    }

    public synchronized int getCortes() {
        return cortes;
    }

    public synchronized void sumarCorte() {
        cortes++;
    }

    public synchronized void reiniciarTodo() {
        vidas = vidasIniciales;
        fallos = 0;
        estrellas = 0;
        tiempoRestante = tiempoLimite;
        tiempoUsado = 0;
        cortes = 0;
        fase = Fase.JUGANDO;
        tiempoFase = 0;
    }

    public synchronized int calcularPuntaje() {
        return estrellas * 1000 + (int) tiempoRestante * 10 + vidas * 250;
    }

    public synchronized int puntajeEnVivo() {
        return estrellas * 1000;
    }
}
