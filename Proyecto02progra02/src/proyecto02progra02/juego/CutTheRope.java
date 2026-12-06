 package proyecto02progra02.juego;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import java.util.ArrayList;
import java.util.List;
import proyecto02progra02.estructuras.Pila;
import proyecto02progra02.juego.elementos.Ancla;
import proyecto02progra02.juego.elementos.Burbuja;
import proyecto02progra02.juego.elementos.BolaNavidad;
import proyecto02progra02.juego.elementos.ElementoJuego;
import proyecto02progra02.juego.elementos.Estrella;
import proyecto02progra02.juego.elementos.Personaje;
import proyecto02progra02.juego.fisica.Cuerda;
import proyecto02progra02.juego.fisica.NodoCuerda;
import proyecto02progra02.juego.fisica.Particula;
import proyecto02progra02.juego.niveles.NivelBase;
import proyecto02progra02.ui.Recursos;

public class CutTheRope extends JuegoBase {
    public static final float GRAVEDAD = -2300f;
    private static final float EMPUJE_BURBUJA = 900f;
    private static final int ITERACIONES = 24;

    public static class RegistroCorte {
        public final int cuerda;
        public final float tiempo;
        public final int segmentosSueltos;
        public final int segmentosConectados;

        RegistroCorte(int cuerda, float tiempo, int sueltos, int conectados) {
            this.cuerda = cuerda;
            this.tiempo = tiempo;
            this.segmentosSueltos = sueltos;
            this.segmentosConectados = conectados;
        }
    }

    private final NivelBase nivel;
    private final int avatar;
    private final List<ElementoJuego> elementos = new ArrayList<>();
    private final List<Cuerda> cuerdas = new ArrayList<>();
    private final Pila<RegistroCorte> pilaCortes = new Pila<>();
    private BolaNavidad bola;
    private Personaje personaje;
    private float tiempo;
    private float tiempoQuieto;
    private boolean victoriaEncolada;

    public CutTheRope(NivelBase nivel, int avatar, int vidas) {
        this.nivel = nivel;
        this.avatar = avatar;
        this.estado = new EstadoNivel(vidas, nivel.getMaxEstrellas(), nivel.getTiempoLimite());
    }
    @Override
    public void iniciar() {
        synchronized (candado) {
            construirEscena();
        }
    }

    private void construirEscena() {
        elementos.clear();
        cuerdas.clear();
        bola = null;
        personaje = null;
        tiempo = 0;
        tiempoQuieto = 0;
        victoriaEncolada = false;
        nivel.construir(this);
        elementos.sort((a, b) -> Integer.compare(a.capa(), b.capa()));
        presimular();
    }
    private void presimular() {
        for (int i = 0; i < 360; i++) {
            Particula p = bola.getParticula();
            p.integrar(0, GRAVEDAD, 1 / 120f, 0.9f);
            for (Cuerda c : cuerdas) {
                c.integrar(0, GRAVEDAD, 1 / 120f);
            }
            restricciones();
        }
        bola.getParticula().colocar(bola.getParticula().x, bola.getParticula().y);
        for (Cuerda c : cuerdas) {
            NodoCuerda n = c.getAncla();
            while (n != null) {
                n.p.colocar(n.p.x, n.p.y);
                n = n.siguiente;
            }
        }
    }

    public BolaNavidad crearBolaNavidad(float x, float y, String imagen) {
        bola = new BolaNavidad(x, y, imagen);
        elementos.add(bola);
        return bola;
    }

    public Personaje crearPersonaje(float x, float pies) {
        personaje = new Personaje(x, pies, avatar);
        elementos.add(personaje);
        return personaje;
    }

    public void agregar(ElementoJuego e) {
        elementos.add(e);
    }

    public Cuerda atar(Ancla ancla, float holgura) {
        elementos.add(ancla);
        Cuerda c = new Cuerda(new Particula(ancla.getX(), ancla.getY(), 0), bola.getParticula(), holgura);
        cuerdas.add(c);
        return c;
    }
    @Override
    public void actualizar(float dt) {
        EstadoNivel.Fase fase = estado.getFase();
        float tf = estado.avanzarTiempoFase(dt);
        switch (fase) {
            case PERDIENDO_VIDA:
                animar(dt);
                if (tf > 1.5f) {
                    if (estado.getVidas() > 0) {
                        estado.setFase(EstadoNivel.Fase.REINICIANDO);
                    } else {
                        estado.setFase(EstadoNivel.Fase.DERROTA_VIDAS);
                        sonido("FALLO");
                    }
                }
                return;
            case REINICIANDO:
                construirEscena();
                estado.reiniciarEstrellas();
                pilaCortes.vaciar();
                estado.setFase(EstadoNivel.Fase.JUGANDO);
                return;
            case VICTORIA:
                animar(dt);
                actualizarCuerdas(dt);
                return;
            case DERROTA_TIEMPO:
            case DERROTA_VIDAS:
                animar(dt);
                return;
            default:
                pasoFisica(dt);
        }
    }

    private void animar(float dt) {
        for (ElementoJuego e : elementos) {
            if (e instanceof Personaje || e instanceof Estrella) {
                e.actualizar(dt, tiempo);
            }
        }
    }

    private void pasoFisica(float dt) {
        tiempo += dt;
        for (ElementoJuego e : elementos) {
            e.actualizar(dt, tiempo);
        }
        Particula p = bola.getParticula();
        if (bola.isEnBurbuja()) {
            float vaiven = (float) Math.sin(tiempo * 2.2f) * 60f;
            p.integrar(vaiven, EMPUJE_BURBUJA, dt, 0.97f);
        } else {
            p.integrar(0, GRAVEDAD, dt, 0.9985f);
        }
        for (Cuerda c : cuerdas) {
            c.integrar(0, GRAVEDAD, dt);
        }
        restricciones();
        for (ElementoJuego e : elementos) {
            e.interactuar(bola, this);
        }
        actualizarCuerdas(dt);
        revisarFueraDePantalla();
        revisarAtascado(dt);
        if (!victoriaEncolada && verificarVictoria()) {
            victoriaEncolada = true;
            encolar(new EventoJuego(EventoJuego.Tipo.VICTORIA));
        }
    }

    private void restricciones() {
        for (int i = 0; i < ITERACIONES; i++) {
            for (Cuerda c : cuerdas) {
                c.resolver();
            }
            for (Cuerda c : cuerdas) {
                c.restringirLongitud();
            }
        }
    }

    private void actualizarCuerdas(float dt) {
        for (Cuerda c : cuerdas) {
            c.actualizarDesvanecer(dt);
        }
    }

    private void revisarFueraDePantalla() {
        Particula p = bola.getParticula();
        if (!bola.isGolpeado() && (p.y < -220 || p.y > 2150 || p.x < -260 || p.x > 1340)) {
            bola.setGolpeado(true);
            encolar(new EventoJuego(EventoJuego.Tipo.FUERA_PANTALLA));
        }
    }
    private void revisarAtascado(float dt) {
        boolean atado = false;
        for (Cuerda c : cuerdas) {
            atado |= !c.estaCortada();
        }
        Particula p = bola.getParticula();
        float v = (float) Math.hypot(p.x - p.px, p.y - p.py) / dt;
        if (!atado && !bola.isEnBurbuja() && v < 8f) {
            tiempoQuieto += dt;
            if (tiempoQuieto > 2.5f && !bola.isGolpeado()) {
                bola.setGolpeado(true);
                encolar(new EventoJuego(EventoJuego.Tipo.ATASCADO));
            }
        } else {
            tiempoQuieto = 0;
        }
    }

    @Override
    public boolean verificarVictoria() {
        if (bola == null || personaje == null || !bola.isVisible() || bola.isGolpeado()) {
            return false;
        }
        float dx = bola.getX() - personaje.objetivoX();
        float dy = bola.getY() - personaje.objetivoY();
        return dx * dx + dy * dy < Personaje.RADIO_ATRAPAR * Personaje.RADIO_ATRAPAR;
    }

    @Override
    protected void procesarEvento(EventoJuego e) {
        EstadoNivel.Fase fase = estado.getFase();
        switch (e.tipo) {
            case CORTE:
                if (fase == EstadoNivel.Fase.JUGANDO) {
                    cortar(e.x1, e.y1, e.x2, e.y2);
                }
                break;
            case TOQUE:
                if (fase == EstadoNivel.Fase.JUGANDO && bola.isEnBurbuja()) {
                    float dx = e.x1 - bola.getX();
                    float dy = e.y1 - bola.getY();
                    if (dx * dx + dy * dy < 140 * 140) {
                        bola.setEnBurbuja(false);
                        sonido("BURBUJA");
                    }
                }
                break;
            case ESTRELLA:
                if (fase == EstadoNivel.Fase.JUGANDO) {
                    ((Estrella) e.origen).recoger();
                    estado.sumarEstrella();
                    sonido("ACIERTO");
                }
                break;
            case BURBUJA_ATRAPA:
                if (fase == EstadoNivel.Fase.JUGANDO) {
                    bola.setEnBurbuja(true);
                    Particula p = bola.getParticula();
                    p.setVelocidad(p.velX(1 / 120f) * 0.2f, 0, 1 / 120f);
                    sonido("BURBUJA");
                }
                break;
            case CHOQUE_SIERRA:
            case CHOQUE_PICOS:
            case FUERA_PANTALLA:
            case ATASCADO:
                if (fase == EstadoNivel.Fase.JUGANDO) {
                    estado.perderVida();
                    estado.setFase(EstadoNivel.Fase.PERDIENDO_VIDA);
                    sonido("VIDA");
                    if (e.tipo != EventoJuego.Tipo.FUERA_PANTALLA) {
                        bola.setVisible(false);
                    }
                }
                break;
            case VICTORIA:
                if (fase == EstadoNivel.Fase.JUGANDO) {
                    estado.setFase(EstadoNivel.Fase.VICTORIA);
                    bola.setVisible(false);
                    personaje.celebrar();
                    sonido("VICTORIA");
                }
                break;
            case TIEMPO_AGOTADO:
                if (fase == EstadoNivel.Fase.JUGANDO) {
                    estado.setFase(EstadoNivel.Fase.DERROTA_TIEMPO);
                    sonido("FALLO");
                }
                break;
            default:
                break;
        }
    }

    private void cortar(float x1, float y1, float x2, float y2) {
        for (int i = 0; i < cuerdas.size(); i++) {
            Cuerda c = cuerdas.get(i);
            NodoCuerda n = c.buscarCruce(x1, y1, x2, y2);
            if (n != null) {
                int conectados = c.contarConectados(c.getAncla());
                int sueltos = c.cortar(n);
                pilaCortes.apilar(new RegistroCorte(i, estado.getTiempoUsado(), sueltos, conectados));
                estado.sumarCorte();
                sonido("CORTE");
            }
        }
    }
    public void reiniciarCompleto() {
        synchronized (candado) {
            eventos.vaciar();
            pilaCortes.vaciar();
            estado.reiniciarTodo();
            construirEscena();
        }
    }

    public List<RegistroCorte> vaciarHistorialCortes() {
        synchronized (candado) {
            List<RegistroCorte> lista = new ArrayList<>();
            while (!pilaCortes.estaVacia()) {
                lista.add(pilaCortes.desapilar());
            }
            return lista;
        }
    }

    @Override
    public void dibujar(SpriteBatch batch, Recursos r) {
        synchronized (candado) {
            boolean cuerdasDibujadas = false;
            for (ElementoJuego e : elementos) {
                if (!cuerdasDibujadas && e.capa() >= 5) {
                    for (Cuerda c : cuerdas) {
                        c.dibujar(batch, r.pixel());
                    }
                    cuerdasDibujadas = true;
                }
                e.dibujar(batch, r, tiempo);
            }
        }
    }

    public NivelBase getNivel() {
        return nivel;
    }

    public BolaNavidad getBolaNavidad() {
        return bola;
    }

    public Personaje getPersonaje() {
        return personaje;
    }

    public List<Cuerda> getCuerdas() {
        return cuerdas;
    }

    public float getTiempo() {
        return tiempo;
    }
}
