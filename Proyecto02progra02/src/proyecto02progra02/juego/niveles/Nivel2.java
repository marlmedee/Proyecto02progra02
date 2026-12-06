package proyecto02progra02.juego.niveles;

import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.elementos.Ancla;
import proyecto02progra02.juego.elementos.Estrella;
import proyecto02progra02.juego.elementos.Plataforma;
import proyecto02progra02.juego.elementos.Tabla;

public class Nivel2 extends NivelBase {
    public Nivel2() {
        super(2);
    }

    @Override
    public float getTiempoLimite() {
        return 90;
    }

    @Override
    public int getMaxEstrellas() {
        return 2;
    }

    @Override
    public String getFondo() {
        return "FondoJuego_001.jpg";
    }

    @Override
    public void construir(CutTheRope j) {
        Plataforma caja = new Plataforma(250, 70, 330, PROP_CAJA_OSCURA, "caja_01.png", true);
        j.agregar(caja);
        j.crearPersonaje(250, caja.getTope());
        j.crearBolaNavidad(516, 1056, "Bola_06.png");
        j.atar(new Ancla(204, 1560, Ancla.Tipo.MONO), 1.0f);
        j.atar(new Ancla(773, 1404, Ancla.Tipo.MONO), 1.0f);
        j.agregar(new Estrella(204, 1020));
        j.agregar(new Estrella(215, 700));
        j.agregar(new Tabla(715, 690, 480, GROSOR_TABLA, false));
    }
}
