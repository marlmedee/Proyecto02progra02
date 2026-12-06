package proyecto02progra02.juego.niveles;

import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.elementos.Ancla;
import proyecto02progra02.juego.elementos.Burbuja;
import proyecto02progra02.juego.elementos.Estrella;
import proyecto02progra02.juego.elementos.Picos;
import proyecto02progra02.juego.elementos.Plataforma;
import proyecto02progra02.juego.elementos.Sierra;

public class Nivel5 extends NivelBase {
    public Nivel5() {
        super(5);
    }

    @Override
    public float getTiempoLimite() {
        return 75;
    }

    @Override
    public int getMaxEstrellas() {
        return 3;
    }

    @Override
    public String getFondo() {
        return "FondoJuego_03.jpg";
    }

    @Override
    public void construir(CutTheRope j) {
        Plataforma caja = new Plataforma(756, 180, 320, PROP_CAJA_OSCURA, "caja_01.png", true);
        caja.setTinte(0.42f, 0.47f, 0.58f);
        j.agregar(caja);
        j.crearPersonaje(756, caja.getTope());
        j.agregar(new Picos(290, 180, 580));
        j.agregar(new Picos(1010, 180, 150));
        j.crearBolaNavidad(343, 1308, "Bola_04.png");
        j.atar(new Ancla(125, 1524, Ancla.Tipo.CLAVO), 1.0f);
        j.atar(new Ancla(540, 1608, Ancla.Tipo.CLAVO), 1.0f);
        j.atar(new Ancla(132, 1068, Ancla.Tipo.CLAVO), 1.0f);
        j.agregar(new Estrella(533, 1253));
        j.agregar(new Estrella(744, 1133));
        j.agregar(new Estrella(816, 1700));
        j.agregar(new Burbuja(809, 924));
        j.agregar(new Sierra(900, 1483, 200, 2.4f, 0f));
        j.agregar(new Sierra(738, 751, 300, 4.0f, 1.6f));
    }
}
