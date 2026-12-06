package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import proyecto02progra02.Juego;
import proyecto02progra02.i18n.Textos;

public class PantallaMenu extends PantallaBase {
    public PantallaMenu(Juego juego) {
        super(juego);
    }

    @Override
    protected String fondo() {
        return "FondoJuego_01.jpg";
    }

    @Override
    protected void construir() {
        boolean en = Textos.esIngles();
        Table raiz = new Table();
        raiz.setFillParent(true);
        stage.addActor(raiz);

        Table panel = panelOscuro();
        panel.pad(50, 40, 50, 40);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(680, 680f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(70).row();

        agregar(panel, en ? "buttonplay_01.png" : "botonjugar_01.png", en ? 400 : 400,
                () -> juego.navegador.ir(new PantallaPartidas(juego)));
        agregar(panel, en ? "buttonstats_01.png" : "botonesta_01.png", en ? 350 : 400,
                () -> juego.navegador.ir(new PantallaEstadisticas(juego)));
        agregar(panel, en ? "buttonranking_01.png" : "botonranking_01.png", en ? 350 : 380,
                () -> juego.navegador.ir(new PantallaRanking(juego)));
        agregar(panel, en ? "buttonsettings_01.png" : "botonconfig_01.png", en ? 350 : 350,
                () -> juego.navegador.ir(new PantallaConfiguracion(juego)));
        agregar(panel, en ? "buttonlogout_01.png" : "botoncerrarses_01.png", en ? 340 : 360,
                juego::cerrarSesion);

        Table pie = new Table();
        pie.add(insignia(t("puntuacion", juego.getSesion().getEstadisticas().getPuntajeGeneral())))
                .expandX().left().bottom();
        TextureRegion salir = rec.recorte(en ? "buttonexit_01.png" : "botonsalir_01.png");
        pie.add(botonImagen(salir, en ? 190 : 220, juego::salir)).right().bottom();
        panel.add(pie).width(856).padTop(50).expandY().bottom();
        raiz.add(panel).width(936).height(1700).expand().center();
    }

    private void agregar(Table panel, String imagen, float ancho, Runnable accion) {
        TextureRegion r = rec.recorte(imagen);
        float alto = ancho * r.getRegionHeight() / r.getRegionWidth();
        panel.add(botonImagen(r, ancho, accion)).size(ancho, alto).padBottom(34).row();
    }

    @Override
    protected boolean alRegresar() {
        return false;
    }
}
