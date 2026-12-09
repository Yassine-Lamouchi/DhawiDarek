package tn.dhawidarek.app;

import android.app.Application;

import tn.dhawidarek.app.util.LocaleManager;
import tn.dhawidarek.app.util.ThemeManager;

/**
 * Point d'entrée de l'application DhawiDarek.
 * <p>
 * Applique les préférences globales (thème sombre par défaut, langue
 * française par défaut) avant la création de la moindre activité.
 */
public class DhawiDarekApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ThemeManager.applyStoredTheme(this);
        LocaleManager.applyStoredLocale(this);
    }
}
