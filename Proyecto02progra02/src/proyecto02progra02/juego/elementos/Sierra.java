package proyecto02progra02.juego.elementos;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.EventoJuego;
import proyecto02progra02.ui.Recursos;

public class Sierra extends Obstaculo {
    private static final float DIAMETRO = 160f;
    private final float centro;
    private final float amplitud;
    private final float velocidad;
    private final float fase;
    private float giro;

    public Sierra(float centro, float y, float amplitud, float periodo, float fase) {
        super(centro, y, DIAMETRO, DIAMETRO, false);
        this.centro = centro;
        this.amplitud = amplitud;
        this.velocidad = (float) (2 * Math.PI / periodo);
        this.fase = fase;
    }

    @Override
    public void actualizar(float dt, float tiempo) {
        x = centro + amplitud * (float) Math.sin(tiempo * velocidad + fase);
        giro -= dt * 540;
    }

    @Override
    public void interactuar(BolaNavidad c, CutTheRope juego) {
        if (c.isVisible() && !c.isGolpeado()
                && distancia(c.getX(), c.getY(), x, y) < DIAMETRO * 0.42f + BolaNavidad.RADIO * 0.8f) {
            c.setGolpeado(true);
            juego.encolar(new EventoJuego(EventoJuego.Tipo.CHOQUE_SIERRA, this));
        }
    }

    @Override
    public int capa() {
        return 3;
    }

    @Override
    public void dibujar(SpriteBatch b, Recursos r, float tiempo) {
        if (amplitud > 0) {
            TablaMovil.Guia.dibujar(b, r, centro - amplitud - 110, centro + amplitud + 110, y);
        }
        centradoRotado(b, r.generada("sierra"), x, y, DIAMETRO, 1, giro);
    }
}
