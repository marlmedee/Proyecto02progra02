package proyecto02progra02.juego.niveles;

import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.elementos.Ancla;
import proyecto02progra02.juego.elementos.Estrella;
import proyecto02progra02.juego.elementos.Plataforma;

public class Nivel1 extends NivelBase {
    public Nivel1() {
        super(1);
    }

    @Override
    public float getTiempoLimite() {
        return 90;
    }

    @Override
    public int getMaxEstrellas() {
        return 1;
    }

    @Override
    public String getFondo() {
        return "FondoJuego_001.jpg";
    }

    @Override
    public void construir(CutTheRope j) {
        Plataforma caja = new Plataforma(552, 70, 330, PROP_CAJA_OSCURA, "caja_01.png", true);
        j.agregar(caja);
        j.crearPersonaje(552, caja.getTope());
        j.crearBolaNavidad(540, 1080, "Bola_01.png");
        j.atar(new Ancla(540, 1560, Ancla.Tipo.MONO), 1.0f);
        j.agregar(new Estrella(540, 790));
    }
}
