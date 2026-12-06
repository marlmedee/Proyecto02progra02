package proyecto02progra02;

import com.badlogic.gdx.Files;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class Proyecto02progra02 {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Cut the Rope - Steal Xmas");
        config.setWindowIcon(Files.FileType.Classpath,"assets/img/icono_128.png", "assets/img/icono_64.png","assets/img/icono_32.png", "assets/img/icono_16.png");
        int alto = 960;
        try {
            Graphics.DisplayMode modo = Lwjgl3ApplicationConfiguration.getDisplayMode();
            alto = Math.min(1920, (int) (modo.height * 0.86f));
        } catch (Throwable e) {
        }
        config.setWindowedMode(alto * 9 / 16, alto);
        config.setResizable(true);
        config.useVsync(true);
        config.setForegroundFPS(60);
        config.setIdleFPS(30);
        config.setBackBufferConfig(8, 8, 8, 8, 16, 0, 4);
        new Lwjgl3Application(new Juego(), config);
    }
}
