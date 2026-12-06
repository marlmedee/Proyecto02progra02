package proyecto02progra02;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import proyecto02progra02.audio.GestorAudio;
import proyecto02progra02.datos.GestorArchivos;
import proyecto02progra02.datos.Preferencias;
import proyecto02progra02.datos.Sesion;
import proyecto02progra02.hilos.HiloAudio;
import proyecto02progra02.hilos.HiloGuardado;
import proyecto02progra02.i18n.Textos;
import proyecto02progra02.pantallas.Navegador;
import proyecto02progra02.pantallas.PantallaInicio;
import proyecto02progra02.pantallas.PantallaLogin;
import proyecto02progra02.ui.ColaMensajes;
import proyecto02progra02.ui.Estilos;
import proyecto02progra02.ui.Recursos;

public class Juego extends Game {
    public static final float ANCHO = 1080;
    public static final float ALTO = 1920;

    public SpriteBatch batch;
    public Recursos recursos;
    public Estilos estilos;
    public GestorAudio audio;
    public HiloAudio hiloAudio;
    public HiloGuardado hiloGuardado;
    public Navegador navegador;
    public ColaMensajes mensajes;
    private Sesion sesion;
    private FitViewport vistaMensajes;

    @Override
    public void create() {
        GestorArchivos.verificarEstructura();
        Textos.setIdioma(GestorArchivos.leerIdiomaSistema());
        batch = new SpriteBatch();
        recursos = new Recursos();
        estilos = new Estilos(recursos);
        audio = new GestorAudio();
        mensajes = new ColaMensajes();
        vistaMensajes = new FitViewport(ANCHO, ALTO);
        hiloAudio = new HiloAudio();
        hiloAudio.start();
        hiloGuardado = new HiloGuardado();
        hiloGuardado.start();
        aplicarAudio(new Preferencias());
        navegador = new Navegador(this);
        navegador.ir(new PantallaInicio(this));
    }

    @Override
    public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.1f);
        super.render();
        audio.actualizar(dt);
        vistaMensajes.apply();
        batch.setProjectionMatrix(vistaMensajes.getCamera().combined);
        batch.begin();
        mensajes.dibujar(batch, estilos, dt, ANCHO, ALTO);
        batch.end();
    }

    @Override
    public void resize(int w, int h) {
        super.resize(w, h);
        vistaMensajes.update(w, h, true);
    }

    public Sesion getSesion() {
        return sesion;
    }

    public void iniciarSesion(Sesion s) {
        sesion = s;
        Textos.setIdioma(s.getPreferencias().getIdioma());
        GestorArchivos.guardarIdiomaSistema(s.getPreferencias().getIdioma());
        aplicarAudio(s.getPreferencias());
        hiloGuardado.setSolicitudAutoguardado(() -> Gdx.app.postRunnable(() -> {
            if (sesion != null) {
                sesion.guardarTodo();
            }
        }));
    }

    public void cerrarSesion() {
        if (sesion != null) {
            sesion.guardarTodo();
            hiloGuardado.vaciarPendientes();
        }
        hiloGuardado.setSolicitudAutoguardado(null);
        sesion = null;
        aplicarAudio(new Preferencias());
        mensajes.vaciar();
        navegador.reiniciarCon(new PantallaInicio(this));
        navegador.ir(new PantallaLogin(this, null));
    }

    public void descartarSesion() {
        hiloGuardado.setSolicitudAutoguardado(null);
        sesion = null;
        aplicarAudio(new Preferencias());
        navegador.reiniciarCon(new PantallaInicio(this));
    }

    public void aplicarAudio(Preferencias p) {
        audio.aplicar(p);
        hiloAudio.configurar(p.getVolumenEfectos(), p.isSilencio());
    }

    public void sonido(HiloAudio.Efecto e) {
        hiloAudio.reproducir(e);
    }

    public void salir() {
        Gdx.app.exit();
    }

    @Override
    public void dispose() {
        if (sesion != null) {
            sesion.guardarTodo();
        }
        hiloGuardado.vaciarPendientes();
        navegador.liberarTodo();
        hiloGuardado.detener();
        hiloAudio.detener();
        audio.dispose();
        estilos.dispose();
        recursos.dispose();
        batch.dispose();
    }
}
