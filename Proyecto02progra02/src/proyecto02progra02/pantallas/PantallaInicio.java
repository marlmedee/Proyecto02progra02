package proyecto02progra02.pantallas;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import proyecto02progra02.Juego;
import proyecto02progra02.datos.GestorArchivos;
import proyecto02progra02.i18n.Textos;

public class PantallaInicio extends PantallaBase {
    public PantallaInicio(Juego juego) {
        super(juego);
    }

    @Override
    protected String fondo() {
        return "FondoJuego_01.jpg";
    }

    @Override
    protected void construir() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        stage.addActor(raiz);

        Table idioma = new Table();
        TextButton es = boton(t("idioma.es"), "opcion", () -> cambiarIdioma("es"));
        TextButton en = boton(t("idioma.en"), "opcion", () -> cambiarIdioma("en"));
        es.setProgrammaticChangeEvents(false);
        en.setProgrammaticChangeEvents(false);
        es.setChecked(!Textos.esIngles());
        en.setChecked(Textos.esIngles());
        idioma.add(es).height(84).padRight(12);
        idioma.add(en).height(84);
        raiz.add(idioma).expandX().right().pad(40, 0, 0, 50).row();

        Table panel = panelOscuro();
        panel.pad(70, 60, 80, 60);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(680, 680f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(150).row();
        panel.add(boton(t("iniciarSesion"), "marron", () -> juego.navegador.ir(new PantallaLogin(juego, null))))
                .size(640, 124).padBottom(60).row();
        panel.add(boton(t("registrarse"), "marron", () -> juego.navegador.ir(new PantallaRegistro(juego))))
                .size(640, 124).padBottom(110).row();
        panel.add(boton(t("salir"), "rojo", juego::salir)).size(360, 110);
        raiz.add(panel).width(936).expand().top().padTop(70).row();
    }

    private void cambiarIdioma(String codigo) {
        Textos.setIdioma(codigo);
        GestorArchivos.guardarIdiomaSistema(codigo);
        reconstruir();
    }

    @Override
    protected boolean alRegresar() {
        return false;
    }
}
