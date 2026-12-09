package tn.dhawidarek.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Gestion centralisée du thème visuel de l'application.
 * <p>
 * Le mode sombre est actif par défaut ; l'utilisateur peut basculer vers le
 * mode clair à tout moment. Le choix est persisté dans les préférences.
 */
public final class ThemeManager {

    public static final String PREFS_NAME = "dhawidarek_settings";

    private static final String KEY_DARK_MODE = "pref_dark_mode";
    private static final boolean DEFAULT_DARK_MODE = true;

    private ThemeManager() {
        // Classe utilitaire : pas d'instanciation.
    }

    /** Indique si le mode sombre est actuellement sélectionné. */
    public static boolean isDarkMode(Context context) {
        return prefs(context).getBoolean(KEY_DARK_MODE, DEFAULT_DARK_MODE);
    }

    /** Applique et persiste le thème choisi (re-crée automatiquement les écrans). */
    public static void setDarkMode(Context context, boolean darkMode) {
        prefs(context).edit().putBoolean(KEY_DARK_MODE, darkMode).apply();
        applyNightMode(darkMode);
    }

    /** Applique le thème mémorisé, sans le modifier (appelé au démarrage). */
    public static void applyStoredTheme(Context context) {
        applyNightMode(isDarkMode(context));
    }

    private static void applyNightMode(boolean darkMode) {
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
