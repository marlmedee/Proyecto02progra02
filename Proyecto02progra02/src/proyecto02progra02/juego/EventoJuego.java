package proyecto02progra02.juego;

public class EventoJuego {
    public enum Tipo {
        CORTE,
        TOQUE,
        ESTRELLA,
        BURBUJA_ATRAPA,
        CHOQUE_SIERRA,
        CHOQUE_PICOS,
        FUERA_PANTALLA,
        ATASCADO,
        VICTORIA,
        TIEMPO_AGOTADO
    }

    public final Tipo tipo;
    public final float x1, y1, x2, y2;
    public final Object origen;

    public EventoJuego(Tipo tipo) {
        this(tipo, 0, 0, 0, 0, null);
    }

    public EventoJuego(Tipo tipo, Object origen) {
        this(tipo, 0, 0, 0, 0, origen);
    }

    public EventoJuego(Tipo tipo, float x1, float y1, float x2, float y2, Object origen) {
        this.tipo = tipo;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.origen = origen;
    }
}
