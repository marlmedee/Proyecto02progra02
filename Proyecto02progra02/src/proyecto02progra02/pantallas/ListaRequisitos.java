package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import proyecto02progra02.datos.Seguridad;
import proyecto02progra02.i18n.Textos;
import proyecto02progra02.ui.Estilos;
import proyecto02progra02.ui.Recursos;

public class ListaRequisitos extends Table {
    private static final String[] CLAVES = {"req.largo", "req.mayus", "req.minus", "req.numero", "req.simbolo", "req.coinciden"};
    private final Image[] iconos = new Image[6];
    private final Label[] textos = new Label[6];
    private final TextureRegionDrawable check;
    private final TextureRegionDrawable cruz;
    private final TextField clave;
    private final TextField confirmacion;

    public ListaRequisitos(Estilos est, Recursos rec, TextField clave, TextField confirmacion) {
        this.clave = clave;
        this.confirmacion = confirmacion;
        check = new TextureRegionDrawable(rec.generada("check"));
        cruz = new TextureRegionDrawable(rec.generada("cruz"));
        setBackground(est.redondeado(Estilos.MARRON_CLARO));
        pad(16, 24, 16, 18);
        for (int i = 0; i < 6; i++) {
            iconos[i] = new Image(cruz);
            textos[i] = new Label(Textos.t(CLAVES[i]), est.skin, "chico");
            Table fila = new Table();
            fila.add(iconos[i]).size(34).padRight(10);
            fila.add(textos[i]).left();
            add(fila).left().width(370).padBottom(4);
            if (i % 2 == 1) {
                row();
            }
        }
        ChangeListener cambio = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                actualizar();
            }
        };
        clave.addListener(cambio);
        confirmacion.addListener(cambio);
        actualizar();
    }

    public final void actualizar() {
        String c = clave.getText();
        boolean[] ok = {
            Seguridad.largoMinimo(c), Seguridad.tieneMayuscula(c), Seguridad.tieneMinuscula(c),
            Seguridad.tieneNumero(c), Seguridad.tieneSimbolo(c),
            !c.isEmpty() && c.equals(confirmacion.getText())
        };
        for (int i = 0; i < 6; i++) {
            iconos[i].setDrawable(ok[i] ? check : cruz);
            iconos[i].setColor(ok[i] ? Estilos.OK : Estilos.ERROR);
            textos[i].setColor(ok[i] ? Estilos.OK : new Color(1f, 0.85f, 0.8f, 1f));
        }
    }
}
