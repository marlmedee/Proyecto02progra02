package proyecto02progra02.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.FitViewport;
import java.text.SimpleDateFormat;
import java.util.Date;
import proyecto02progra02.Juego;
import proyecto02progra02.hilos.HiloAudio;
import proyecto02progra02.i18n.Textos;
import proyecto02progra02.ui.Estilos;
import proyecto02progra02.ui.Recursos;

public abstract class PantallaBase implements Screen {
    public static final Color COLOR_PRESIONADO = new Color(1f, 0.62f, 0.32f, 1f);
    public static final Color COLOR_ENCIMA = new Color(1f, 0.93f, 0.8f, 1f);

    protected final Juego juego;
    protected final Stage stage;
    protected final Estilos est;
    protected final Recursos rec;
    private boolean construida;

    protected PantallaBase(Juego juego) {
        this.juego = juego;
        this.est = juego.estilos;
        this.rec = juego.recursos;
        this.stage = new Stage(new FitViewport(Juego.ANCHO, Juego.ALTO), juego.batch);
    }

    public void mostrar() {
        stage.clear();
        construir();
        construida = true;
        InputMultiplexer mux = new InputMultiplexer();
        mux.addProcessor(stage);
        InputProcessor extra = entradaExtra();
        if (extra != null) {
            mux.addProcessor(extra);
        }
        mux.addProcessor(new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ESCAPE || keycode == Input.Keys.BACK) {
                    return alRegresar();
                }
                return false;
            }
        });
        Gdx.input.setInputProcessor(mux);
        String m = musica();
        if (m != null) {
            juego.audio.reproducir(m);
        }
    }

    public void ocultar() {
        Gdx.input.setInputProcessor(null);
    }

    public void liberar() {
        stage.dispose();
    }

    public void reconstruir() {
        stage.clear();
        construir();
    }

    protected abstract void construir();

    protected abstract String fondo();

    protected String musica() {
        if (juego.getSesion() != null) {
            return proyecto02progra02.audio.GestorAudio.PISTAS_MENU[juego.getSesion().getPreferencias().getPistaMenu()];
        }
        return proyecto02progra02.audio.GestorAudio.PISTAS_MENU[0];
    }

    protected float oscurecer() {
        return 0.15f;
    }

    protected InputProcessor entradaExtra() {
        return null;
    }

    protected boolean alRegresar() {
        juego.navegador.regresar();
        return true;
    }

    protected void actualizar(float dt) {
    }

    protected void dibujarContenido(SpriteBatch b, float dt) {
    }

    @Override
    public final void show() {
        mostrar();
    }

    @Override
    public final void hide() {
        ocultar();
    }

    @Override
    public final void dispose() {
        liberar();
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.1f);
        actualizar(dt);
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT);
        stage.getViewport().apply();
        SpriteBatch b = juego.batch;
        b.setProjectionMatrix(stage.getCamera().combined);
        b.setColor(Color.WHITE);
        b.begin();
        String f = fondo();
        if (f != null) {
            rec.dibujarFondo(b, f, Juego.ANCHO, Juego.ALTO);
        }
        if (oscurecer() > 0) {
            b.setColor(0, 0, 0, oscurecer());
            b.draw(rec.pixel(), 0, 0, Juego.ANCHO, Juego.ALTO);
            b.setColor(Color.WHITE);
        }
        dibujarContenido(b, dt);
        b.end();
        stage.act(dt);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    protected String t(String clave) {
        return Textos.t(clave);
    }

    protected String t(String clave, Object... a) {
        return Textos.t(clave, a);
    }

    protected Label etiqueta(String texto, String estilo) {
        Label l = new Label(texto, est.skin, estilo);
        l.setWrap(false);
        return l;
    }

    protected Label parrafo(String texto, String estilo) {
        Label l = new Label(texto, est.skin, estilo);
        l.setWrap(true);
        l.setAlignment(Align.center);
        return l;
    }

    protected void clic() {
        juego.sonido(HiloAudio.Efecto.CLIC);
    }

    protected TextButton boton(String texto, String estilo, Runnable accion) {
        TextButton b = new TextButton(texto, est.skin, estilo);
        b.getLabel().setAlignment(Align.center);
        b.pad(14, 34, 18, 34);
        b.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                clic();
                if (accion != null) {
                    accion.run();
                }
            }
        });
        return b;
    }

    protected ImageButton botonImagen(TextureRegion region, float ancho, Runnable accion) {
        float alto = ancho * region.getRegionHeight() / region.getRegionWidth();
        TextureRegionDrawable normal = new TextureRegionDrawable(region);
        normal.setMinSize(ancho, alto);
        ImageButton.ImageButtonStyle s = new ImageButton.ImageButtonStyle();
        s.imageUp = normal;
        s.imageOver = normal.tint(COLOR_ENCIMA);
        s.imageDown = normal.tint(COLOR_PRESIONADO);
        s.imageOver.setMinWidth(ancho);
        s.imageOver.setMinHeight(alto);
        s.imageDown.setMinWidth(ancho);
        s.imageDown.setMinHeight(alto);
        ImageButton b = new ImageButton(s);
        b.getImageCell().size(ancho, alto);
        b.setTransform(true);
        b.setOrigin(ancho / 2, alto / 2);
        b.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                b.setOrigin(b.getWidth() / 2, b.getHeight() / 2);
                b.addAction(Actions.scaleTo(0.94f, 0.94f, 0.06f));
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                b.addAction(Actions.scaleTo(1f, 1f, 0.1f));
                super.touchUp(event, x, y, pointer, button);
            }
        });
        b.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                clic();
                if (accion != null) {
                    accion.run();
                }
            }
        });
        return b;
    }

    protected Image imagen(TextureRegion region, float ancho) {
        Image i = new Image(region);
        i.setScaling(Scaling.fit);
        float alto = ancho * region.getRegionHeight() / region.getRegionWidth();
        i.setSize(ancho, alto);
        return i;
    }

    protected Table panelOscuro() {
        Table t = new Table();
        t.setBackground(est.redondeado(Estilos.PANEL));
        return t;
    }

    protected Table panelMarron() {
        Table t = new Table();
        t.setBackground(est.redondeado(Estilos.MARRON));
        return t;
    }

    protected Image titulo() {
        return imagen(rec.recorte("titleee.png"), 1);
    }

    protected TextField campo(String texto) {
        TextField f = new TextField(texto == null ? "" : texto, est.skin);
        return f;
    }

    protected Stack campoContrasena(TextField f) {
        f.setPasswordCharacter('•');
        f.setPasswordMode(true);
        TextureRegionDrawable abierto = new TextureRegionDrawable(rec.region("contrasena_01.png"));
        TextureRegionDrawable cerrado = new TextureRegionDrawable(rec.region("contrasena_02.png"));
        abierto.setMinSize(56, 40);
        cerrado.setMinSize(50, 50);
        ImageButton.ImageButtonStyle s = new ImageButton.ImageButtonStyle();
        s.imageUp = abierto;
        s.imageChecked = cerrado;
        ImageButton ojo = new ImageButton(s);
        ojo.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                f.setPasswordMode(!ojo.isChecked());
                stage.setKeyboardFocus(f);
                f.setCursorPosition(f.getText().length());
            }
        });
        Table capa = new Table();
        capa.setTouchable(Touchable.childrenOnly);
        capa.add(ojo).expand().right().padRight(16).size(64, 56);
        Stack st = new Stack();
        st.add(f);
        st.add(capa);
        return st;
    }

    protected Table insignia(String lineaExtra) {
        Table t = new Table();
        t.setBackground(est.redondeado(Estilos.PANEL));
        t.pad(16, 22, 16, 30);
        if (juego.getSesion() == null) {
            return t;
        }
        int av = juego.getSesion().getUsuario().getAvatar();
        TextureRegion r = rec.frameAvatar(av, 0);
        t.add(imagen(r, 1)).size(92 * r.getRegionWidth() / (float) r.getRegionHeight(), 92).padRight(18);
        Table textos = new Table();
        textos.add(etiqueta(juego.getSesion().getNombreUsuario(), "mediano")).left().row();
        if (lineaExtra != null) {
            textos.add(etiqueta(lineaExtra, "chico")).left();
        }
        t.add(textos).left();
        return t;
    }

    protected void dialogo(String mensaje, String textoSi, String estiloSi, Runnable alSi, String textoNo, Runnable alNo) {
        Table velo = new Table();
        velo.setFillParent(true);
        velo.setTouchable(Touchable.enabled);
        velo.setBackground(est.color(new Color(0, 0, 0, 0.6f)));
        Table caja = panelMarron();
        caja.pad(50, 50, 44, 50);
        caja.add(parrafo(mensaje, "etiqueta")).width(780).padBottom(40).colspan(2).row();
        TextButton si = boton(textoSi, estiloSi, () -> {
            velo.remove();
            if (alSi != null) {
                alSi.run();
            }
        });
        if (textoNo != null) {
            TextButton no = boton(textoNo, "marron", () -> {
                velo.remove();
                if (alNo != null) {
                    alNo.run();
                }
            });
            no.setBackground(est.redondeado(Estilos.MARRON_OSCURO));
            caja.add(no).height(120).minWidth(300).padRight(30);
        }
        caja.add(si).height(120).minWidth(300);
        velo.add(caja);
        velo.getColor().a = 0;
        velo.addAction(Actions.fadeIn(0.15f));
        stage.addActor(velo);
    }

    protected void aviso(String mensaje) {
        dialogo(mensaje, t("aceptar"), "verde", null, null, null);
    }

    protected Table controlesAudio() {
        proyecto02progra02.datos.Preferencias p = juego.getSesion().getPreferencias();
        Table t = new Table();
        t.defaults().left();
        com.badlogic.gdx.scenes.scene2d.ui.Slider musica = new com.badlogic.gdx.scenes.scene2d.ui.Slider(0, 1, 0.01f, false, est.skin);
        com.badlogic.gdx.scenes.scene2d.ui.Slider efectos = new com.badlogic.gdx.scenes.scene2d.ui.Slider(0, 1, 0.01f, false, est.skin);
        musica.setValue(p.getVolumenMusica());
        efectos.setValue(p.getVolumenEfectos());
        Label pm = etiqueta(Math.round(p.getVolumenMusica() * 100) + "%", "default");
        Label pe = etiqueta(Math.round(p.getVolumenEfectos() * 100) + "%", "default");
        com.badlogic.gdx.scenes.scene2d.ui.CheckBox silencio = new com.badlogic.gdx.scenes.scene2d.ui.CheckBox("  " + t("silenciar"), est.skin);
        com.badlogic.gdx.scenes.scene2d.ui.CheckBox activa = new com.badlogic.gdx.scenes.scene2d.ui.CheckBox("  " + t("musicaActiva"), est.skin);
        silencio.setChecked(p.isSilencio());
        activa.setChecked(p.isMusicaActiva());
        ChangeListener aplicar = new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                p.setVolumenMusica(musica.getValue());
                p.setVolumenEfectos(efectos.getValue());
                p.setSilencio(silencio.isChecked());
                p.setMusicaActiva(activa.isChecked());
                pm.setText(Math.round(musica.getValue() * 100) + "%");
                pe.setText(Math.round(efectos.getValue() * 100) + "%");
                juego.aplicarAudio(p);
                if (actor == efectos && !efectos.isDragging()) {
                    clic();
                }
                if (!musica.isDragging() && !efectos.isDragging()) {
                    juego.getSesion().guardarPreferencias();
                }
            }
        };
        musica.addListener(aplicar);
        efectos.addListener(aplicar);
        silencio.addListener(aplicar);
        activa.addListener(aplicar);
        t.add(etiqueta(t("volMusica"), "etiqueta")).width(230);
        t.add(musica).width(440).padRight(20);
        t.add(pm).width(110).row();
        t.add(etiqueta(t("volEfectos"), "etiqueta")).width(230).padTop(34);
        t.add(efectos).width(440).padRight(20).padTop(34);
        t.add(pe).width(110).padTop(34).row();
        t.add(silencio).colspan(3).padTop(40).row();
        t.add(activa).colspan(3).padTop(26).row();
        return t;
    }

    protected void mostrarPanelAudio(Runnable alCerrar) {
        Table velo = new Table();
        velo.setFillParent(true);
        velo.setTouchable(Touchable.enabled);
        velo.setBackground(est.color(new Color(0, 0, 0, 0.55f)));
        Table caja = panelMarron();
        caja.pad(44, 50, 44, 50);
        caja.add(etiqueta(t("audio"), "titulo")).padBottom(36).row();
        caja.add(controlesAudio()).row();
        caja.add(boton(t("cerrar"), "verde", () -> {
            velo.remove();
            if (alCerrar != null) {
                alCerrar.run();
            }
        })).height(110).padTop(40);
        velo.add(caja).width(940);
        stage.addActor(velo);
    }

    protected static String fecha(long ms) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date(ms));
    }

    public static String mmss(float segundos) {
        int s = Math.max(0, (int) Math.ceil(segundos));
        return String.format("%d:%02d", s / 60, s % 60);
    }

    public static String duracion(float segundos) {
        int s = (int) segundos;
        if (s >= 3600) {
            return String.format("%dh %02dm %02ds", s / 3600, (s % 3600) / 60, s % 60);
        }
        if (s >= 60) {
            return String.format("%dm %02ds", s / 60, s % 60);
        }
        return s + "s";
    }
}
