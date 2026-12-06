package proyecto02progra02.i18n;

import java.util.HashMap;
import java.util.Map;

public final class Textos {
    private static final Map<String, String[]> T = new HashMap<>();
    private static volatile boolean ingles;

    private Textos() {
    }

    public static void setIdioma(String codigo) {
        ingles = "en".equals(codigo);
    }

    public static String getIdioma() {
        return ingles ? "en" : "es";
    }

    public static boolean esIngles() {
        return ingles;
    }

    public static String t(String clave) {
        String[] v = T.get(clave);
        if (v == null) {
            return clave;
        }
        return ingles ? v[1] : v[0];
    }

    public static String t(String clave, Object... args) {
        return String.format(t(clave), args);
    }

    private static void p(String clave, String es, String en) {
        T.put(clave, new String[]{es, en});
    }

    static {
        p("volver", "VOLVER", "BACK");
        p("salir", "SALIR", "EXIT");
        p("aceptar", "ACEPTAR", "OK");
        p("cancelar", "CANCELAR", "CANCEL");
        p("guardar", "GUARDAR", "SAVE");
        p("confirmar", "CONFIRMAR", "CONFIRM");
        p("eliminar", "ELIMINAR", "DELETE");
        p("cerrar", "CERRAR", "CLOSE");
        p("si", "SÍ", "YES");
        p("no", "NO", "NO");

        p("iniciarSesion", "INICIAR SESIÓN", "LOG IN");
        p("registrarse", "REGISTRARSE", "SIGN UP");
        p("registrar", "REGISTRAR", "SIGN UP");
        p("ingresar", "INGRESAR", "ENTER");
        p("usuario", "Usuario:", "Username:");
        p("contrasena", "Contraseña:", "Password:");
        p("nombreUsuario", "Nombre usuario:", "Username:");
        p("nombreCompleto", "Nombre completo:", "Full name:");
        p("confirmacion", "Confirmación de contraseña:", "Confirm password:");
        p("req.largo", "Mínimo 8 caracteres", "At least 8 characters");
        p("req.mayus", "Una letra mayúscula", "One uppercase letter");
        p("req.minus", "Una letra minúscula", "One lowercase letter");
        p("req.numero", "Un número", "One number");
        p("req.simbolo", "Un símbolo (!@#$...)", "One symbol (!@#$...)");
        p("req.coinciden", "Las contraseñas coinciden", "Passwords match");
        p("err.vacios", "Completa todos los campos.", "Please fill in all fields.");
        p("err.noExiste", "El usuario no existe.", "That user does not exist.");
        p("err.incorrecta", "Contraseña incorrecta.", "Incorrect password.");
        p("err.danado", "El perfil está dañado y no se pudo leer.", "The profile is damaged and could not be read.");
        p("err.espacios", "El nombre de usuario no puede tener espacios.", "The username cannot contain spaces.");
        p("err.usuarioInvalido", "Usuario: de 3 a 20 letras, números, _ . -", "Username: 3 to 20 letters, numbers, _ . -");
        p("err.existe", "Ese nombre de usuario ya existe.", "That username is already taken.");
        p("err.debil", "La contraseña no cumple los requisitos.", "The password does not meet the requirements.");
        p("err.noCoinciden", "Las contraseñas no coinciden.", "Passwords do not match.");
        p("err.archivo", "No se pudieron guardar los archivos.", "The files could not be saved.");
        p("registroOk", "¡Cuenta creada! Ya puedes iniciar sesión.", "Account created! You can log in now.");
        p("idioma.es", "ESPAÑOL", "ESPAÑOL");
        p("idioma.en", "ENGLISH", "ENGLISH");

        p("hola", "¡Hola, %s!", "Hi, %s!");
        p("puntuacion", "Puntuación: %d", "Score: %d");
        p("sesionCerrada", "Sesión guardada y cerrada.", "Session saved and closed.");

        p("jugar", "JUGAR", "PLAY");
        p("nuevaPartida", "NUEVA PARTIDA", "NEW GAME");
        p("continuar", "CONTINUAR", "CONTINUE");
        p("eliminarPartida", "ELIMINAR", "DELETE");
        p("partidaN", "Partida %d", "Game %d");
        p("espacioLibre", "Espacio libre", "Empty slot");
        p("slot.fecha", "Fecha: %s", "Date: %s");
        p("slot.nivel", "Nivel alcanzado: %d", "Level reached: %d");
        p("slot.puntaje", "Puntaje: %d", "Score: %d");
        p("slot.tiempo", "Tiempo jugado: %s", "Time played: %s");
        p("slot.completo", "¡Juego completado!", "Game completed!");
        p("modo.continuar", "Elige la partida que quieres continuar", "Choose the game to continue");
        p("modo.eliminar", "Elige la partida que quieres eliminar", "Choose the game to delete");
        p("modo.normal", "Tienes hasta 3 partidas guardadas", "You can have up to 3 saved games");
        p("llenas", "Los tres espacios están ocupados.\n¿Quieres eliminar una partida?", "All three slots are taken.\nDo you want to delete a game?");
        p("sinPartidas", "No tienes partidas guardadas.", "You have no saved games.");
        p("confirmarEliminar", "¿Eliminar la partida %d?\nEsta acción no se puede deshacer.", "Delete game %d?\nThis cannot be undone.");
        p("partidaEliminada", "Partida eliminada.", "Game deleted.");
        p("partidaCreada", "Partida %d creada.", "Game %d created.");

        p("configuracion", "CONFIGURACIÓN", "SETTINGS");
        p("tab.datos", "DATOS", "PROFILE");
        p("tab.avatar", "AVATAR", "AVATAR");
        p("tab.audio", "AUDIO", "AUDIO");
        p("tab.idioma", "IDIOMA", "LANGUAGE");
        p("fechaRegistro", "Registro: %s", "Registered: %s");
        p("ultimaSesion", "Última sesión: %s", "Last session: %s");
        p("primeraSesion", "primera sesión", "first session");
        p("cambiarContrasena", "Cambiar contraseña", "Change password");
        p("contrasenaActual", "Actual:", "Current:");
        p("contrasenaNueva", "Nueva:", "New:");
        p("contrasenaConfirmar", "Confirmar:", "Confirm:");
        p("cambiar", "CAMBIAR", "CHANGE");
        p("nombreGuardado", "Nombre actualizado.", "Name updated.");
        p("contrasenaCambiada", "Contraseña cambiada.", "Password changed.");
        p("err.actual", "La contraseña actual no es correcta.", "The current password is wrong.");
        p("eliminarCuenta", "ELIMINAR CUENTA", "DELETE ACCOUNT");
        p("eliminarCuenta1", "¿Seguro que quieres eliminar tu cuenta?\nSe borrarán todas tus partidas.", "Are you sure you want to delete your account?\nAll your games will be erased.");
        p("eliminarCuenta2", "Última confirmación: la cuenta \"%s\"\nse borrará para siempre.", "Final confirmation: the account \"%s\"\nwill be deleted forever.");
        p("cuentaEliminada", "Cuenta eliminada.", "Account deleted.");
        p("elegirAvatar", "Elige tu avatar", "Choose your avatar");
        p("vistaPrevia", "Vista previa", "Preview");
        p("avatarGuardado", "Avatar guardado.", "Avatar saved.");
        p("pistas", "Pistas de música", "Music tracks");
        p("pista", "Navidad %d", "Christmas %d");
        p("menu", "MENÚ", "MENU");
        p("mapa", "MAPA", "MAP");
        p("volMusica", "Música", "Music");
        p("volEfectos", "Efectos", "Effects");
        p("silenciar", "Silenciar todo", "Mute all");
        p("musicaActiva", "Música activada", "Music on");
        p("idiomaActual", "Idioma actual: Español", "Current language: English");
        p("audio", "AUDIO", "AUDIO");

        p("estadisticas", "ESTADÍSTICAS", "STATISTICS");
        p("ranking", "RANKING", "RANKING");
        p("st.partidas", "Partidas jugadas", "Games played");
        p("st.niveles", "Niveles completados", "Levels completed");
        p("st.promedio", "Tiempo promedio por nivel", "Average time per level");
        p("st.total", "Tiempo total jugado", "Total time played");
        p("st.puntaje", "Puntaje general", "Overall score");
        p("historial", "Historial de partidas", "Game history");
        p("sinHistorial", "Todavía no has jugado ningún nivel.", "You have not played any level yet.");
        p("res.GANADO", "Ganado", "Won");
        p("res.PERDIDO", "Perdido", "Lost");
        p("res.ABANDONADO", "Abandonado", "Quit");
        p("hist.fila", "P%d · Nivel %d", "G%d · Level %d");
        p("rk.puesto", "#", "#");
        p("rk.jugador", "Jugador", "Player");
        p("rk.niveles", "Niveles", "Levels");
        p("rk.puntaje", "Puntaje", "Score");
        p("rk.vacio", "Aún no hay jugadores en el ranking.", "There are no players in the ranking yet.");
        p("rk.tu", "(tú)", "(you)");

        p("nivelN", "NIVEL %d", "LEVEL %d");
        p("nivelBloqueado", "Nivel bloqueado: supera el anterior.", "Locked level: beat the previous one.");
        p("nivelDesbloqueado", "¡Nivel %d desbloqueado!", "Level %d unlocked!");
        p("mejor", "Mejor: %d", "Best: %d");
        p("pausa", "PAUSA", "PAUSE");
        p("reanudar", "REANUDAR", "RESUME");
        p("partidaGuardada", "Partida guardada.", "Game saved.");
        p("dificultad1", "1 cuerda · 1 estrella", "1 rope · 1 star");
        p("dificultad2", "2 cuerdas · 2 estrellas · 1 obstáculo", "2 ropes · 2 stars · 1 obstacle");
        p("dificultad3", "3 cuerdas · 3 estrellas · obstáculos fijos", "3 ropes · 3 stars · fixed obstacles");
        p("dificultad4", "Cuerdas y burbuja · obstáculo móvil", "Ropes and bubble · moving obstacle");
        p("dificultad5", "Burbuja, picos y sierras móviles", "Bubble, spikes and moving saws");
        p("tiempoLimite", "Tiempo límite: %s", "Time limit: %s");

        p("nivel", "NIVEL %d", "LEVEL %d");
        p("reiniciar", "REINICIAR", "RESTART");
        p("superado", "¡NIVEL SUPERADO!", "LEVEL CLEARED!");
        p("perdido", "NIVEL PERDIDO", "LEVEL LOST");
        p("sinVidas", "Te quedaste sin vidas.", "You ran out of lives.");
        p("sinTiempo", "Se acabó el tiempo.", "Time is up.");
        p("reintentar", "REINTENTAR", "RETRY");
        p("res.tiempo", "Tiempo: %s", "Time: %s");
        p("res.fallos", "Fallos: %d", "Misses: %d");
        p("res.cortes", "Cortes: %d", "Cuts: %d");
        p("res.puntaje", "Puntaje: %d", "Score: %d");
        p("res.estrellas", "Estrellas: %d/%d", "Stars: %d/%d");
        p("nuevoRecord", "¡Nuevo récord!", "New record!");
        p("juegoCompletado", "¡JUEGO COMPLETADO!", "GAME COMPLETED!");
        p("juegoCompletadoMsg", "¡Recuperaste los adornos de la Navidad!\nPuntaje de la partida: %d", "You got all the Christmas ornaments back!\nGame score: %d");
        p("rankingActualizado", "Ranking actualizado.", "Ranking updated.");
        p("cortaCuerda", "Arrastra el mouse para cortar las cuerdas", "Drag the mouse to cut the ropes");
        p("tocaBurbuja", "Haz clic en la burbuja para reventarla", "Click the bubble to pop it");
        p("vidaPerdida", "¡Perdiste una vida!", "You lost a life!");
        p("guardarSalir", "Partida guardada. Volviendo al mapa.", "Game saved. Back to the map.");
    }
}
