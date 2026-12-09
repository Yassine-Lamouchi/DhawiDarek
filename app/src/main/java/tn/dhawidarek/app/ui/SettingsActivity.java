package tn.dhawidarek.app.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import tn.dhawidarek.app.BuildConfig;
import tn.dhawidarek.app.R;
import tn.dhawidarek.app.util.LocaleManager;
import tn.dhawidarek.app.util.ThemeManager;

/**
 * Réglages : thème clair/sombre, choix de la langue (FR / EN / AR) et
 * informations sur l'application.
 */
public class SettingsActivity extends AppBarActivity {

    private MaterialSwitch switchTheme;
    private View cardFrench;
    private View cardEnglish;
    private View cardArabic;
    private ImageView checkFrench;
    private ImageView checkEnglish;
    private ImageView checkArabic;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_settings;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHeader(R.string.settings_title, R.string.settings_subtitle);

        switchTheme = findViewById(R.id.switchTheme);
        cardFrench = findViewById(R.id.cardLangFrench);
        cardEnglish = findViewById(R.id.cardLangEnglish);
        cardArabic = findViewById(R.id.cardLangArabic);
        checkFrench = findViewById(R.id.checkLangFrench);
        checkEnglish = findViewById(R.id.checkLangEnglish);
        checkArabic = findViewById(R.id.checkLangArabic);

        switchTheme.setChecked(ThemeManager.isDarkMode(this));
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) ->
                ThemeManager.setDarkMode(this, isChecked));

        cardFrench.setOnClickListener(v -> selectLanguage(LocaleManager.TAG_FR));
        cardEnglish.setOnClickListener(v -> selectLanguage(LocaleManager.TAG_EN));
        cardArabic.setOnClickListener(v -> selectLanguage(LocaleManager.TAG_AR));

        TextView textVersion = findViewById(R.id.textVersion);
        textVersion.setText(getString(R.string.settings_version, BuildConfig.VERSION_NAME));

        findViewById(R.id.textAbout).setOnClickListener(v -> showAbout());
    }

    private void selectLanguage(String tag) {
        if (!tag.equals(LocaleManager.currentTag(this))) {
            LocaleManager.setLocale(this, tag);
            recreate();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        String current = LocaleManager.currentTag(this);
        checkFrench.setVisibility(LocaleManager.TAG_FR.equals(current) ? View.VISIBLE : View.GONE);
        checkEnglish.setVisibility(LocaleManager.TAG_EN.equals(current) ? View.VISIBLE : View.GONE);
        checkArabic.setVisibility(LocaleManager.TAG_AR.equals(current) ? View.VISIBLE : View.GONE);
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_about_title)
                .setMessage(R.string.dialog_about_body)
                .setPositiveButton(R.string.action_ok, null)
                .show();
    }
}
