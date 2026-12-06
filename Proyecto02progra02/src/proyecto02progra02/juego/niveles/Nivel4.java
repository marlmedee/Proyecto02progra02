package proyecto02progra02.juego.niveles;

import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.elementos.Ancla;
import proyecto02progra02.juego.elementos.Burbuja;
import proyecto02progra02.juego.elementos.Estrella;
import proyecto02progra02.juego.elementos.Plataforma;
import proyecto02progra02.juego.elementos.TablaMovil;

public class Nivel4 extends NivelBase {
    public Nivel4() {
        super(4);
    }

    @Override
    public float getTiempoLimite() {
        return 80;
    }

    @Override
    public int getMaxEstrellas() {
        return 3;
    }

    @Override
    public String getFondo() {
        return "FondoJuego_04.jpg";
    }

    @Override
    public void construir(CutTheRope j) {
        Plataforma repisa = new Plataforma(820, 1560, 800, PROP_REPISA, "repisa_02.png", false);
        j.agregar(repisa);
        j.crearPersonaje(600, repisa.getTope());
        j.crearBolaNavidad(576, 640, "Bola_07.png");
        j.atar(new Ancla(185, 690, Ancla.Tipo.MONO), 1.04f);
        j.atar(new Ancla(905, 670, Ancla.Tipo.MONO), 1.04f);
        j.agregar(new Estrella(580, 1290));
        j.agregar(new Estrella(580, 930));
        j.agregar(new Estrella(580, 400));
        j.agregar(new Burbuja(580, 225));
        j.agregar(new TablaMovil(600, 1100, 330, GROSOR_TABLA, 300, 4.5f, 0f));
    }
}
