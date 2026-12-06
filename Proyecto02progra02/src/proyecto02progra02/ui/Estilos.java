package proyecto02progra02.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;

public class Estilos implements Disposable {
    public static final Color MARRON = rgb(171, 99, 52);
    public static final Color MARRON_CLARO = rgb(196, 129, 82);
    public static final Color MARRON_OSCURO = rgb(110, 60, 30);
    public static final Color VERDE = rgb(93, 163, 25);
    public static final Color ROJO = rgb(211, 3, 1);
    public static final Color DORADO = rgb(255, 205, 60);
    public static final Color PANEL = new Color(0, 0, 0, 0.55f);
    public static final Color TEXTO_CAMPO = rgb(45, 25, 12);
    public static final Color ERROR = rgb(255, 150, 125);
    public static final Color OK = rgb(150, 235, 110);

    private static final String CARACTERES = FreeTypeFontGenerator.DEFAULT_CHARS
            + "áéíóúÁÉÍÓÚñÑüÜ¿¡•·–—“”‘’…×";

    public BitmapFont f30, f36, f42, f50, f60, f72, f96, f120;
    public final Skin skin = new Skin();
    private final Recursos recursos;
    private NinePatch redondeado;

    public Estilos(Recursos recursos) {
        this.recursos = recursos;
        generarFuentes();
        crearEstilos();
    }

    public static Color rgb(int r, int g, int b) {
        return new Color(r / 255f, g / 255f, b / 255f, 1f);
    }

    private void generarFuentes() {
        FreeTypeFontGenerator bold = new FreeTypeFontGenerator(Gdx.files.internal("assets/fuentes/OpenSans-Bold.ttf"));
        FreeTypeFontGenerator extra = new FreeTypeFontGenerator(Gdx.files.internal("assets/fuentes/OpenSans-ExtraBold.ttf"));
        f30 = fuente(bold, 30, false);
        f36 = fuente(bold, 36, false);
        f42 = fuente(bold, 42, false);
        f50 = fuente(bold, 50, false);
        f60 = fuente(bold, 60, false);
        f72 = fuente(extra, 72, true);
        f96 = fuente(extra, 96, true);
        f120 = fuente(extra, 120, true);
        bold.dispose();
        extra.dispose();
    }

    private BitmapFont fuente(FreeTypeFontGenerator g, int tam, boolean sombra) {
        FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
        p.size = tam;
        p.characters = CARACTERES;
        p.genMipMaps = true;
        p.minFilter = Texture.TextureFilter.MipMapLinearLinear;
        p.magFilter = Texture.TextureFilter.Linear;
        p.color = Color.WHITE;
        if (sombra) {
            p.shadowOffsetX = 0;
            p.shadowOffsetY = Math.max(2, tam / 24);
            p.shadowColor = new Color(0, 0, 0, 0.45f);
        }
        BitmapFont f = g.generateFont(p);
        f.setUseIntegerPositions(false);
        return f;
    }

    public com.badlogic.gdx.graphics.g2d.TextureRegion pixelRegion() {
        return recursos.pixel();
    }

    public Drawable redondeado(Color c) {
        return new NinePatchDrawable(redondeado).tint(c);
    }

    public Drawable redondeado(float r, float g, float b, float a) {
        return redondeado(new Color(r, g, b, a));
    }

    public Drawable color(Color c) {
        return new TextureRegionDrawable(recursos.pixel()).tint(c);
    }

    public Drawable circulo(Color c) {
        return new TextureRegionDrawable(recursos.generada("circulo")).tint(c);
    }

    public Drawable icono(String generada, Color c) {
        return new TextureRegionDrawable(recursos.generada(generada)).tint(c);
    }

    private static Color mezclar(Color c, float f) {
        if (f < 1) {
            return new Color(c.r * f, c.g * f, c.b * f, c.a);
        }
        float k = f - 1;
        return new Color(c.r + (1 - c.r) * k, c.g + (1 - c.g) * k, c.b + (1 - c.b) * k, c.a);
    }

    private TextButton.TextButtonStyle boton(BitmapFont f, Color c) {
        TextButton.TextButtonStyle s = new TextButton.TextButtonStyle();
        s.font = f;
        s.fontColor = Color.WHITE;
        s.up = redondeado(c);
        s.over = redondeado(mezclar(c, 1.12f));
        s.down = redondeado(mezclar(c, 0.72f));
        s.checked = redondeado(mezclar(c, 1.25f));
        s.disabled = redondeado(new Color(0.4f, 0.4f, 0.4f, 0.8f));
        s.disabledFontColor = new Color(0.8f, 0.8f, 0.8f, 1);
        s.pressedOffsetY = -3;
        return s;
    }

    private void crearEstilos() {
        Texture t = recursos.textura(Recursos.GEN + "redondeado.png");
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        redondeado = new NinePatch(new TextureRegion(t), 32, 32, 32, 32);

        skin.add("default", new Label.LabelStyle(f42, Color.WHITE));
        skin.add("chico", new Label.LabelStyle(f30, Color.WHITE));
        skin.add("mediano", new Label.LabelStyle(f36, Color.WHITE));
        skin.add("etiqueta", new Label.LabelStyle(f50, Color.WHITE));
        skin.add("subtitulo", new Label.LabelStyle(f60, Color.WHITE));
        skin.add("titulo", new Label.LabelStyle(f72, Color.WHITE));
        skin.add("grande", new Label.LabelStyle(f120, Color.WHITE));
        skin.add("error", new Label.LabelStyle(f36, ERROR));
        skin.add("ok", new Label.LabelStyle(f36, OK));
        skin.add("oscuro", new Label.LabelStyle(f36, TEXTO_CAMPO));

        skin.add("marron", boton(f60, MARRON));
        skin.add("marronChico", boton(f42, MARRON));
        skin.add("marronTrans", boton(f72, new Color(0.42f, 0.25f, 0.14f, 0.85f)));
        skin.add("verde", boton(f60, VERDE));
        skin.add("verdeGrande", boton(f96, VERDE));
        skin.add("verdeChico", boton(f42, VERDE));
        skin.add("rojo", boton(f60, ROJO));
        skin.add("rojoChico", boton(f42, ROJO));
        skin.add("rojoGrande", boton(f96, ROJO));
        TextButton.TextButtonStyle pest = boton(f42, MARRON_OSCURO);
        pest.checked = redondeado(MARRON);
        pest.checkedFontColor = DORADO;
        skin.add("pestana", pest);
        TextButton.TextButtonStyle opcion = boton(f36, MARRON_OSCURO);
        opcion.checked = redondeado(VERDE);
        skin.add("opcion", opcion);

        TextField.TextFieldStyle campo = new TextField.TextFieldStyle();
        campo.font = f42;
        campo.fontColor = TEXTO_CAMPO;
        campo.background = redondeado(Color.WHITE);
        campo.focusedBackground = redondeado(rgb(255, 250, 225));
        campo.cursor = color(TEXTO_CAMPO);
        campo.cursor.setMinWidth(3);
        campo.selection = color(rgb(150, 200, 255));
        campo.messageFont = f36;
        campo.messageFontColor = new Color(0.55f, 0.5f, 0.45f, 1);
        campo.background.setLeftWidth(22);
        campo.background.setRightWidth(22);
        campo.focusedBackground.setLeftWidth(22);
        campo.focusedBackground.setRightWidth(22);
        skin.add("default", campo);

        Slider.SliderStyle sl = new Slider.SliderStyle();
        sl.background = redondeado(MARRON_OSCURO);
        sl.background.setMinHeight(26);
        sl.knobBefore = redondeado(DORADO);
        sl.knobBefore.setMinHeight(26);
        sl.knob = circulo(Color.WHITE);
        sl.knob.setMinWidth(58);
        sl.knob.setMinHeight(58);
        skin.add("default-horizontal", sl);

        CheckBox.CheckBoxStyle cb = new CheckBox.CheckBoxStyle();
        cb.font = f42;
        cb.fontColor = Color.WHITE;
        TextureRegionDrawable vacio = new TextureRegionDrawable(recursos.generada("anillo"));
        cb.checkboxOff = vacio.tint(Color.WHITE);
        cb.checkboxOn = new TextureRegionDrawable(recursos.generada("check")).tint(OK);
        cb.checkboxOff.setMinWidth(60);
        cb.checkboxOff.setMinHeight(60);
        cb.checkboxOn.setMinWidth(60);
        cb.checkboxOn.setMinHeight(60);
        skin.add("default", cb);

        ScrollPane.ScrollPaneStyle sp = new ScrollPane.ScrollPaneStyle();
        sp.vScrollKnob = redondeado(new Color(1, 1, 1, 0.5f));
        sp.vScrollKnob.setMinWidth(14);
        skin.add("default", sp);
    }

    @Override
    public void dispose() {
        for (BitmapFont f : new BitmapFont[]{f30, f36, f42, f50, f60, f72, f96, f120}) {
            if (f != null) {
                f.dispose();
            }
        }
        skin.dispose();
    }
}
