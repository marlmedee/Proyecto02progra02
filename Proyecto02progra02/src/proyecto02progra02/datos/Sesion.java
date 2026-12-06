package proyecto02progra02.datos;

import java.io.IOException;
import java.io.Serializable;
import proyecto02progra02.hilos.HiloGuardado;

public class Sesion {
    private final Usuario usuario;
    private final Preferencias preferencias;
    private final Estadisticas estadisticas;
    private Partida partida;
    private final HiloGuardado guardado;

    public Sesion(GestorUsuarios.DatosSesion d, HiloGuardado guardado) {
        this.usuario = d.usuario;
        this.preferencias = d.preferencias;
        this.estadisticas = d.estadisticas;
        this.guardado = guardado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNombreUsuario() {
        return usuario.getNombreUsuario();
    }

    public Preferencias getPreferencias() {
        return preferencias;
    }

    public Estadisticas getEstadisticas() {
        return estadisticas;
    }

    public Partida getPartida() {
        return partida;
    }

    public void setPartida(Partida p) {
        partida = p;
    }

    private void enviar(String archivo, Serializable o) {
        enviar(GestorArchivos.archivo(getNombreUsuario(), archivo), o);
    }

    private void enviar(java.io.File destino, Serializable o) {
        try {
            guardado.guardar(destino, GestorArchivos.serializar(o));
        } catch (IOException e) {
            System.err.println("No se pudo preparar el guardado: " + e.getMessage());
        }
    }

    public void guardarPerfil() {
        enviar(GestorArchivos.PERFIL, usuario);
    }

    public void guardarPreferencias() {
        enviar(GestorArchivos.PREFERENCIAS, preferencias);
    }

    public void guardarEstadisticas() {
        enviar(GestorArchivos.ESTADISTICAS, estadisticas);
    }

    public void guardarPartida() {
        if (partida != null) {
            partida.tocar();
            enviar(GestorArchivos.archivoPartida(getNombreUsuario(), partida.getNumero()), partida);
        }
    }

    public void guardarTodo() {
        guardarPerfil();
        guardarPreferencias();
        guardarEstadisticas();
        guardarPartida();
    }
}
