package proyecto02progra02.pantallas;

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
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.util.ArrayList;
import java.util.List;
import proyecto02progra02.Juego;
import proyecto02progra02.audio.GestorAudio;
import proyecto02progra02.datos.Partida;
import proyecto02progra02.hilos.HiloAudio;
import proyecto02progra02.juego.niveles.NivelBase;
import proyecto02progra02.ui.Estilos;

public class PantallaMapa extends PantallaBase {
    private static final float[][] NODOS = {
        {255, 182}, {808, 372}, {470, 744}, {625, 996}, {560, 1546}
    };
    private static final float[][][] TRAMOS = {
        {{255, 182}, {330, 168}, {520, 170}, {700, 172}, {760, 220}, {795, 282}, {808, 372}},
        {{808, 372}, {775, 440}, {740, 490}, {640, 580}, {540, 672}, {470, 744}},
        {{470, 744}, {525, 772}, {580, 832}, {618, 900}, {625, 996}},
        {{625, 996}, {600, 1062}, {558, 1142}, {512, 1222}, {492, 1320}, {497, 1420}, {522, 1490}, {560, 1546}}
    };
    private static final float VELOCIDAD = 430f;

    private Partida partida;
    private float tiempo;

    private final List<Vector2> ruta = new ArrayList<>();
    private int rutaIndice;
    private final Vector2 posicion = new Vector2();
    private boolean caminando;
    private boolean mirandoIzquierda;
    private int destino = -1;

    private boolean revelando;
    private float tiempoRevelado;

    private boolean ventanaAbierta;
    private final GlyphLayout layout = new GlyphLayout();

    public PantallaMapa(Juego juego) {
        super(juego);
    }

    @Override
    protected String fondo() {
        return "mapa_01.jpeg";
    }

    @Override
    protected float oscurecer() {
        return 0;
    }

    @Override
    protected String musica() {
        return GestorAudio.PISTAS_MENU[juego.getSesion().getPreferencias().getPistaMapa()];
    }

    @Override
    protected void construir() {
        partida = juego.getSesion().getPartida();
        ventanaAbierta = false;
        if (!caminando) {
            int n = Math.max(0, Math.min(4, partida.getPosicionMapa()));
            posicion.set(NODOS[n][0], NODOS[n][1]);
        }
        Table raiz = new Table();
        raiz.setFillParent(true);
        raiz.top();
        stage.addActor(raiz);
        Table barra = new Table();
        barra.add(insignia(t("partidaN", partida.getNumero()) + " · " + t("slot.puntaje", partida.getPuntaje())))
                .expandX().left().top();
        ImageButton pausa = botonImagen(rec.generada("pausa"), 112, this::mostrarPausa);
        barra.add(pausa).size(112).right().top();
        raiz.add(barra).expandX().fillX().pad(26, 26, 0, 26);

        if (partida.getNivelesRevelados() < partida.getNivelesDesbloqueados()) {
            revelando = true;
            tiempoRevelado = 0;
        }
    }

    @Override
    protected InputProcessor entradaExtra() {
        return new InputAdapter() {
            @Override
            public boolean touchDown(int sx, int sy, int pointer, int button) {
                if (ventanaAbierta || caminando || revelando) {
                    return false;
                }
                Vector2 v = stage.getViewport().unproject(new Vector2(sx, sy));
                for (int i = 0; i < NODOS.length; i++) {
                    float dx = v.x - NODOS[i][0], dy = v.y - NODOS[i][1];
                    if (dx * dx + dy * dy < 90 * 90) {
                        tocarNivel(i);
                        return true;
                    }
                }
                return false;
            }
        };
    }

    @Override
    protected boolean alRegresar() {
        if (!ventanaAbierta) {
            mostrarPausa();
        }
        return true;
    }

    private boolean revelado(int nivel) {
        return nivel < partida.getNivelesRevelados();
    }

    private void tocarNivel(int i) {
        clic();
        if (!partida.estaDesbloqueado(i) || !revelado(i)) {
            juego.sonido(HiloAudio.Efecto.FALLO);
            juego.mensajes.mostrar(t("nivelBloqueado"));
            return;
        }
        int actual = partida.getPosicionMapa();
        if (actual == i) {
            mostrarVentanaNivel(i);
            return;
        }
        ruta.clear();
        if (i > actual) {
            for (int s = actual; s < i; s++) {
                for (int k = (s == actual ? 1 : 1); k < TRAMOS[s].length; k++) {
                    ruta.add(new Vector2(TRAMOS[s][k][0], TRAMOS[s][k][1]));
                }
            }
        } else {
            for (int s = actual - 1; s >= i; s--) {
                for (int k = TRAMOS[s].length - 2; k >= 0; k--) {
                    ruta.add(new Vector2(TRAMOS[s][k][0], TRAMOS[s][k][1]));
                }
            }
        }
        rutaIndice = 0;
        destino = i;
        caminando = true;
    }

    @Override
    protected void actualizar(float dt) {
        tiempo += dt;
        if (caminando) {
            float avance = VELOCIDAD * dt;
            while (avance > 0 && rutaIndice < ruta.size()) {
                Vector2 obj = ruta.get(rutaIndice);
                float dx = obj.x - posicion.x, dy = obj.y - posicion.y;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                if (Math.abs(dx) > 2) {
                    mirandoIzquierda = dx < 0;
                }
                if (d <= avance) {
                    posicion.set(obj);
                    avance -= d;
                    rutaIndice++;
                } else {
                    posicion.add(dx / d * avance, dy / d * avance);
                    avance = 0;
                }
            }
            if (rutaIndice >= ruta.size()) {
                caminando = false;
                partida.setPosicionMapa(destino);
                juego.getSesion().guardarPartida();
                mostrarVentanaNivel(destino);
            }
        }
        if (revelando) {
            tiempoRevelado += dt;
            if (tiempoRevelado >= 1.8f) {
                int nuevo = partida.getNivelesRevelados();
                partida.setNivelesRevelados(nuevo + 1);
                juego.getSesion().guardarPartida();
                juego.sonido(HiloAudio.Efecto.ACIERTO);
                juego.mensajes.mostrar(t("nivelDesbloqueado", nuevo + 1));
                tiempoRevelado = 0;
                revelando = partida.getNivelesRevelados() < partida.getNivelesDesbloqueados();
            }
        }
    }

    @Override
    protected void dibujarContenido(SpriteBatch b, float dt) {
        for (int s = 0; s < TRAMOS.length; s++) {
            if (s + 1 < partida.getNivelesRevelados()) {
                dibujarTramo(b, s, 1f);
            } else if (revelando && s + 1 == partida.getNivelesRevelados()) {
                dibujarTramo(b, s, Math.min(1f, tiempoRevelado / 1.4f));
            }
        }
        for (int i = 0; i < NODOS.length; i++) {
            dibujarNodo(b, i);
        }
        dibujarPersonaje(b);
    }

    private void dibujarTramo(SpriteBatch b, int s, float fraccion) {
        float[][] pts = TRAMOS[s];
        float total = 0;
        for (int k = 1; k < pts.length; k++) {
            total += Vector2.dst(pts[k - 1][0], pts[k - 1][1], pts[k][0], pts[k][1]);
        }
        float limite = total * fraccion;
        float recorrido = 0;
        int indice = 0;
        TextureRegion brillo = rec.generada("brillo");
        TextureRegion circ = rec.generada("circulo");
        for (int k = 1; k < pts.length; k++) {
            float ax = pts[k - 1][0], ay = pts[k - 1][1], bx = pts[k][0], by = pts[k][1];
            float largo = Vector2.dst(ax, ay, bx, by);
            for (float d = (indice == 0 ? 60 : 0); d < largo; d += 36) {
                if (recorrido + d > limite || recorrido + d > total - 50) {
                    break;
                }
                float px = ax + (bx - ax) * d / largo;
                float py = ay + (by - ay) * d / largo;
                float a = 0.55f + 0.45f * (float) Math.sin(tiempo * 5 - indice * 0.6f);
                b.setColor(1f, 0.85f, 0.3f, 0.55f * a);
                b.draw(brillo, px - 26, py - 26, 52, 52);
                b.setColor(1f, 0.95f, 0.6f, 0.95f);
                b.draw(circ, px - 8, py - 8, 16, 16);
                indice++;
            }
            recorrido += largo;
        }
        b.setColor(Color.WHITE);
    }

    private void dibujarNodo(SpriteBatch b, int i) {
        float x = NODOS[i][0], y = NODOS[i][1];
        boolean disponible = partida.estaDesbloqueado(i) && revelado(i);
        if (!disponible) {
            b.setColor(0, 0, 0.05f, 0.55f);
            b.draw(rec.generada("circulo"), x - 62, y - 62, 124, 124);
            b.setColor(Color.WHITE);
            TextureRegion candado = rec.region("lock_01.png");
            b.draw(candado, x - 36, y - 40, 72, 98);
            return;
        }
        if (!partida.estaCompletado(i)) {
            float s = 1f + 0.12f * (float) Math.sin(tiempo * 4);
            b.setColor(1f, 0.85f, 0.35f, 0.85f);
            float w = 250 * s;
            b.draw(rec.generada("brillo"), x - w / 2, y - w / 2, w, w);
            b.setColor(Color.WHITE);
            return;
        }
        int max = NivelBase.crearMaxEstrellas(i + 1);
        int tiene = partida.getEstrellas(i);
        TextureRegion est1 = rec.recorte("estrella_01.png");
        float ancho = 52;
        float x0 = x - (max * ancho + (max - 1) * 4) / 2;
        for (int k = 0; k < max; k++) {
            if (k < tiene) {
                b.setColor(Color.WHITE);
            } else {
                b.setColor(0.25f, 0.25f, 0.3f, 0.9f);
            }
            float sy = y + 52 + (max == 3 && k == 1 ? 14 : 0);
            b.draw(est1, x0 + k * (ancho + 4), sy, ancho, ancho * est1.getRegionHeight() / est1.getRegionWidth());
        }
        b.setColor(Color.WHITE);
        BitmapFont f = est.f30;
        String p = String.valueOf(partida.getMejorPuntaje(i));
        layout.setText(f, p);
        est.redondeado(new Color(0, 0, 0, 0.6f)).draw(b, x - layout.width / 2 - 18, y - 100, layout.width + 36, 52);
        f.setColor(Estilos.DORADO);
        f.draw(b, p, x - layout.width / 2, y - 62);
        f.setColor(Color.WHITE);
    }

    private void dibujarPersonaje(SpriteBatch b) {
        int av = juego.getSesion().getUsuario().getAvatar();
        int cuadro = 0;
        if (caminando) {
            cuadro = ((int) (tiempo / 0.13f)) % 2 == 0 ? 1 : 2;
        }
        TextureRegion r = rec.frameAvatar(av, cuadro);
        float alto = 170;
        float ancho = alto * r.getRegionWidth() / r.getRegionHeight();
        float pie = posicion.y - 34 + (caminando ? Math.abs((float) Math.sin(tiempo * 12)) * 6 : 0);
        b.setColor(0, 0, 0, 0.3f);
        b.draw(rec.generada("circulo"), posicion.x - 60, pie - 14, 120, 34);
        b.setColor(Color.WHITE);
        if (mirandoIzquierda) {
            b.draw(r, posicion.x + ancho / 2, pie, -ancho, alto);
        } else {
            b.draw(r, posicion.x - ancho / 2, pie, ancho, alto);
        }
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

    private void mostrarVentanaNivel(int i) {
        ventanaAbierta = true;
        Table v = velo();
        Table caja = new Table();
        caja.setBackground(est.redondeado(new Color(0.02f, 0.02f, 0.04f, 0.78f)));
        caja.pad(50, 60, 60, 60);
        caja.add(etiqueta(t("nivelN", i + 1), "grande")).padBottom(10).row();
        caja.add(etiqueta(t("dificultad" + (i + 1)), "mediano")).padBottom(8).row();
        caja.add(etiqueta(t("tiempoLimite", mmss(NivelBase.crear(i + 1).getTiempoLimite())), "chico")).padBottom(20).row();
        if (partida.estaCompletado(i)) {
            Label l = etiqueta(t("mejor", partida.getMejorPuntaje(i)) + "  ·  "
                    + t("res.estrellas", partida.getEstrellas(i), NivelBase.crearMaxEstrellas(i + 1)), "default");
            l.setColor(Estilos.DORADO);
            caja.add(l).padBottom(20).row();
        }
        caja.add(boton(t("jugar"), "verdeGrande", () -> {
            v.remove();
            ventanaAbierta = false;
            juego.navegador.ir(new PantallaJuego(juego, i + 1));
        })).minWidth(470).height(150).padTop(16).padBottom(30).row();
        caja.add(boton(t("salir"), "rojoGrande", () -> {
            v.remove();
            ventanaAbierta = false;
        })).minWidth(470).height(150);
        v.add(caja).width(900);
        stage.addActor(v);
    }

    private void mostrarPausa() {
        if (ventanaAbierta) {
            return;
        }
        ventanaAbierta = true;
        Table v = velo();
        Table caja = new Table();
        caja.setBackground(est.redondeado(new Color(0.02f, 0.02f, 0.04f, 0.78f)));
        caja.pad(50, 60, 60, 60);
        caja.add(etiqueta(t("pausa"), "grande")).colspan(2).padBottom(40).row();
        caja.add(boton(t("reanudar"), "marron", () -> {
            v.remove();
            ventanaAbierta = false;
        })).width(500).height(124).padRight(40);
        caja.add(botonImagen(rec.recorte("sonido_01.png"), 170, () -> mostrarPanelAudio(null))).size(170, 150).row();
        caja.add(boton(t("salir"), "marron", () -> {
            juego.getSesion().guardarTodo();
            juego.navegador.regresar();
        })).width(500).height(124).padRight(40).padTop(36);
        caja.add(botonImagen(rec.recorte("guardar_01.png"), 150, () -> {
            juego.getSesion().guardarTodo();
            juego.sonido(HiloAudio.Efecto.ACIERTO);
            juego.mensajes.mostrar(t("partidaGuardada"));
        })).size(150, 160).padTop(36);
        v.add(caja).width(940);
        stage.addActor(v);
    }
}
