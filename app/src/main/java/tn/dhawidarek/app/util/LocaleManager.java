package tn.dhawidarek.app.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

/**
 * Gestion centralisée de la langue de l'application (français, anglais, arabe).
 * <p>
 * Utilise l'API officielle de compatibilité {@link AppCompatDelegate#setApplicationLocales}
 * : la langue s'applique à tous les écrans et l'arabe active automatiquement
 * la disposition de droite à gauche (RTL).
 * <p>
 * Le français est appliqué par défaut au premier lancement, quel que soit
 * la langue du téléphone.
 */
public final class LocaleManager {

    public static final String TAG_FR = "fr";
    public static final String TAG_EN = "en";
    public static final String TAG_AR = "ar";

    private static final String KEY_LOCALE = "pref_app_locale";
    private static final String KEY_INITIALIZED = "pref_locale_initialized";

    private LocaleManager() {
        // Classe utilitaire : pas d'instanciation.
    }

    /** Applique la langue mémorisée, ou le français au premier lancement. */
    public static void applyStoredLocale(Context context) {
        SharedPreferences prefs = prefs(context);
        String storedTag = prefs.getString(KEY_LOCALE, TAG_FR);

        if (!prefs.getBoolean(KEY_INITIALIZED, false)) {
            // Premier lancement : forcer le français par défaut.
            prefs.edit()
                    .putBoolean(KEY_INITIALIZED, true)
                    .putString(KEY_LOCALE, TAG_FR)
                    .apply();
            applyLocale(TAG_FR);
            return;
        }

        LocaleListCompat current = AppCompatDelegate.getApplicationLocales();
        if (current.isEmpty() || !storedTag.equals(current.toLanguageTags())) {
            applyLocale(storedTag);
        }
    }

    /** Change la langue de l'application et persiste le choix. */
    public static void setLocale(Context context, String languageTag) {
        prefs(context).edit().putString(KEY_LOCALE, languageTag).apply();
        applyLocale(languageTag);
    }

    /** Code de langue actuellement utilisé ("fr", "en" ou "ar"). */
    public static String currentTag(Context context) {
        LocaleListCompat current = AppCompatDelegate.getApplicationLocales();
        if (!current.isEmpty() && current.get(0) != null) {
            return current.get(0).getLanguage();
        }
        return prefs(context).getString(KEY_LOCALE, TAG_FR);
    }

    private static void applyLocale(String languageTag) {
        AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(languageTag));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(ThemeManager.PREFS_NAME, Context.MODE_PRIVATE);
    }
}
