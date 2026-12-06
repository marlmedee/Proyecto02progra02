package proyecto02progra02.datos;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class GestorUsuarios {
    public enum ResultadoLogin {
        OK, CAMPOS_VACIOS, NO_EXISTE, CONTRASENA_INCORRECTA, ARCHIVO_DANADO
    }

    public enum ResultadoRegistro {
        OK, CAMPOS_VACIOS, USUARIO_CON_ESPACIOS, USUARIO_INVALIDO, USUARIO_EXISTE,
        CONTRASENA_DEBIL, NO_COINCIDEN, ERROR_ARCHIVO
    }

    public static class DatosSesion {
        public Usuario usuario;
        public Preferencias preferencias;
        public Estadisticas estadisticas;
    }

    public static class EntradaRanking {
        public final String usuario;
        public final String nombre;
        public final int avatar;
        public final int puntaje;
        public final int niveles;

        EntradaRanking(String usuario, String nombre, int avatar, int puntaje, int niveles) {
            this.usuario = usuario;
            this.nombre = nombre;
            this.avatar = avatar;
            this.puntaje = puntaje;
            this.niveles = niveles;
        }
    }

    private GestorUsuarios() {
    }

    public static boolean existe(String usuario) {
        return GestorArchivos.archivo(usuario, GestorArchivos.PERFIL).isFile();
    }

    public static ResultadoRegistro registrar(String usuario, String nombre, String contrasena, String confirmacion) {
        if (usuario.isEmpty() || nombre.trim().isEmpty() || contrasena.isEmpty() || confirmacion.isEmpty()) {
            return ResultadoRegistro.CAMPOS_VACIOS;
        }
        if (usuario.chars().anyMatch(Character::isWhitespace)) {
            return ResultadoRegistro.USUARIO_CON_ESPACIOS;
        }
        if (!usuario.matches("[A-Za-z0-9_.-]{3,20}")) {
            return ResultadoRegistro.USUARIO_INVALIDO;
        }
        if (existe(usuario)) {
            return ResultadoRegistro.USUARIO_EXISTE;
        }
        if (!Seguridad.esValida(contrasena)) {
            return ResultadoRegistro.CONTRASENA_DEBIL;
        }
        if (!contrasena.equals(confirmacion)) {
            return ResultadoRegistro.NO_COINCIDEN;
        }
        byte[] sal = Seguridad.nuevaSal();
        Usuario u = new Usuario(usuario, nombre.trim(), Seguridad.hash(contrasena, sal), sal);
        File carpeta = GestorArchivos.carpetaUsuario(usuario);
        boolean ok = carpeta.mkdirs() || carpeta.isDirectory();
        ok &= GestorArchivos.carpetaPartidas(usuario).mkdirs() || GestorArchivos.carpetaPartidas(usuario).isDirectory();
        ok &= GestorArchivos.guardar(GestorArchivos.archivo(usuario, GestorArchivos.PERFIL), u);
        ok &= GestorArchivos.guardar(GestorArchivos.archivo(usuario, GestorArchivos.PREFERENCIAS), new Preferencias());
        ok &= GestorArchivos.guardar(GestorArchivos.archivo(usuario, GestorArchivos.ESTADISTICAS), new Estadisticas());
        return ok ? ResultadoRegistro.OK : ResultadoRegistro.ERROR_ARCHIVO;
    }

    public static ResultadoLogin validar(String usuario, String contrasena) {
        if (usuario.trim().isEmpty() || contrasena.isEmpty()) {
            return ResultadoLogin.CAMPOS_VACIOS;
        }
        File perfil = GestorArchivos.archivo(usuario.trim(), GestorArchivos.PERFIL);
        if (!perfil.isFile()) {
            return ResultadoLogin.NO_EXISTE;
        }
        Usuario u = GestorArchivos.leer(perfil, Usuario.class);
        if (u == null) {
            return ResultadoLogin.ARCHIVO_DANADO;
        }
        return Seguridad.verificar(contrasena, u.getSal(), u.getHashContrasena())
                ? ResultadoLogin.OK : ResultadoLogin.CONTRASENA_INCORRECTA;
    }

    public static DatosSesion cargar(String usuario) {
        DatosSesion d = new DatosSesion();
        d.usuario = GestorArchivos.leer(GestorArchivos.archivo(usuario, GestorArchivos.PERFIL), Usuario.class);
        if (d.usuario == null) {
            return null;
        }
        String u = d.usuario.getNombreUsuario();
        GestorArchivos.carpetaPartidas(u).mkdirs();
        d.preferencias = GestorArchivos.leer(GestorArchivos.archivo(u, GestorArchivos.PREFERENCIAS), Preferencias.class);
        if (d.preferencias == null) {
            d.preferencias = new Preferencias();
            GestorArchivos.guardar(GestorArchivos.archivo(u, GestorArchivos.PREFERENCIAS), d.preferencias);
        }
        d.estadisticas = GestorArchivos.leer(GestorArchivos.archivo(u, GestorArchivos.ESTADISTICAS), Estadisticas.class);
        if (d.estadisticas == null) {
            d.estadisticas = new Estadisticas();
            GestorArchivos.guardar(GestorArchivos.archivo(u, GestorArchivos.ESTADISTICAS), d.estadisticas);
        }
        d.usuario.registrarInicioSesion();
        GestorArchivos.guardar(GestorArchivos.archivo(u, GestorArchivos.PERFIL), d.usuario);
        return d;
    }

    public static Partida[] listarPartidas(String usuario) {
        Partida[] p = new Partida[3];
        for (int i = 0; i < 3; i++) {
            p[i] = GestorArchivos.leer(GestorArchivos.archivoPartida(usuario, i + 1), Partida.class);
        }
        return p;
    }

    public static Partida crearPartida(String usuario) {
        Partida[] p = listarPartidas(usuario);
        for (int i = 0; i < 3; i++) {
            if (p[i] == null) {
                Partida nueva = new Partida(i + 1);
                GestorArchivos.guardar(GestorArchivos.archivoPartida(usuario, i + 1), nueva);
                return nueva;
            }
        }
        return null;
    }

    public static boolean eliminarPartida(String usuario, int numero) {
        return GestorArchivos.borrarRecursivo(GestorArchivos.archivoPartida(usuario, numero));
    }

    public static boolean eliminarCuenta(String usuario) {
        return GestorArchivos.borrarRecursivo(GestorArchivos.carpetaUsuario(usuario));
    }

    public static List<EntradaRanking> ranking(int maximo) {
        List<File> perfiles = new ArrayList<>();
        GestorArchivos.buscarRecursivo(GestorArchivos.carpetaUsuarios(), GestorArchivos.PERFIL, perfiles);
        List<EntradaRanking> lista = new ArrayList<>();
        for (File f : perfiles) {
            Usuario u = GestorArchivos.leer(f, Usuario.class);
            if (u == null) {
                continue;
            }
            Estadisticas e = GestorArchivos.leer(new File(f.getParentFile(), GestorArchivos.ESTADISTICAS), Estadisticas.class);
            int puntaje = e == null ? 0 : e.getPuntajeGeneral();
            int niveles = e == null ? 0 : e.getNivelesCompletados();
            lista.add(new EntradaRanking(u.getNombreUsuario(), u.getNombreCompleto(), u.getAvatar(), puntaje, niveles));
        }
        lista.sort((a, b) -> b.puntaje != a.puntaje ? Integer.compare(b.puntaje, a.puntaje)
                : a.usuario.compareToIgnoreCase(b.usuario));
        return lista.size() > maximo ? new ArrayList<>(lista.subList(0, maximo)) : lista;
    }
}
