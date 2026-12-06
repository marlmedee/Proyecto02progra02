package proyecto02progra02.juego.niveles;

import proyecto02progra02.juego.CutTheRope;

public abstract class NivelBase {
    protected static final float PROP_CAJA_MADERA = 740f / 1415f;
    protected static final float PROP_CAJA_OSCURA = 784f / 1169f;
    protected static final float PROP_REPISA = 257f / 2439f;
    protected static final float GROSOR_TABLA = 100f;

    private final int numero;

    protected NivelBase(int numero) {
        this.numero = numero;
    }

    public int getNumero() {
        return numero;
    }

    public String getMusica() {
        return "nivel_0" + numero + ".mp3";
    }

    public abstract float getTiempoLimite();

    public abstract int getMaxEstrellas();

    public abstract String getFondo();
    public String getClaveDificultad() {
        return "dificultad" + numero;
    }

    public abstract void construir(CutTheRope juego);

    public static int crearMaxEstrellas(int numero) {
        return crear(numero).getMaxEstrellas();
    }

    public static NivelBase crear(int numero) {
        switch (numero) {
            case 1:
                return new Nivel1();
            case 2:
                return new Nivel2();
            case 3:
                return new Nivel3();
            case 4:
                return new Nivel4();
            default:
                return new Nivel5();
        }
    }
}
