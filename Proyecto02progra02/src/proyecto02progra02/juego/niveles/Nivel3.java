package proyecto02progra02.juego.niveles;

import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.elementos.Ancla;
import proyecto02progra02.juego.elementos.Estrella;
import proyecto02progra02.juego.elementos.Plataforma;
import proyecto02progra02.juego.elementos.Tabla;

public class Nivel3 extends NivelBase {
    public Nivel3() {
        super(3);
    }

    @Override
    public float getTiempoLimite() {
        return 85;
    }

    @Override
    public int getMaxEstrellas() {
        return 3;
    }

    @Override
    public String getFondo() {
        return "FondoJuego_001.jpg";
    }

    @Override
    public void construir(CutTheRope j) {
        Plataforma caja = new Plataforma(846, 70, 300, PROP_CAJA_OSCURA, "caja_01.png", true);
        j.agregar(caja);
        j.crearPersonaje(846, caja.getTope());
        j.crearBolaNavidad(360, 1296, "Bola_01.png");
        j.atar(new Ancla(192, 1536, Ancla.Tipo.MONO), 1.0f);
        j.atar(new Ancla(595, 1560, Ancla.Tipo.MONO), 1.0f);
        j.atar(new Ancla(883, 1488, Ancla.Tipo.MONO), 1.0f);
        j.agregar(new Estrella(542, 1250));
        j.agregar(new Estrella(749, 1120));
        j.agregar(new Estrella(846, 760));
        j.agregar(new Tabla(210, 924, 330, GROSOR_TABLA, false));
        j.agregar(new Tabla(530, 924, 330, GROSOR_TABLA, false));
        j.agregar(new Tabla(650, 770, 320, GROSOR_TABLA, true));
    }
}
