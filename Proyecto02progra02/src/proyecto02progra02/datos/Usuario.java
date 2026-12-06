package proyecto02progra02.datos;

import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombreUsuario;
    private String nombreCompleto;
    private byte[] hashContrasena;
    private byte[] sal;
    private final long fechaRegistro;
    private long ultimaSesion;
    private long sesionAnterior;
    private int avatar;

    public Usuario(String nombreUsuario, String nombreCompleto, byte[] hash, byte[] sal) {
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.hashContrasena = hash;
        this.sal = sal;
        this.fechaRegistro = System.currentTimeMillis();
        this.ultimaSesion = fechaRegistro;
        this.sesionAnterior = 0;
        this.avatar = 0;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public byte[] getHashContrasena() {
        return hashContrasena;
    }

    public byte[] getSal() {
        return sal;
    }

    public void cambiarContrasena(byte[] hash, byte[] sal) {
        this.hashContrasena = hash;
        this.sal = sal;
    }

    public long getFechaRegistro() {
        return fechaRegistro;
    }

    public long getUltimaSesion() {
        return ultimaSesion;
    }

    public long getSesionAnterior() {
        return sesionAnterior;
    }

    public void registrarInicioSesion() {
        sesionAnterior = ultimaSesion;
        ultimaSesion = System.currentTimeMillis();
    }

    public int getAvatar() {
        return avatar;
    }

    public void setAvatar(int avatar) {
        this.avatar = avatar;
    }
}
