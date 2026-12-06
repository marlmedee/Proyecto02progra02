package proyecto02progra02.juego.fisica;

public class NodoCuerda {
    public final Particula p;
    public NodoCuerda siguiente;
    public boolean enlaceCortado;
    public boolean suelto;

    public NodoCuerda(Particula p) {
        this.p = p;
    }
}
