package tn.dhawidarek.app.ui;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import tn.dhawidarek.app.R;
import tn.dhawidarek.app.data.DeviceDao;
import tn.dhawidarek.app.data.ScenarioDao;
import tn.dhawidarek.app.data.SourceDao;
import tn.dhawidarek.app.engine.EnergyCalculator;
import tn.dhawidarek.app.engine.SimulationResult;
import tn.dhawidarek.app.model.Device;
import tn.dhawidarek.app.model.PowerSource;
import tn.dhawidarek.app.model.Scenario;
import tn.dhawidarek.app.util.FormatUtils;
import tn.dhawidarek.app.util.LocaleManager;
import tn.dhawidarek.app.util.ThemeManager;

/**
 * Écran d'accueil : carte de résumé en temps réel et accès aux quatre
 * sections de l'application, plus les réglages rapides.
 */
public class HomeActivity extends AppCompatActivity {

    private DeviceDao deviceDao;
    private SourceDao sourceDao;
    private ScenarioDao scenarioDao;

    private TextView textSummaryEmpty;
    private TextView textSummaryOpen;
    private View rowSummaryStats;
    private TextView textSummaryPowerValue;
    private TextView textSummaryReserveValue;
    private TextView textSummaryAutonomyValue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        deviceDao = new DeviceDao(this);
        sourceDao = new SourceDao(this);
        scenarioDao = new ScenarioDao(this);

        bindViews();
        refreshThemeIcon();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshSummary();
    }

    private void bindViews() {
        textSummaryEmpty = findViewById(R.id.textSummaryEmpty);
        textSummaryOpen = findViewById(R.id.textSummaryOpen);
        rowSummaryStats = findViewById(R.id.rowSummaryStats);
        textSummaryPowerValue = findViewById(R.id.textSummaryPowerValue);
        textSummaryReserveValue = findViewById(R.id.textSummaryReserveValue);
        textSummaryAutonomyValue = findViewById(R.id.textSummaryAutonomyValue);

        ImageButton buttonLanguage = findViewById(R.id.buttonLanguage);
        buttonLanguage.setOnClickListener(v -> showLanguageDialog());

        ImageButton buttonTheme = findViewById(R.id.buttonToggleTheme);
        buttonTheme.setOnClickListener(v -> toggleTheme());

        findViewById(R.id.cardSummary).setOnClickListener(v ->
                startActivity(new Intent(this, ResultsActivity.class)));

        findViewById(R.id.cardDevices).setOnClickListener(v -> open(DevicesActivity.class));
        findViewById(R.id.cardSources).setOnClickListener(v -> open(SourcesActivity.class));
        findViewById(R.id.cardScenario).setOnClickListener(v -> open(ScenarioActivity.class));
        findViewById(R.id.cardResults).setOnClickListener(v -> open(ResultsActivity.class));
    }

    private void open(Class<?> activityClass) {
        startActivity(new Intent(this, activityClass));
    }

    private void toggleTheme() {
        ThemeManager.setDarkMode(this, !ThemeManager.isDarkMode(this));
    }

    private void refreshThemeIcon() {
        ImageButton buttonTheme = findViewById(R.id.buttonToggleTheme);
        buttonTheme.setImageResource(ThemeManager.isDarkMode(this)
                ? R.drawable.ic_moon_fg
                : R.drawable.ic_sun_fg);
    }

    private void refreshSummary() {
        List<Device> devices = deviceDao.findAll();
        List<PowerSource> sources = sourceDao.findAll();
        Scenario scenario = scenarioDao.load();

        SimulationResult result = EnergyCalculator.simulate(devices, sources, scenario);
        boolean hasData = !devices.isEmpty() && result.getTotalUsableWh() > 0;

        if (!hasData) {
            textSummaryEmpty.setVisibility(View.VISIBLE);
            rowSummaryStats.setVisibility(View.GONE);
            textSummaryOpen.setVisibility(View.GONE);
        } else {
            textSummaryEmpty.setVisibility(View.GONE);
            rowSummaryStats.setVisibility(View.VISIBLE);
            textSummaryOpen.setVisibility(View.VISIBLE);
            textSummaryPowerValue.setText(FormatUtils.watts(this, result.getTotalPowerWatts()));
            textSummaryReserveValue.setText(FormatUtils.wh(this, result.getTotalUsableWh()));
            textSummaryAutonomyValue.setText(FormatUtils.duration(this, result.getAutonomyHours()));
        }

        // Mise à jour du semblant d'icône de thème après bascule
        refreshThemeIcon();
    }

    private void showLanguageDialog() {
        final String[] tags = {LocaleManager.TAG_FR, LocaleManager.TAG_EN, LocaleManager.TAG_AR};
        final String[] labels = {
                getString(R.string.lang_french),
                getString(R.string.lang_english),
                getString(R.string.lang_arabic)
        };
        String current = LocaleManager.currentTag(this);
        int checked = 0;
        for (int i = 0; i < tags.length; i++) {
            if (tags[i].equals(current)) {
                checked = i;
                break;
            }
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_choose_language)
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    LocaleManager.setLocale(HomeActivity.this, tags[which]);
                    dialog.dismiss();
                    recreate();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    /** Reconstruit l'affichage du résumé textuel pour éviter le cache de langue. */
    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        recreate();
    }
}
