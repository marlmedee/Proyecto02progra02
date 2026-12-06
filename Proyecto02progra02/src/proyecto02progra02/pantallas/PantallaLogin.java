package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import proyecto02progra02.Juego;
import proyecto02progra02.datos.GestorUsuarios;
import proyecto02progra02.datos.Sesion;
import proyecto02progra02.hilos.HiloAudio;

public class PantallaLogin extends PantallaBase {
    private final String usuarioInicial;
    private TextField usuario;
    private TextField contrasena;
    private Label error;

    public PantallaLogin(Juego juego, String usuarioInicial) {
        super(juego);
        this.usuarioInicial = usuarioInicial;
    }

    @Override
    protected String fondo() {
        return "FondoJuego_01.jpg";
    }

    @Override
    protected void construir() {
        Table raiz = new Table();
        raiz.setFillParent(true);
        stage.addActor(raiz);

        Table panel = panelOscuro();
        panel.pad(60, 50, 60, 50);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(660, 660f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(60).row();
        panel.add(etiqueta(t("iniciarSesion"), "titulo")).padBottom(40).row();

        Table form = panelMarron();
        form.pad(50, 40, 50, 40);
        usuario = campo(usuarioInicial);
        usuario.setMessageText("");
        contrasena = campo("");
        form.add(etiqueta(t("usuario"), "etiqueta")).left().padRight(24);
        form.add(usuario).width(500).height(84).row();
        form.add(etiqueta(t("contrasena"), "etiqueta")).left().padRight(24).padTop(50);
        form.add(campoContrasena(contrasena)).width(500).height(84).padTop(50).row();
        error = etiqueta("", "error");
        form.add(error).colspan(2).padTop(30).row();
        panel.add(form).width(860).row();

        Table botones = new Table();
        botones.add(boton(t("volver"), "marron", juego.navegador::regresar)).height(110).expandX().left();
        botones.add(boton(t("salir"), "rojo", juego::salir)).height(110).expandX().pad(0, 20, 0, 20);
        botones.add(boton(t("ingresar"), "verde", this::ingresar)).height(110).expandX().right();
        panel.add(botones).width(860).padTop(40);
        raiz.add(panel).width(936).expand().top().padTop(110);

        usuario.setTextFieldListener((f, c) -> {
            if (c == '\r' || c == '\n') {
                stage.setKeyboardFocus(contrasena);
            }
        });
        contrasena.setTextFieldListener((f, c) -> {
            if (c == '\r' || c == '\n') {
                ingresar();
            }
        });
        stage.setKeyboardFocus(usuarioInicial == null ? usuario : contrasena);
    }

    private void ingresar() {
        String u = usuario.getText().trim();
        GestorUsuarios.ResultadoLogin r = GestorUsuarios.validar(u, contrasena.getText());
        switch (r) {
            case CAMPOS_VACIOS:
                mostrarError("err.vacios");
                return;
            case NO_EXISTE:
                mostrarError("err.noExiste");
                return;
            case CONTRASENA_INCORRECTA:
                mostrarError("err.incorrecta");
                return;
            case ARCHIVO_DANADO:
                mostrarError("err.danado");
                return;
            default:
                break;
        }
        GestorUsuarios.DatosSesion d = GestorUsuarios.cargar(u);
        if (d == null) {
            mostrarError("err.danado");
            return;
        }
        juego.iniciarSesion(new Sesion(d, juego.hiloGuardado));
        juego.mensajes.mostrar(t("hola", d.usuario.getNombreCompleto()));
        juego.navegador.reiniciarCon(new PantallaMenu(juego));
    }

    private void mostrarError(String clave) {
        juego.sonido(HiloAudio.Efecto.FALLO);
        error.setText(t(clave));
    }
}
