package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.util.List;
import proyecto02progra02.Juego;
import proyecto02progra02.datos.GestorUsuarios;
import proyecto02progra02.ui.Estilos;

public class PantallaRanking extends PantallaBase {
    public PantallaRanking(Juego juego) {
        super(juego);
    }

    @Override
    protected String fondo() {
        return "FondoJuego_01.jpg";
    }

    @Override
    protected void construir() {
        juego.getSesion().guardarEstadisticas();
        juego.hiloGuardado.vaciarPendientes();
        List<GestorUsuarios.EntradaRanking> lista = GestorUsuarios.ranking(10);

        Table raiz = new Table();
        raiz.setFillParent(true);
        stage.addActor(raiz);
        Table panel = panelOscuro();
        panel.pad(40, 36, 40, 36);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(460, 460f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(10).row();
        panel.add(etiqueta(t("ranking"), "titulo")).padBottom(26).row();

        Table tabla = panelMarron();
        tabla.pad(26, 26, 26, 26);
        tabla.top();
        Table enc = new Table();
        enc.add(etiqueta(t("rk.puesto"), "mediano")).width(80);
        enc.add(etiqueta(t("rk.jugador"), "mediano")).width(420).left();
        enc.add(etiqueta(t("rk.niveles"), "mediano")).width(150);
        enc.add(etiqueta(t("rk.puntaje"), "mediano")).width(170).right();
        tabla.add(enc).width(828).padBottom(14).row();
        if (lista.isEmpty()) {
            tabla.add(etiqueta(t("rk.vacio"), "default")).pad(40);
        }
        String yo = juego.getSesion().getNombreUsuario();
        for (int i = 0; i < lista.size(); i++) {
            GestorUsuarios.EntradaRanking e = lista.get(i);
            boolean esYo = e.usuario.equalsIgnoreCase(yo);
            Table f = new Table();
            f.setBackground(est.redondeado(esYo ? Estilos.rgb(120, 80, 20) : (i % 2 == 0 ? Estilos.MARRON_OSCURO : Estilos.rgb(140, 80, 40))));
            f.pad(8, 14, 8, 20);
            Label pos = etiqueta(String.valueOf(i + 1), "subtitulo");
            pos.setColor(i == 0 ? Estilos.DORADO : i == 1 ? new Color(0.85f, 0.88f, 0.92f, 1) : i == 2 ? Estilos.rgb(230, 150, 90) : Color.WHITE);
            f.add(pos).width(66);
            TextureRegion av = rec.frameAvatar(e.avatar, 0);
            f.add(imagen(av, 1)).size(78 * av.getRegionWidth() / (float) av.getRegionHeight(), 78).padRight(14);
            Table nom = new Table();
            nom.add(etiqueta(e.usuario, "default")).left().row();
            nom.add(etiqueta(e.nombre + (esYo ? "  " + t("rk.tu") : ""), "chico")).left();
            f.add(nom).width(330).left();
            f.add(etiqueta(String.valueOf(e.niveles), "default")).width(150);
            Label p = etiqueta(String.valueOf(e.puntaje), "etiqueta");
            p.setColor(Estilos.DORADO);
            f.add(p).expandX().right();
            tabla.add(f).width(828).height(108).padBottom(8).row();
        }
        panel.add(tabla).width(880).expandY().fillY().row();
        panel.add(boton(t("volver"), "marron", juego.navegador::regresar)).height(104).left().padTop(24);
        raiz.add(panel).width(950).height(1820).expand().center();
    }
}
