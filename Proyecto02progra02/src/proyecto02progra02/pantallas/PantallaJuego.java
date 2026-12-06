package proyecto02progra02.pantallas;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import java.util.ArrayList;
import java.util.List;
import proyecto02progra02.Juego;
import proyecto02progra02.datos.Partida;
import proyecto02progra02.datos.Preferencias;
import proyecto02progra02.datos.RegistroHistorial;
import proyecto02progra02.datos.Sesion;
import proyecto02progra02.hilos.HiloAudio;
import proyecto02progra02.hilos.HiloLogica;
import proyecto02progra02.hilos.HiloTemporizador;
import proyecto02progra02.i18n.Textos;
import proyecto02progra02.juego.CutTheRope;
import proyecto02progra02.juego.EstadoNivel;
import proyecto02progra02.juego.EventoJuego;
import proyecto02progra02.juego.JuegoBase;
import proyecto02progra02.juego.niveles.NivelBase;
import proyecto02progra02.ui.Estilos;

public class PantallaJuego extends PantallaBase {
    private final int numero;
    private final NivelBase nivel;
    private final CutTheRope juegoNivel;
    private HiloLogica logica;
    private HiloTemporizador temporizador;

    private boolean pausado;
    private boolean ventanaFinal;
    private boolean intentoRegistrado;
    private Table ventana;
    private float tiempo;

    private final List<float[]> rastro = new ArrayList<>();
    private final Vector2 ultimo = new Vector2();
    private float arrastre;
    private boolean tocando;

    private final GlyphLayout layout = new GlyphLayout();

    public PantallaJuego(Juego juego, int numero) {
        super(juego);
        this.numero = numero;
        this.nivel = NivelBase.crear(numero);
        this.juegoNivel = new CutTheRope(nivel, juego.getSesion().getUsuario().getAvatar(), Partida.VIDAS_INICIALES);
        this.juegoNivel.setOyente(new JuegoBase.Oyente() {
            @Override
            public void sonido(String efecto) {
                juego.sonido(HiloAudio.Efecto.valueOf(efecto));
            }

            @Override
            public void mensaje(String clave) {
                juego.mensajes.mostrar(Textos.t(clave));
            }
        });
        juegoNivel.iniciar();
    }

    @Override
    protected String fondo() {
        return nivel.getFondo();
    }

    @Override
    protected float oscurecer() {
        return 0;
    }

    @Override
    protected String musica() {
        return nivel.getMusica();
    }

    @Override
    protected void construir() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top().right();
        raiz.add(botonImagen(rec.generada("pausa"), 112, this::pausar)).size(112).pad(24, 0, 0, 24);
        stage.addActor(raiz);
        if (logica == null) {
            logica = new HiloLogica(juegoNivel);
            temporizador = new HiloTemporizador(juegoNivel.getEstado(), juegoNivel.getEventos());
            logica.start();
            temporizador.start();
            if (numero == 1) {
                juego.mensajes.mostrar(t("cortaCuerda"));
            } else if (numero == 4) {
                juego.mensajes.mostrar(t("tocaBurbuja"));
            }
        }
    }

    @Override
    protected InputProcessor entradaExtra() {
        return new InputAdapter() {
            @Override
            public boolean touchDown(int sx, int sy, int pointer, int button) {
                if (bloqueado()) {
                    return false;
                }
                Vector2 v = stage.getViewport().unproject(new Vector2(sx, sy));
                ultimo.set(v);
                arrastre = 0;
                tocando = true;
                rastro.add(new float[]{v.x, v.y, tiempo});
                return true;
            }

            @Override
            public boolean touchDragged(int sx, int sy, int pointer) {
                if (!tocando || bloqueado()) {
                    return false;
                }
                Vector2 v = stage.getViewport().unproject(new Vector2(sx, sy));
                if (v.dst2(ultimo) < 9) {
                    return true;
                }
                juegoNivel.encolar(new EventoJuego(EventoJuego.Tipo.CORTE, ultimo.x, ultimo.y, v.x, v.y, null));
                arrastre += v.dst(ultimo);
                ultimo.set(v);
                rastro.add(new float[]{v.x, v.y, tiempo});
                return true;
            }

            @Override
            public boolean touchUp(int sx, int sy, int pointer, int button) {
                if (!tocando) {
                    return false;
                }
                tocando = false;
                if (arrastre < 25 && !bloqueado()) {
                    Vector2 v = stage.getViewport().unproject(new Vector2(sx, sy));
                    juegoNivel.encolar(new EventoJuego(EventoJuego.Tipo.TOQUE, v.x, v.y, 0, 0, null));
                }
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                Preferencias p = juego.getSesion().getPreferencias();
                if (keycode == p.getControl("pausa2") && !ventanaFinal) {
                    if (pausado) {
                        reanudar();
                    } else {
                        pausar();
                    }
                    return true;
                }
                if (keycode == p.getControl("reiniciar") && !pausado && !ventanaFinal) {
                    reiniciar();
                    return true;
                }
                return false;
            }
        };
    }

    private boolean bloqueado() {
        return pausado || ventanaFinal || juegoNivel.getEstado().getFase() != EstadoNivel.Fase.JUGANDO;
    }

    @Override
    protected boolean alRegresar() {
        if (ventanaFinal) {
            return true;
        }
        if (pausado) {
            reanudar();
        } else {
            pausar();
        }
        return true;
    }

    @Override
    protected void actualizar(float dt) {
        tiempo += dt;
        while (!rastro.isEmpty() && tiempo - rastro.get(0)[2] > 0.22f) {
            rastro.remove(0);
        }
        if (ventanaFinal || pausado) {
            return;
        }
        EstadoNivel e = juegoNivel.getEstado();
        EstadoNivel.Fase f = e.getFase();
        if (f == EstadoNivel.Fase.VICTORIA && e.getTiempoFase() > 1.4f) {
            mostrarVictoria();
        } else if ((f == EstadoNivel.Fase.DERROTA_VIDAS || f == EstadoNivel.Fase.DERROTA_TIEMPO) && e.getTiempoFase() > 0.6f) {
            mostrarDerrota(f == EstadoNivel.Fase.DERROTA_TIEMPO);
        }
    }

    @Override
    protected void dibujarContenido(SpriteBatch b, float dt) {
        juegoNivel.dibujar(b, rec);
        dibujarRastro(b);
        dibujarHud(b);
        dibujarCorazonNegro(b);
    }

    private void dibujarRastro(SpriteBatch b) {
        TextureRegion px = rec.pixel();
        for (int i = 1; i < rastro.size(); i++) {
            float[] a = rastro.get(i - 1), c = rastro.get(i);
            float vida = 1f - (tiempo - c[2]) / 0.22f;
            if (vida <= 0) {
                continue;
            }
            float dx = c[0] - a[0], dy = c[1] - a[1];
            float largo = (float) Math.sqrt(dx * dx + dy * dy);
            float ang = (float) Math.toDegrees(Math.atan2(dy, dx));
            float grosor = 4 + 10 * vida;
            b.setColor(1, 1, 1, 0.8f * vida);
            b.draw(px, a[0], a[1] - grosor / 2, 0, grosor / 2, largo, grosor, 1, 1, ang);
        }
        b.setColor(Color.WHITE);
    }

    private void dibujarHud(SpriteBatch b) {
        Sesion s = juego.getSesion();
        EstadoNivel e = juegoNivel.getEstado();
        est.redondeado(new Color(0, 0, 0, 0.6f)).draw(b, -40, 1680, 500, 280);
        TextureRegion av = rec.frameAvatar(s.getUsuario().getAvatar(), 0);
        float ah = 104;
        b.draw(av, 26, 1786, ah * av.getRegionWidth() / av.getRegionHeight(), ah);
        est.f36.draw(b, s.getNombreUsuario(), 150, 1880);
        int puntaje = s.getPartida().getPuntaje() + e.puntajeEnVivo();
        est.f30.setColor(0.92f, 0.92f, 0.92f, 1);
        est.f30.draw(b, t("puntuacion", puntaje), 150, 1826);
        est.f30.setColor(Color.WHITE);
        est.f50.draw(b, t("nivel", numero), 26, 1752);

        Color caja = new Color(0, 0, 0, 0.6f);
        float y0 = 14, h = 118;
        est.redondeado(caja).draw(b, 20, y0, 330, h);
        est.redondeado(caja).draw(b, 370, y0, 180, h);
        est.redondeado(caja).draw(b, 570, y0, 240, h);
        est.redondeado(caja).draw(b, 830, y0, 230, h);

        TextureRegion vida = rec.region("vida_01.png");
        TextureRegion negro = rec.region("corazon_negro.png");
        int vidas = e.getVidas();
        for (int i = 0; i < e.getVidasIniciales(); i++) {
            float x = 44 + i * 98;
            if (i < vidas) {
                b.draw(vida, x, y0 + 26, 84, 84 * 63f / 73f);
            } else {
                b.draw(negro, x, y0 + 26, 84, 84 * 363f / 432f);
            }
        }
        TextureRegion calavera = rec.region("fallos_01.png");
        b.draw(calavera, 390, y0 + 20, 74, 74 * 93f / 87f);
        texto(b, est.f50, String.valueOf(e.getFallos()), 490, y0 + h / 2, Color.WHITE);

        b.draw(rec.region("tiempo_01.png"), 588, y0 + 21, 76, 76);
        float resta = e.getTiempoRestante();
        Color ct = Color.WHITE;
        if (resta <= 10 && e.getFase() == EstadoNivel.Fase.JUGANDO) {
            ct = ((int) (tiempo * 4)) % 2 == 0 ? Estilos.ERROR : Color.WHITE;
        }
        texto(b, est.f50, mmss(resta), 740, y0 + h / 2, ct);

        b.draw(rec.recorte("estrella_01.png"), 850, y0 + 22, 78, 74);
        texto(b, est.f50, e.getEstrellas() + "/" + e.getMaxEstrellas(), 1000, y0 + h / 2, Color.WHITE);
    }

    private void texto(SpriteBatch b, BitmapFont f, String s, float cx, float cy, Color c) {
        layout.setText(f, s, c, 0, Align.center, false);
        f.draw(b, layout, cx, cy + layout.height / 2);
    }

    private void dibujarCorazonNegro(SpriteBatch b) {
        EstadoNivel e = juegoNivel.getEstado();
        if (e.getFase() != EstadoNivel.Fase.PERDIENDO_VIDA) {
            return;
        }
        float t = e.getTiempoFase();
        float escala = t < 0.25f ? 0.4f + 2.6f * t : 1f + 0.03f * (float) Math.sin(t * 14);
        float alfa = t < 1.1f ? 1f : Math.max(0, 1 - (t - 1.1f) / 0.4f);
        b.setColor(0, 0, 0, 0.35f * alfa);
        b.draw(rec.pixel(), 0, 0, Juego.ANCHO, Juego.ALTO);
        b.setColor(1, 1, 1, alfa);
        TextureRegion negro = rec.region("corazon_negro.png");
        float w = 430 * Math.min(escala, 1.15f);
        float hh = w * 363f / 432f;
        b.draw(negro, 540 - w / 2, 1000 - hh / 2, w, hh);
        b.setColor(Color.WHITE);
        if (alfa > 0.05f) {
            texto(b, est.f60, t("vidaPerdida"), 540, 720, new Color(1, 1, 1, alfa));
        }
    }

    private void pausar() {
        if (pausado || ventanaFinal) {
            return;
        }
        pausado = true;
        logica.pausar();
        temporizador.pausar();
        tocando = false;

        Table v = velo();
        Table caja = new Table();
        caja.setBackground(est.redondeado(new Color(0.02f, 0.02f, 0.04f, 0.8f)));
        caja.pad(46, 50, 56, 50);
        caja.add(etiqueta(t("pausa"), "grande")).colspan(3).padBottom(40).row();
        caja.add(botonImagen(rec.recorte("reiniciar_01.png"), 190, () -> {
            cerrarVentana();
            reiniciar();
            reanudar();
        })).size(190, 208).pad(0, 10, 0, 10);
        caja.add(botonImagen(rec.recorte("guardar_01.png"), 180, this::guardarYSalir)).size(180, 196).pad(0, 10, 0, 10);
        caja.add(botonImagen(rec.recorte("sonido_01.png"), 220, () -> mostrarPanelAudio(null))).size(220, 186).pad(0, 10, 0, 10).row();
        Table filaTextos = new Table();
        filaTextos.add(etiqueta(t("reiniciar"), "chico")).width(210);
        filaTextos.add(etiqueta(t("guardar"), "chico")).width(210);
        filaTextos.add(etiqueta(t("audio"), "chico")).width(210);
        for (com.badlogic.gdx.scenes.scene2d.Actor a : filaTextos.getChildren()) {
            ((Label) a).setAlignment(Align.center);
        }
        caja.add(filaTextos).colspan(3).padTop(6).padBottom(40).row();
        Table botones = new Table();
        botones.add(boton(t("reanudar"), "marronTrans", this::reanudar)).height(130).padRight(36);
        botones.add(boton(t("salir"), "marronTrans", this::salirAlMapa)).height(130);
        caja.add(botones).colspan(3);
        v.add(caja).width(960);
        ventana = v;
        stage.addActor(v);
    }

    private void reanudar() {
        cerrarVentana();
        pausado = false;
        logica.reanudar();
        temporizador.reanudar();
    }

    private Table velo() {
        Table v = new Table();
        v.setFillParent(true);
        v.setTouchable(Touchable.enabled);
        v.setBackground(est.color(new Color(0, 0, 0, 0.35f)));
        v.getColor().a = 0;
        v.addAction(Actions.fadeIn(0.15f));
        return v;
    }

    private void cerrarVentana() {
        if (ventana != null) {
            ventana.remove();
            ventana = null;
        }
    }

    private void reiniciar() {
        if (juegoNivel.getEstado().getTiempoUsado() > 1f) {
            registrarIntento(RegistroHistorial.Resultado.ABANDONADO);
        }
        juegoNivel.reiniciarCompleto();
        intentoRegistrado = false;
        ventanaFinal = false;
        rastro.clear();
    }

    private void guardarYSalir() {
        registrarIntento(RegistroHistorial.Resultado.ABANDONADO);
        juego.getSesion().guardarTodo();
        juego.mensajes.mostrar(t("guardarSalir"));
        juego.navegador.regresar();
    }

    private void salirAlMapa() {
        registrarIntento(RegistroHistorial.Resultado.ABANDONADO);
        juego.navegador.regresar();
    }

    @Override
    public void pause() {
        if (!pausado && !ventanaFinal) {
            pausar();
        }
    }

    private boolean registrarIntento(RegistroHistorial.Resultado r) {
        if (intentoRegistrado) {
            return false;
        }
        intentoRegistrado = true;
        Sesion s = juego.getSesion();
        Partida p = s.getPartida();
        EstadoNivel e = juegoNivel.getEstado();
        float seg = e.getTiempoUsado();
        int puntaje = r == RegistroHistorial.Resultado.GANADO ? e.calcularPuntaje() : 0;
        boolean record = false;
        p.sumarTiempo(seg);
        p.setVidas(e.getVidas());
        if (r == RegistroHistorial.Resultado.GANADO) {
            record = p.registrarVictoria(numero - 1, puntaje, e.getEstrellas());
            p.setPosicionMapa(numero - 1);
        }
        s.getEstadisticas().registrar(new RegistroHistorial(p.getNumero(), numero, r, seg, e.getEstrellas(),
                puntaje, e.getFallos()), p.getPuntaje());
        s.guardarTodo();
        return record;
    }

    private void mostrarVictoria() {
        ventanaFinal = true;
        boolean primeraVez = !juego.getSesion().getPartida().estaCompletado(numero - 1);
        boolean record = registrarIntento(RegistroHistorial.Resultado.GANADO);
        EstadoNivel e = juegoNivel.getEstado();
        List<CutTheRope.RegistroCorte> cortes = juegoNivel.vaciarHistorialCortes();
        if (record && !primeraVez) {
            juego.mensajes.mostrar(t("nuevoRecord"));
        }

        Table v = velo();
        Table caja = new Table();
        caja.setBackground(est.redondeado(new Color(0.02f, 0.02f, 0.04f, 0.82f)));
        caja.pad(50, 50, 56, 50);
        caja.add(etiqueta(t("superado"), "titulo")).padBottom(30).row();
        Table estrellas = new Table();
        TextureRegion est1 = rec.recorte("estrella_01.png");
        for (int i = 0; i < e.getMaxEstrellas(); i++) {
            com.badlogic.gdx.scenes.scene2d.ui.Image im = imagen(est1, 1);
            if (i >= e.getEstrellas()) {
                im.setColor(0.25f, 0.25f, 0.3f, 1);
            }
            im.setOrigin(65, 62);
            im.setScale(0);
            im.addAction(Actions.delay(0.25f + i * 0.25f, Actions.scaleTo(1, 1, 0.35f, com.badlogic.gdx.math.Interpolation.swingOut)));
            estrellas.add(im).size(130, 124).pad(0, 14, 0, 14);
        }
        caja.add(estrellas).padBottom(34).row();
        Table datos = new Table();
        datos.defaults().left().padBottom(8);
        datos.add(etiqueta(t("res.tiempo", mmss(e.getTiempoUsado())), "etiqueta")).row();
        datos.add(etiqueta(t("res.fallos", e.getFallos()), "etiqueta")).row();
        StringBuilder sb = new StringBuilder(t("res.cortes", cortes.size()));
        if (!cortes.isEmpty()) {
            sb.append("  (");
            for (int i = cortes.size() - 1; i >= 0; i--) {
                sb.append(mmss(cortes.get(i).tiempo));
                if (i > 0) {
                    sb.append(", ");
                }
            }
            sb.append(")");
        }
        datos.add(etiqueta(sb.toString(), "default")).row();
        Label pts = etiqueta(t("res.puntaje", e.calcularPuntaje()), "subtitulo");
        pts.setColor(Estilos.DORADO);
        datos.add(pts).padTop(10).row();
        if (record) {
            Label r = etiqueta(t("nuevoRecord"), "etiqueta");
            r.setColor(Estilos.OK);
            datos.add(r).row();
        }
        caja.add(datos).padBottom(36).row();
        caja.add(boton(t("continuar"), "verdeGrande", () -> {
            if (numero == Partida.NIVELES) {
                cerrarVentana();
                mostrarJuegoCompletado();
            } else {
                juego.navegador.regresar();
            }
        })).minWidth(560).height(150);
        v.add(caja).width(940);
        ventana = v;
        stage.addActor(v);
    }

    private void mostrarJuegoCompletado() {
        Sesion s = juego.getSesion();
        s.getEstadisticas().actualizarPuntajeGeneral(s.getPartida().getPuntaje());
        s.guardarTodo();
        juego.sonido(HiloAudio.Efecto.VICTORIA);
        juego.mensajes.mostrar(t("rankingActualizado"));
        Table v = velo();
        Table caja = new Table();
        caja.setBackground(est.redondeado(new Color(0.02f, 0.02f, 0.04f, 0.85f)));
        caja.pad(50, 50, 56, 50);
        TextureRegion logo = rec.recorte("titleee.png");
        caja.add(imagen(logo, 1)).size(600, 600f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(20).row();
        caja.add(etiqueta(t("juegoCompletado"), "titulo")).padBottom(20).row();
        TextureRegion fiesta = rec.frameAvatar(s.getUsuario().getAvatar(), 3);
        caja.add(imagen(fiesta, 1)).size(260 * fiesta.getRegionWidth() / fiesta.getRegionHeight(), 260).padBottom(20).row();
        caja.add(parrafo(t("juegoCompletadoMsg", s.getPartida().getPuntaje()), "etiqueta")).width(820).padBottom(16).row();
        caja.add(etiqueta(t("st.puntaje") + ": " + s.getEstadisticas().getPuntajeGeneral(), "default")).padBottom(36).row();
        caja.add(boton(t("continuar"), "verdeGrande", juego.navegador::regresar)).minWidth(560).height(150);
        v.add(caja).width(940);
        ventana = v;
        stage.addActor(v);
    }

    private void mostrarDerrota(boolean porTiempo) {
        ventanaFinal = true;
        registrarIntento(RegistroHistorial.Resultado.PERDIDO);
        juegoNivel.vaciarHistorialCortes();
        Table v = velo();
        Table caja = new Table();
        caja.setBackground(est.redondeado(new Color(0.02f, 0.02f, 0.04f, 0.82f)));
        caja.pad(50, 50, 56, 50);
        caja.add(etiqueta(t("perdido"), "titulo")).padBottom(24).row();
        com.badlogic.gdx.scenes.scene2d.ui.Stack corazon = new com.badlogic.gdx.scenes.scene2d.ui.Stack();
        com.badlogic.gdx.scenes.scene2d.ui.Image brillo = imagen(rec.generada("brillo"), 1);
        brillo.setColor(1f, 0.55f, 0.45f, 0.9f);
        corazon.add(brillo);
        Table centro = new Table();
        centro.add(imagen(rec.region("corazon_negro.png"), 1)).size(230, 230 * 363f / 432f);
        corazon.add(centro);
        caja.add(corazon).size(380, 300).padBottom(10).row();
        caja.add(etiqueta(t(porTiempo ? "sinTiempo" : "sinVidas"), "etiqueta")).padBottom(40).row();
        caja.add(boton(t("reintentar"), "verdeGrande", () -> {
            cerrarVentana();
            reiniciar();
        })).minWidth(560).height(150).padBottom(30).row();
        caja.add(boton(t("mapa"), "rojoGrande", juego.navegador::regresar)).minWidth(560).height(150);
        v.add(caja).width(900);
        ventana = v;
        stage.addActor(v);
    }

    @Override
    public void liberar() {
        if (logica != null) {
            logica.detener();
            temporizador.detener();
        }
        super.liberar();
    }
}
