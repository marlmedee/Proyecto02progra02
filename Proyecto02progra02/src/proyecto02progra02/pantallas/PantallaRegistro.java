package proyecto02progra02.pantallas;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import proyecto02progra02.Juego;
import proyecto02progra02.datos.GestorUsuarios;
import proyecto02progra02.hilos.HiloAudio;

public class PantallaRegistro extends PantallaBase {
    private TextField usuario, nombre, contrasena, confirmacion;
    private Label error;

    public PantallaRegistro(Juego juego) {
        super(juego);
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
        panel.pad(40, 40, 44, 40);
        TextureRegion logo = rec.recorte("titleee.png");
        panel.add(imagen(logo, 1)).size(560, 560f * logo.getRegionHeight() / logo.getRegionWidth()).padBottom(20).row();
        panel.add(etiqueta(t("registrarse"), "titulo")).padBottom(24).row();

        Table form = panelMarron();
        form.pad(36, 36, 30, 36);
        form.defaults().left();
        usuario = campo("");
        nombre = campo("");
        contrasena = campo("");
        confirmacion = campo("");
        usuario.setTextFieldFilter((f, c) -> !Character.isWhitespace(c));

        Table filaUsuario = new Table();
        filaUsuario.add(etiqueta(t("nombreUsuario"), "etiqueta")).padRight(20);
        filaUsuario.add(usuario).expandX().fillX().height(80);
        form.add(filaUsuario).width(788).row();
        form.add(etiqueta(t("nombreCompleto"), "etiqueta")).padTop(26).row();
        form.add(nombre).width(788).height(80).padTop(10).row();
        Table filaClave = new Table();
        filaClave.add(etiqueta(t("contrasena"), "etiqueta")).padRight(20);
        filaClave.add(campoContrasena(contrasena)).expandX().fillX().height(80);
        form.add(filaClave).width(788).padTop(26).row();

        ListaRequisitos lista = new ListaRequisitos(est, rec, contrasena, confirmacion);
        form.add(lista).width(788).padTop(18).row();

        form.add(etiqueta(t("confirmacion"), "etiqueta")).padTop(22).row();
        form.add(campoContrasena(confirmacion)).width(788).height(80).padTop(10).row();
        error = etiqueta("", "error");
        form.add(error).padTop(14).center().row();
        panel.add(form).width(860).row();

        Table botones = new Table();
        botones.add(boton(t("volver"), "marron", juego.navegador::regresar)).height(104).expandX().left();
        botones.add(boton(t("registrar"), "verde", this::registrar)).height(104).expandX().right();
        panel.add(botones).width(860).padTop(28);
        raiz.add(panel).width(936).expand().center();

        stage.setKeyboardFocus(usuario);
    }

    private void registrar() {
        GestorUsuarios.ResultadoRegistro r = GestorUsuarios.registrar(usuario.getText().trim(), nombre.getText(),
                contrasena.getText(), confirmacion.getText());
        String clave;
        switch (r) {
            case OK:
                juego.sonido(HiloAudio.Efecto.ACIERTO);
                juego.mensajes.mostrar(t("registroOk"));
                String u = usuario.getText().trim();
                juego.navegador.regresar();
                juego.navegador.ir(new PantallaLogin(juego, u));
                return;
            case CAMPOS_VACIOS:
                clave = "err.vacios";
                break;
            case USUARIO_CON_ESPACIOS:
                clave = "err.espacios";
                break;
            case USUARIO_INVALIDO:
                clave = "err.usuarioInvalido";
                break;
            case USUARIO_EXISTE:
                clave = "err.existe";
                break;
            case CONTRASENA_DEBIL:
                clave = "err.debil";
                break;
            case NO_COINCIDEN:
                clave = "err.noCoinciden";
                break;
            default:
                clave = "err.archivo";
        }
        juego.sonido(HiloAudio.Efecto.FALLO);
        error.setText(t(clave));
    }
}
