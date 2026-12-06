package proyecto02progra02.datos;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;

public final class GestorArchivos {
    public static final String PERFIL = "perfil.dat";
    public static final String PREFERENCIAS = "preferencias.dat";
    public static final String ESTADISTICAS = "estadisticas.dat";
    public static final String CARPETA_PARTIDAS = "partidas";

    private static final Object CANDADO = new Object();
    private static File base = new File("datos");

    private GestorArchivos() {
    }

    public static void setBase(File carpeta) {
        base = carpeta;
    }

    public static File carpetaBase() {
        return base;
    }

    public static File carpetaUsuarios() {
        return new File(base, "usuarios");
    }

    public static File carpetaUsuario(String usuario) {
        return new File(carpetaUsuarios(), usuario.toLowerCase());
    }

    public static File archivo(String usuario, String nombre) {
        return new File(carpetaUsuario(usuario), nombre);
    }

    public static File carpetaPartidas(String usuario) {
        return new File(carpetaUsuario(usuario), CARPETA_PARTIDAS);
    }

    public static File archivoPartida(String usuario, int numero) {
        return new File(carpetaPartidas(usuario), "partida_" + numero + ".dat");
    }

    public static void verificarEstructura() {
        if (!carpetaUsuarios().exists() && !carpetaUsuarios().mkdirs()) {
            System.err.println("No se pudo crear la carpeta de datos: " + carpetaUsuarios().getAbsolutePath());
        }
    }

    public static byte[] serializar(Serializable objeto) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(objeto);
        }
        return bytes.toByteArray();
    }

    public static boolean escribirBytes(File destino, byte[] datos) {
        synchronized (CANDADO) {
            try {
                File carpeta = destino.getParentFile();
                if (carpeta != null && !carpeta.exists()) {
                    carpeta.mkdirs();
                }
                File temporal = new File(destino.getPath() + ".tmp");
                try (FileOutputStream out = new FileOutputStream(temporal)) {
                    out.write(datos);
                    out.getFD().sync();
                }
                try {
                    Files.move(temporal.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException e) {
                    Files.move(temporal.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
                return true;
            } catch (IOException e) {
                System.err.println("Error al guardar " + destino + ": " + e.getMessage());
                return false;
            }
        }
    }

    public static boolean guardar(File destino, Serializable objeto) {
        try {
            return escribirBytes(destino, serializar(objeto));
        } catch (IOException e) {
            System.err.println("Error al serializar " + destino + ": " + e.getMessage());
            return false;
        }
    }

    public static <T> T leer(File archivo, Class<T> tipo) {
        synchronized (CANDADO) {
            if (!archivo.isFile()) {
                return null;
            }
            try {
                byte[] datos = Files.readAllBytes(archivo.toPath());
                try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(datos))) {
                    Object o = in.readObject();
                    return tipo.cast(o);
                }
            } catch (IOException | ClassNotFoundException | ClassCastException e) {
                System.err.println("Archivo dañado " + archivo + ": " + e.getMessage());
                File danado = new File(archivo.getPath() + ".danado");
                try {
                    Files.move(archivo.toPath(), danado.toPath(), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ex) {
                    System.err.println("No se pudo apartar el archivo dañado: " + ex.getMessage());
                }
                return null;
            }
        }
    }

    public static boolean borrarRecursivo(File f) {
        synchronized (CANDADO) {
            return borrar(f);
        }
    }

    private static boolean borrar(File f) {
        if (f == null || !f.exists()) {
            return true;
        }
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos != null) {
                for (File hijo : hijos) {
                    borrar(hijo);
                }
            }
        }
        return f.delete();
    }

    public static void buscarRecursivo(File carpeta, String nombre, List<File> encontrados) {
        if (carpeta == null || !carpeta.exists()) {
            return;
        }
        if (carpeta.isFile()) {
            if (carpeta.getName().equals(nombre)) {
                encontrados.add(carpeta);
            }
            return;
        }
        File[] hijos = carpeta.listFiles();
        if (hijos == null) {
            return;
        }
        for (File hijo : hijos) {
            buscarRecursivo(hijo, nombre, encontrados);
        }
    }

    @SuppressWarnings("unchecked")
    public static String leerIdiomaSistema() {
        HashMap<String, String> m = leer(new File(base, "sistema.dat"), HashMap.class);
        return m == null || m.get("idioma") == null ? "es" : m.get("idioma");
    }

    public static void guardarIdiomaSistema(String idioma) {
        HashMap<String, String> m = new HashMap<>();
        m.put("idioma", idioma);
        guardar(new File(base, "sistema.dat"), m);
    }
}
