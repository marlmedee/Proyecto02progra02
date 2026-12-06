package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import proyecto02progra02.Juego;
import proyecto02progra02.datos.GestorUsuarios;
import proyecto02progra02.datos.Partida;
import proyecto02progra02.ui.Estilos;

public class PantallaPartidas extends PantallaBase {
    private enum Modo {
        NORMAL, CONTINUAR, ELIMINAR
    }

    private Modo modo = Modo.NORMAL;
    private Partida[] partidas;

    public PantallaPartidas(Juego juego) {
        super(juego);
    }

    @Override
    protected String fondo() {
        return "FondoJuego_01.jpg";
    }

    @Override
    protected void construir() {
        partidas = GestorUsuarios.listarPartidas(juego.getSesion().getNombreUsuario());
        Table raiz = new Table();
        raiz.setFillParent(true);
        stage.addActor(raiz);

        Table panel = panelOscuro();
        panel.pad(44, 40, 44, 40);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(520, 520f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(16).row();
        panel.add(etiqueta(t("jugar"), "titulo")).padBottom(26).row();

        Table opciones = new Table();
        TextButton nueva = boton(t("nuevaPartida"), "verde", this::nuevaPartida);
        TextButton continuar = boton(t("continuar"), "marron", () -> cambiarModo(Modo.CONTINUAR));
        TextButton eliminar = boton(t("eliminarPartida"), "rojo", () -> cambiarModo(Modo.ELIMINAR));
        opciones.add(nueva).height(112).colspan(2).fillX().padBottom(20).row();
        opciones.add(continuar).height(104).width(410).padRight(20);
        opciones.add(eliminar).height(104).width(410);
        if (modo == Modo.CONTINUAR) {
            continuar.setBackground(est.redondeado(Estilos.rgb(220, 140, 70)));
        } else if (modo == Modo.ELIMINAR) {
            eliminar.setBackground(est.redondeado(Estilos.rgb(255, 70, 50)));
        }
        panel.add(opciones).width(840).padBottom(24).row();

        String claveModo = modo == Modo.CONTINUAR ? "modo.continuar" : modo == Modo.ELIMINAR ? "modo.eliminar" : "modo.normal";
        Label lm = etiqueta(t(claveModo), "mediano");
        if (modo != Modo.NORMAL) {
            lm.setColor(Estilos.DORADO);
        }
        panel.add(lm).padBottom(16).row();

        for (int i = 0; i < 3; i++) {
            panel.add(tarjeta(i)).width(840).height(200).padBottom(18).row();
        }
        panel.add(boton(t("volver"), "marron", juego.navegador::regresar)).height(104).left().padTop(14);
        raiz.add(panel).width(936).expand().center();
    }

    private Table tarjeta(int i) {
        Partida p = partidas[i];
        Table t = new Table();
        boolean activa = p != null && modo != Modo.NORMAL;
        Color fondo = p == null ? new Color(0.35f, 0.22f, 0.13f, 0.75f) : Estilos.MARRON;
        if (activa) {
            fondo = modo == Modo.ELIMINAR ? Estilos.rgb(170, 45, 30) : Estilos.rgb(196, 129, 82);
        }
        t.setBackground(est.redondeado(fondo));
        t.pad(18, 30, 18, 30);
        Table izq = new Table();
        izq.add(etiqueta(t("partidaN", i + 1), "subtitulo")).left().row();
        if (p == null) {
            izq.add(etiqueta(t("espacioLibre"), "default")).left();
        } else {
            izq.add(etiqueta(t("slot.fecha", fecha(p.getFechaUltimoAcceso())), "chico")).left().row();
            izq.add(etiqueta(t("slot.tiempo", duracion(p.getTiempoJugado())), "chico")).left();
        }
        t.add(izq).expandX().left();
        if (p != null) {
            Table der = new Table();
            der.add(etiqueta(t("slot.nivel", p.getNivelAlcanzado()), "mediano")).right().row();
            der.add(etiqueta(t("slot.puntaje", p.getPuntaje()), "mediano")).right().row();
            if (p.isJuegoCompletado()) {
                Label l = etiqueta(t("slot.completo"), "chico");
                l.setColor(Estilos.DORADO);
                der.add(l).right();
            }
            t.add(der).right();
        }
        if (activa) {
            t.setTouchable(Touchable.enabled);
            t.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    clic();
                    if (modo == Modo.CONTINUAR) {
                        abrir(p);
                    } else {
                        confirmarEliminar(p);
                    }
                }
            });
        }
        return t;
    }

    private void cambiarModo(Modo m) {
        boolean hay = false;
        for (Partida p : partidas) {
            hay |= p != null;
        }
        if (!hay) {
            modo = Modo.NORMAL;
            aviso(t("sinPartidas"));
            return;
        }
        modo = modo == m ? Modo.NORMAL : m;
        reconstruir();
    }

    private void nuevaPartida() {
        Partida p = GestorUsuarios.crearPartida(juego.getSesion().getNombreUsuario());
        if (p == null) {
            dialogo(t("llenas"), t("eliminar"), "rojo", () -> {
                modo = Modo.ELIMINAR;
                reconstruir();
            }, t("cancelar"), null);
            return;
        }
        juego.mensajes.mostrar(t("partidaCreada", p.getNumero()));
        abrir(p);
    }

    private void abrir(Partida p) {
        modo = Modo.NORMAL;
        juego.getSesion().setPartida(p);
        p.tocar();
        juego.getSesion().guardarPartida();
        juego.navegador.ir(new PantallaMapa(juego));
    }

    private void confirmarEliminar(Partida p) {
        dialogo(t("confirmarEliminar", p.getNumero()), t("eliminar"), "rojo", () -> {
            juego.hiloGuardado.vaciarPendientes();
            GestorUsuarios.eliminarPartida(juego.getSesion().getNombreUsuario(), p.getNumero());
            if (juego.getSesion().getPartida() != null && juego.getSesion().getPartida().getNumero() == p.getNumero()) {
                juego.getSesion().setPartida(null);
            }
            juego.mensajes.mostrar(t("partidaEliminada"));
            modo = Modo.NORMAL;
            reconstruir();
        }, t("cancelar"), null);
    }
}
