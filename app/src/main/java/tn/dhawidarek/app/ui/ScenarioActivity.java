package tn.dhawidarek.app.ui;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.progressindicator.LinearProgressIndicator;

import tn.dhawidarek.app.R;
import tn.dhawidarek.app.data.ScenarioDao;
import tn.dhawidarek.app.model.Scenario;
import tn.dhawidarek.app.util.FormatUtils;

/**
 * Écran de définition du scénario de coupures : nombre de coupures par jour,
 * durée moyenne et nombre de jours à simuler.
 */
public class ScenarioActivity extends AppBarActivity {

    private static final double HOURS_STEP = 0.5;

    private ScenarioDao dao;
    private Scenario scenario;

    private TextView textOutages;
    private TextView textHours;
    private TextView textDays;
    private TextView textDailyOutage;
    private TextView textDailyGrid;
    private LinearProgressIndicator progress;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_scenario;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHeader(R.string.scenario_title, R.string.scenario_subtitle);

        dao = new ScenarioDao(this);
        scenario = dao.load();

        textOutages = findViewById(R.id.textOutagesValue);
        textHours = findViewById(R.id.textHoursValue);
        textDays = findViewById(R.id.textDaysValue);
        textDailyOutage = findViewById(R.id.textDailyOutage);
        textDailyGrid = findViewById(R.id.textDailyGrid);
        progress = findViewById(R.id.progressOutage);

        findViewById(R.id.btnOutagesMinus).setOnClickListener(v -> {
            scenario.setOutagesPerDay(Math.max(Scenario.MIN_OUTAGES, scenario.getOutagesPerDay() - 1));
            refresh();
        });
        findViewById(R.id.btnOutagesPlus).setOnClickListener(v -> {
            scenario.setOutagesPerDay(Math.min(Scenario.MAX_OUTAGES, scenario.getOutagesPerDay() + 1));
            refresh();
        });
        findViewById(R.id.btnHoursMinus).setOnClickListener(v -> {
            scenario.setAverageOutageHours(Math.max(0.5,
                    roundHalf(scenario.getAverageOutageHours() - HOURS_STEP)));
            refresh();
        });
        findViewById(R.id.btnHoursPlus).setOnClickListener(v -> {
            scenario.setAverageOutageHours(Math.min(12,
                    roundHalf(scenario.getAverageOutageHours() + HOURS_STEP)));
            refresh();
        });
        findViewById(R.id.btnDaysMinus).setOnClickListener(v -> {
            scenario.setDays(Math.max(Scenario.MIN_DAYS, scenario.getDays() - 1));
            refresh();
        });
        findViewById(R.id.btnDaysPlus).setOnClickListener(v -> {
            scenario.setDays(Math.min(Scenario.MAX_DAYS, scenario.getDays() + 1));
            refresh();
        });
        findViewById(R.id.btnSaveScenario).setOnClickListener(v -> {
            dao.save(scenario);
            Toast.makeText(this, R.string.scenario_toast_saved, Toast.LENGTH_SHORT).show();
            finish();
        });

        refresh();
    }

    private void refresh() {
        textOutages.setText(String.valueOf(scenario.getOutagesPerDay()));
        textHours.setText(FormatUtils.formatDecimal(scenario.getAverageOutageHours(), 1));
        textDays.setText(String.valueOf(scenario.getDays()));

        double outage = Math.min(24, scenario.dailyOutageHours());
        double grid = Math.max(0, 24 - outage);
        textDailyOutage.setText(FormatUtils.duration(this, outage));
        textDailyGrid.setText(FormatUtils.duration(this, grid));
        progress.setProgressCompat((int) Math.round(outage / 24 * 100), true);
    }

    private double roundHalf(double value) {
        return Math.round(value * 2) / 2.0;
    }
}
