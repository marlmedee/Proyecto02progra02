package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import proyecto02progra02.Juego;
import proyecto02progra02.audio.GestorAudio;
import proyecto02progra02.datos.GestorArchivos;
import proyecto02progra02.datos.GestorUsuarios;
import proyecto02progra02.datos.Preferencias;
import proyecto02progra02.datos.Seguridad;
import proyecto02progra02.datos.Usuario;
import proyecto02progra02.hilos.HiloAudio;
import proyecto02progra02.i18n.Textos;
import proyecto02progra02.ui.Estilos;
import proyecto02progra02.ui.Recursos;

public class PantallaConfiguracion extends PantallaBase {
    private enum Pestana {
        DATOS, AVATAR, AUDIO, IDIOMA
    }

    private Pestana pestana = Pestana.DATOS;
    private int avatarElegido = -1;

    public PantallaConfiguracion(Juego juego) {
        super(juego);
    }

    @Override
    protected String fondo() {
        return "FondoJuego_01.jpg";
    }

    @Override
    protected void construir() {
        if (avatarElegido < 0) {
            avatarElegido = juego.getSesion().getUsuario().getAvatar();
        }
        Table raiz = new Table();
        raiz.setFillParent(true);
        stage.addActor(raiz);

        Table panel = panelOscuro();
        panel.pad(40, 36, 40, 36);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(460, 460f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(10).row();
        panel.add(etiqueta(t("configuracion"), "titulo")).padBottom(26).row();

        Table pestanas = new Table();
        String[] claves = {"tab.datos", "tab.avatar", "tab.audio", "tab.idioma"};
        for (Pestana p : Pestana.values()) {
            TextButton b = boton(t(claves[p.ordinal()]), "pestana", () -> {
                pestana = p;
                reconstruir();
            });
            b.setProgrammaticChangeEvents(false);
            b.setChecked(p == pestana);
            b.pad(10, 10, 14, 10);
            pestanas.add(b).width(212).height(96).padRight(p == Pestana.IDIOMA ? 0 : 8);
        }
        panel.add(pestanas).padBottom(20).row();

        Table contenido = panelMarron();
        contenido.pad(36, 36, 36, 36);
        switch (pestana) {
            case DATOS:
                datos(contenido);
                break;
            case AVATAR:
                avatar(contenido);
                break;
            case AUDIO:
                audio(contenido);
                break;
            default:
                idioma(contenido);
        }
        panel.add(contenido).width(880).expandY().fillY().row();
        panel.add(boton(t("volver"), "marron", juego.navegador::regresar)).height(104).left().padTop(26);
        raiz.add(panel).width(950).height(1820).expand().center();
    }

    private void datos(Table c) {
        Usuario u = juego.getSesion().getUsuario();
        c.defaults().left();
        c.add(etiqueta(t("usuario") + " " + u.getNombreUsuario(), "etiqueta")).row();
        c.add(etiqueta(t("fechaRegistro", fecha(u.getFechaRegistro())), "mediano")).padTop(10).row();
        String ultima = u.getSesionAnterior() == 0 ? t("primeraSesion") : fecha(u.getSesionAnterior());
        c.add(etiqueta(t("ultimaSesion", ultima), "mediano")).padTop(6).row();

        c.add(etiqueta(t("nombreCompleto"), "etiqueta")).padTop(28).row();
        TextField nombre = campo(u.getNombreCompleto());
        Table filaNombre = new Table();
        filaNombre.add(nombre).width(540).height(80).padRight(16);
        Label errNombre = etiqueta("", "error");
        filaNombre.add(boton(t("guardar"), "verdeChico", () -> {
            if (nombre.getText().trim().isEmpty()) {
                errNombre.setText(t("err.vacios"));
                return;
            }
            u.setNombreCompleto(nombre.getText().trim());
            juego.getSesion().guardarPerfil();
            errNombre.setText("");
            juego.mensajes.mostrar(t("nombreGuardado"));
        })).height(84).width(250);
        c.add(filaNombre).padTop(8).row();
        c.add(errNombre).row();

        c.add(etiqueta(t("cambiarContrasena"), "etiqueta")).padTop(14).row();
        TextField actual = campo("");
        TextField nueva = campo("");
        TextField confirmar = campo("");
        Table claves = new Table();
        claves.defaults().left();
        claves.add(etiqueta(t("contrasenaActual"), "default")).width(230);
        claves.add(campoContrasena(actual)).width(570).height(76).row();
        claves.add(etiqueta(t("contrasenaNueva"), "default")).width(230).padTop(14);
        claves.add(campoContrasena(nueva)).width(570).height(76).padTop(14).row();
        claves.add(etiqueta(t("contrasenaConfirmar"), "default")).width(230).padTop(14);
        claves.add(campoContrasena(confirmar)).width(570).height(76).padTop(14).row();
        c.add(claves).padTop(10).row();
        c.add(new ListaRequisitos(est, rec, nueva, confirmar)).width(808).padTop(14).row();
        Label errClave = etiqueta("", "error");
        Table filaBotones = new Table();
        filaBotones.add(boton(t("eliminarCuenta"), "rojoChico", this::eliminarCuenta)).height(90).expandX().left();
        filaBotones.add(boton(t("cambiar"), "verde", () -> {
            String e = cambiarContrasena(u, actual.getText(), nueva.getText(), confirmar.getText());
            if (e != null) {
                juego.sonido(HiloAudio.Efecto.FALLO);
                errClave.setText(t(e));
            } else {
                errClave.setText("");
                actual.setText("");
                nueva.setText("");
                confirmar.setText("");
                juego.mensajes.mostrar(t("contrasenaCambiada"));
            }
        })).height(90).right();
        c.add(errClave).padTop(8).row();
        c.add(filaBotones).width(808).padTop(8).expandY().bottom().row();
    }

    private String cambiarContrasena(Usuario u, String actual, String nueva, String confirmar) {
        if (actual.isEmpty() || nueva.isEmpty() || confirmar.isEmpty()) {
            return "err.vacios";
        }
        if (!Seguridad.verificar(actual, u.getSal(), u.getHashContrasena())) {
            return "err.actual";
        }
        if (!Seguridad.esValida(nueva)) {
            return "err.debil";
        }
        if (!nueva.equals(confirmar)) {
            return "err.noCoinciden";
        }
        byte[] sal = Seguridad.nuevaSal();
        u.cambiarContrasena(Seguridad.hash(nueva, sal), sal);
        juego.getSesion().guardarPerfil();
        return null;
    }

    private void eliminarCuenta() {
        String usuario = juego.getSesion().getNombreUsuario();
        dialogo(t("eliminarCuenta1"), t("eliminar"), "rojo", () ->
                dialogo(t("eliminarCuenta2", usuario), t("eliminar"), "rojo", () -> {
                    juego.hiloGuardado.vaciarPendientes();
                    GestorUsuarios.eliminarCuenta(usuario);
                    juego.mensajes.mostrar(t("cuentaEliminada"));
                    juego.descartarSesion();
                }, t("cancelar"), null), t("cancelar"), null);
    }

    private void avatar(Table c) {
        c.add(etiqueta(t("elegirAvatar"), "etiqueta")).padBottom(20).row();
        Table galeria = new Table();
        for (int i = 0; i < Recursos.AVATARES; i++) {
            final int indice = i;
            Table celda = new Table();
            boolean sel = i == avatarElegido;
            celda.setBackground(est.redondeado(sel ? Estilos.DORADO : new Color(0.3f, 0.17f, 0.08f, 0.6f)));
            TextureRegion r = rec.frameAvatar(i, 0);
            float h = 150;
            celda.add(imagen(r, 1)).size(h * r.getRegionWidth() / r.getRegionHeight(), h).pad(14);
            celda.setTouchable(Touchable.enabled);
            celda.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    clic();
                    avatarElegido = indice;
                    reconstruir();
                }
            });
            galeria.add(celda).size(190, 190).pad(8);
            if (i == 3) {
                galeria.row();
            }
        }
        c.add(galeria).row();
        c.add(etiqueta(t("vistaPrevia"), "mediano")).padTop(26).row();
        c.add(new AvatarAnimado(rec, avatarElegido)).size(330, 330).padTop(6).row();
        boolean cambiado = avatarElegido != juego.getSesion().getUsuario().getAvatar();
        TextButton conf = boton(t("confirmar"), "verde", () -> {
            juego.getSesion().getUsuario().setAvatar(avatarElegido);
            juego.getSesion().guardarPerfil();
            juego.sonido(HiloAudio.Efecto.ACIERTO);
            juego.mensajes.mostrar(t("avatarGuardado"));
            reconstruir();
        });
        conf.setDisabled(!cambiado);
        conf.setTouchable(cambiado ? Touchable.enabled : Touchable.disabled);
        c.add(conf).height(110).width(380).padTop(20).expandY().top();
    }

    private static class AvatarAnimado extends Actor {
        private final Recursos rec;
        private final int avatar;
        private float t;

        AvatarAnimado(Recursos rec, int avatar) {
            this.rec = rec;
            this.avatar = avatar;
        }

        @Override
        public void act(float delta) {
            super.act(delta);
            t += delta;
        }

        @Override
        public void draw(Batch batch, float alpha) {
            int ciclo = (int) (t / 0.16f) % 4;
            int cuadro = (int) (t / 2.4f) % 3 == 2 ? 3 : (ciclo == 3 ? 1 : ciclo);
            TextureRegion r = rec.frameAvatar(avatar, cuadro);
            float h = getHeight() * 0.92f;
            float w = h * r.getRegionWidth() / r.getRegionHeight();
            batch.setColor(1, 1, 1, alpha);
            batch.draw(r, getX() + (getWidth() - w) / 2, getY(), w, h);
        }
    }

    private void audio(Table c) {
        Preferencias p = juego.getSesion().getPreferencias();
        c.add(etiqueta(t("pistas"), "etiqueta")).left().padBottom(14).row();
        Table lista = new Table();
        lista.add().width(330);
        lista.add(etiqueta("", "chico")).width(110);
        lista.add(etiqueta(t("menu"), "chico")).width(150).padLeft(10);
        lista.add(etiqueta(t("mapa"), "chico")).width(150).padLeft(10).row();
        for (int i = 0; i < GestorAudio.PISTAS_MENU.length; i++) {
            final int indice = i;
            lista.add(etiqueta(t("pista", i + 1), "default")).left().height(86);
            boolean sonando = GestorAudio.PISTAS_MENU[i].equals(juego.audio.getPistaActual());
            TextButton prev = boton(sonando ? "■" : "▶", "marronChico", () -> {
                juego.audio.reproducir(GestorAudio.PISTAS_MENU[indice]);
                reconstruir();
            });
            prev.getLabel().setText("");
            prev.clearChildren();
            prev.add(new com.badlogic.gdx.scenes.scene2d.ui.Image(
                    est.icono(sonando ? "stop" : "play", Color.WHITE))).size(44);
            if (sonando) {
                prev.setBackground(est.redondeado(Estilos.VERDE));
            }
            lista.add(prev).size(90, 76);
            TextButton menu = boton(p.getPistaMenu() == i ? "✓" : "", "opcion", () -> {
                p.setPistaMenu(indice);
                juego.getSesion().guardarPreferencias();
                reconstruir();
            });
            menu.setProgrammaticChangeEvents(false);
            menu.setChecked(p.getPistaMenu() == i);
            menu.setText(p.getPistaMenu() == i ? t("menu") : "—");
            TextButton mapa = boton("", "opcion", () -> {
                p.setPistaMapa(indice);
                juego.getSesion().guardarPreferencias();
                reconstruir();
            });
            mapa.setProgrammaticChangeEvents(false);
            mapa.setChecked(p.getPistaMapa() == i);
            mapa.setText(p.getPistaMapa() == i ? t("mapa") : "—");
            lista.add(menu).size(150, 72).padLeft(10);
            lista.add(mapa).size(150, 72).padLeft(10).row();
        }
        c.add(lista).padBottom(40).row();
        c.add(controlesAudio()).expandY().top();
    }

    private void idioma(Table c) {
        c.add(etiqueta(t("idiomaActual"), "etiqueta")).padBottom(60).row();
        TextButton es = boton(t("idioma.es"), "opcion", () -> cambiarIdioma("es"));
        TextButton en = boton(t("idioma.en"), "opcion", () -> cambiarIdioma("en"));
        es.setProgrammaticChangeEvents(false);
        en.setProgrammaticChangeEvents(false);
        es.setChecked(!Textos.esIngles());
        en.setChecked(Textos.esIngles());
        es.getLabel().setStyle(new Label.LabelStyle(est.f72, Color.WHITE));
        en.getLabel().setStyle(new Label.LabelStyle(est.f72, Color.WHITE));
        c.add(es).width(560).height(150).padBottom(40).row();
        c.add(en).width(560).height(150).expandY().top();
    }

    private void cambiarIdioma(String codigo) {
        Textos.setIdioma(codigo);
        juego.getSesion().getPreferencias().setIdioma(codigo);
        juego.getSesion().guardarPreferencias();
        GestorArchivos.guardarIdiomaSistema(codigo);
        reconstruir();
    }
}
