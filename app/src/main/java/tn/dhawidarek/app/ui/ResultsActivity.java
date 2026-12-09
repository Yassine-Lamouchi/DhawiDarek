package tn.dhawidarek.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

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
import tn.dhawidarek.app.ui.view.ReserveChartView;
import tn.dhawidarek.app.util.FormatUtils;

/**
 * Écran des résultats : statut global, indicateurs clés, courbe de réserve
 * et conseils issus du moteur de calcul.
 */
public class ResultsActivity extends AppBarActivity {

    private static final String NOTE_PREFIX = "NOTE_";

    private View emptyState;
    private View contentGroup;
    private LinearLayout notesContainer;
    private ReserveChartView chart;

    private TextView textStatusTitle;
    private TextView textStatusDesc;
    private TextView textDaysCovered;
    private TextView textAutonomy;
    private TextView textUsable;
    private TextView textDailyNeed;
    private TextView textOutagePower;
    private View cardStatus;
    private ImageView iconStatus;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_results;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHeader(R.string.results_title, R.string.results_subtitle);

        emptyState = findViewById(R.id.emptyState);
        contentGroup = findViewById(R.id.contentGroup);
        notesContainer = findViewById(R.id.notesContainer);
        chart = findViewById(R.id.chartReserve);
        cardStatus = findViewById(R.id.cardStatus);
        iconStatus = findViewById(R.id.iconStatus);
        textStatusTitle = findViewById(R.id.textStatusTitle);
        textStatusDesc = findViewById(R.id.textStatusDesc);
        textDaysCovered = findViewById(R.id.textDaysCovered);
        textAutonomy = findViewById(R.id.textAutonomy);
        textUsable = findViewById(R.id.textUsable);
        textDailyNeed = findViewById(R.id.textDailyNeed);
        textOutagePower = findViewById(R.id.textOutagePower);

        findViewById(R.id.btnGoDevices).setOnClickListener(v ->
                startActivity(new Intent(this, DevicesActivity.class)));
        findViewById(R.id.btnGoScenario).setOnClickListener(v ->
                startActivity(new Intent(this, ScenarioActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        compute();
    }

    private void compute() {
        List<Device> devices = new DeviceDao(this).findAll();
        List<PowerSource> sources = new SourceDao(this).findAll();
        Scenario scenario = new ScenarioDao(this).load();

        SimulationResult result = EnergyCalculator.simulate(devices, sources, scenario);

        boolean hasContent = result.getTotalUsableWh() > 0 && result.getOutagePowerWatts() > 0;
        emptyState.setVisibility(hasContent ? View.GONE : View.VISIBLE);
        contentGroup.setVisibility(hasContent ? View.VISIBLE : View.GONE);
        if (!hasContent) {
            return;
        }

        applyStatus(result);

        textDaysCovered.setText(getString(R.string.res_days_value,
                result.getDaysCovered(), result.getSimulatedDays()));
        textAutonomy.setText(FormatUtils.duration(this, result.getAutonomyHours()));
        textUsable.setText(FormatUtils.wh(this, result.getTotalUsableWh()));
        textDailyNeed.setText(FormatUtils.wh(this, result.getDailyNeedWh()));
        textOutagePower.setText(FormatUtils.watts(this, result.getOutagePowerWatts()));

        chart.setTimeline(result.getTimeline(), result.getTotalUsableWh());
        bindNotes(result);
    }

    private void applyStatus(SimulationResult result) {
        int colorRes;
        int titleRes;
        int descRes;
        switch (result.getStatus()) {
            case GOOD:
                colorRes = R.color.dd_green;
                titleRes = R.string.results_status_good;
                descRes = R.string.results_status_good_desc;
                break;
            case WARNING:
                colorRes = R.color.dd_amber;
                titleRes = R.string.results_status_warning;
                descRes = R.string.results_status_warning_desc;
                break;
            case CRITICAL:
            default:
                colorRes = R.color.dd_red;
                titleRes = R.string.results_status_critical;
                descRes = R.string.results_status_critical_desc;
                break;
        }
        int color = getColor(colorRes);
        textStatusTitle.setText(titleRes);
        textStatusTitle.setTextColor(color);
        textStatusDesc.setText(descRes);
        textAutonomy.setTextColor(color);
        iconStatus.setColorFilter(color);
        cardStatus.setBackgroundResource(R.drawable.bg_card_highlight);

        int backgroundRes;
        if (colorRes == R.color.dd_green) {
            backgroundRes = R.drawable.bg_chip_green;
        } else if (colorRes == R.color.dd_amber) {
            backgroundRes = R.drawable.bg_chip_amber;
        } else {
            backgroundRes = R.drawable.bg_chip_red;
        }
        iconStatus.setBackgroundResource(backgroundRes);
    }

    private void bindNotes(SimulationResult result) {
        notesContainer.removeAllViews();
        boolean any = false;
        for (String note : result.getNotes()) {
            Integer textRes = textForNote(note);
            if (textRes == null) {
                continue;
            }
            View row = LayoutInflater.from(this).inflate(R.layout.item_note, notesContainer, false);
            ((TextView) row.findViewById(R.id.textNote)).setText(textRes);
            notesContainer.addView(row);
            any = true;
        }

        if (result.getCriticalDeviceName() != null) {
            View row = LayoutInflater.from(this).inflate(R.layout.item_note, notesContainer, false);
            ((TextView) row.findViewById(R.id.textNote)).setText(
                    getString(R.string.res_critical_device, result.getCriticalDeviceName()));
            notesContainer.addView(row);
            any = true;
        }

        View cardNotes = findViewById(R.id.cardNotes);
        cardNotes.setVisibility(any ? View.VISIBLE : View.GONE);
    }

    private Integer textForNote(String note) {
        switch (note) {
            case "NOTE_NO_SOURCE":
                return R.string.note_no_source_text;
            case "NOTE_NO_CRITICAL":
                return R.string.note_no_critical_text;
            case "NOTE_NOT_ENOUGH":
                return R.string.note_not_enough_text;
            case "NOTE_SHORT_AUTONOMY":
                return R.string.note_short_autonomy_text;
            case "NOTE_SOLAR_HELP":
                return R.string.note_solar_help_text;
            default:
                return null;
        }
    }
}
