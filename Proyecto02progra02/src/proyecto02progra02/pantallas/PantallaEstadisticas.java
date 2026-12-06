package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import proyecto02progra02.Juego;
import proyecto02progra02.datos.Estadisticas;
import proyecto02progra02.datos.RegistroHistorial;
import proyecto02progra02.ui.Estilos;

public class PantallaEstadisticas extends PantallaBase {
    public PantallaEstadisticas(Juego juego) {
        super(juego);
    }

    @Override
    protected String fondo() {
        return "FondoJuego_01.jpg";
    }

    @Override
    protected void construir() {
        Estadisticas e = juego.getSesion().getEstadisticas();
        Table raiz = new Table();
        raiz.setFillParent(true);
        stage.addActor(raiz);

        Table panel = panelOscuro();
        panel.pad(40, 36, 40, 36);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(460, 460f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(10).row();
        panel.add(etiqueta(t("estadisticas"), "titulo")).padBottom(20).row();
        panel.add(insignia(null)).padBottom(24).row();

        Table datos = panelMarron();
        datos.pad(30, 40, 30, 40);
        fila(datos, t("st.partidas"), String.valueOf(e.getPartidasJugadas()));
        fila(datos, t("st.niveles"), String.valueOf(e.getNivelesCompletados()));
        fila(datos, t("st.promedio"), duracion(e.getTiempoPromedioNivel()));
        fila(datos, t("st.total"), duracion(e.getTiempoTotalJugado()));
        fila(datos, t("st.puntaje"), String.valueOf(e.getPuntajeGeneral()));
        panel.add(datos).width(880).padBottom(24).row();

        panel.add(etiqueta(t("historial"), "subtitulo")).padBottom(14).row();
        Table hist = new Table();
        hist.top();
        if (e.getHistorial().isEmpty()) {
            hist.add(etiqueta(t("sinHistorial"), "default")).pad(30);
        }
        boolean par = false;
        for (RegistroHistorial r : e.getHistorial()) {
            Table f = new Table();
            f.setBackground(est.redondeado(par ? Estilos.MARRON : Estilos.MARRON_OSCURO));
            par = !par;
            f.pad(12, 22, 14, 22);
            f.add(etiqueta(fecha(r.getFecha()), "chico")).width(260).left();
            f.add(etiqueta(t("hist.fila", r.getPartida(), r.getNivel()), "chico")).width(220).left();
            Label res = etiqueta(t("res." + r.getResultado().name()), "chico");
            res.setColor(r.getResultado() == RegistroHistorial.Resultado.GANADO ? Estilos.OK
                    : r.getResultado() == RegistroHistorial.Resultado.PERDIDO ? Estilos.ERROR : new Color(0.9f, 0.85f, 0.7f, 1));
            f.add(res).width(150).left();
            f.add(etiqueta(mmss(r.getSegundos()), "chico")).width(80).left();
            Table estrellas = new Table();
            estrellas.add(imagen(rec.recorte("estrella_01.png"), 1)).size(30, 28).padRight(6);
            estrellas.add(etiqueta(String.valueOf(r.getEstrellas()), "chico"));
            f.add(estrellas).width(80).left();
            f.add(etiqueta(String.valueOf(r.getPuntaje()), "chico")).expandX().right();
            hist.add(f).width(860).padBottom(6).row();
        }
        ScrollPane sp = new ScrollPane(hist, est.skin);
        sp.setFadeScrollBars(false);
        sp.setScrollingDisabled(true, false);
        panel.add(sp).width(880).expandY().fillY().row();
        panel.add(boton(t("volver"), "marron", juego.navegador::regresar)).height(104).left().padTop(24);
        raiz.add(panel).width(950).height(1820).expand().center();
        stage.setScrollFocus(sp);
    }

    private void fila(Table t, String nombre, String valor) {
        t.add(etiqueta(nombre, "default")).left().expandX().padBottom(12);
        Label v = etiqueta(valor, "subtitulo");
        v.setColor(Estilos.DORADO);
        t.add(v).right().padBottom(12).row();
    }
}
