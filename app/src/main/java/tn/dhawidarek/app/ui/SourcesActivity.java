package tn.dhawidarek.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import tn.dhawidarek.app.R;
import tn.dhawidarek.app.data.SourceDao;
import tn.dhawidarek.app.model.PowerSource;
import tn.dhawidarek.app.model.SourceType;
import tn.dhawidarek.app.ui.adapter.SourceAdapter;
import tn.dhawidarek.app.util.FormatUtils;

/**
 * Liste des sources d'énergie : ajout, modification et suppression.
 * <p>
 * Le formulaire s'adapte au type choisi : capacité (batterie, powerbank),
 * carburant (groupe électrogène) ou production quotidienne (panneau solaire).
 */
public class SourcesActivity extends AppBarActivity implements SourceAdapter.Listener {

    private SourceDao dao;
    private SourceAdapter adapter;
    private RecyclerView recycler;
    private View emptyState;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_sources;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHeader(R.string.sources_title, R.string.sources_subtitle);

        dao = new SourceDao(this);
        recycler = findViewById(R.id.recyclerSources);
        emptyState = findViewById(R.id.emptyState);

        adapter = new SourceAdapter(this);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddSource).setOnClickListener(v -> showSourceDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        List<PowerSource> sources = dao.findAll();
        adapter.submit(sources);
        boolean empty = sources.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEdit(PowerSource source) {
        showSourceDialog(source);
    }

    @Override
    public void onDelete(PowerSource source) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    dao.delete(source.getId());
                    reload();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void showSourceDialog(PowerSource existing) {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_source, null, false);

        TextInputLayout nameLayout = content.findViewById(R.id.inputNameLayout);
        TextInputEditText inputName = content.findViewById(R.id.inputName);
        ChipGroup typeGroup = content.findViewById(R.id.typeGroup);
        TextInputLayout capacityLayout = content.findViewById(R.id.inputCapacityLayout);
        TextInputEditText inputCapacity = content.findViewById(R.id.inputCapacity);
        TextInputLayout efficiencyLayout = content.findViewById(R.id.inputEfficiencyLayout);
        TextInputEditText inputEfficiency = content.findViewById(R.id.inputEfficiency);
        View groupGenerator = content.findViewById(R.id.groupGenerator);
        TextInputEditText inputRated = content.findViewById(R.id.inputRated);
        TextInputEditText inputFuel = content.findViewById(R.id.inputFuel);
        TextInputEditText inputFuelRate = content.findViewById(R.id.inputFuelRate);
        TextInputLayout solarLayout = content.findViewById(R.id.inputSolarLayout);
        TextInputEditText inputSolar = content.findViewById(R.id.inputSolar);
        MaterialSwitch switchEnabled = content.findViewById(R.id.switchEnabled);
        TextView textUsablePreview = content.findViewById(R.id.textUsablePreview);

        SourceType[] types = {SourceType.BATTERY, SourceType.POWERBANK, SourceType.GENERATOR,
                SourceType.SOLAR, SourceType.OTHER};
        final SourceType[] selectedType = {existing != null ? existing.getType() : SourceType.BATTERY};

        for (SourceType type : types) {
            Chip chip = new Chip(this);
            chip.setText(SourceAdapter.labelFor(type));
            chip.setCheckable(true);
            chip.setTag(type);
            chip.setChecked(type == selectedType[0]);
            chip.setOnClickListener(v -> {
                selectedType[0] = type;
                applyTypeUi(type, capacityLayout, groupGenerator, solarLayout);
            });
            typeGroup.addView(chip);
        }

        if (existing != null) {
            inputName.setText(existing.getName());
            inputCapacity.setText(FormatUtils.integer(existing.getCapacityWh()));
            inputEfficiency.setText(String.valueOf(existing.getEfficiencyPercent()));
            if (existing.getRatedWatts() > 0) {
                inputRated.setText(FormatUtils.integer(existing.getRatedWatts()));
            }
            if (existing.getFuelLiters() > 0) {
                inputFuel.setText(FormatUtils.formatDecimal(existing.getFuelLiters(), 1));
            }
            if (existing.getFuelLitersPerHour() > 0) {
                inputFuelRate.setText(FormatUtils.formatDecimal(existing.getFuelLitersPerHour(), 2));
            }
            if (existing.getSolarDailyWh() > 0) {
                inputSolar.setText(FormatUtils.integer(existing.getSolarDailyWh()));
            }
            switchEnabled.setChecked(existing.isEnabled());
        }

        applyTypeUi(selectedType[0], capacityLayout, groupGenerator, solarLayout);

        Runnable updatePreview = () -> {
            double efficiency = Math.max(10, Math.min(100, parseDouble(safeText(inputEfficiency), 85)));
            double usable;
            if (selectedType[0] == SourceType.GENERATOR) {
                double liters = parseDouble(safeText(inputFuel), 0);
                double rate = parseDouble(safeText(inputFuelRate), 0);
                double rated = parseDouble(safeText(inputRated), 0);
                usable = rate > 0 ? (liters / rate) * rated * (efficiency / 100) : 0;
            } else if (selectedType[0] == SourceType.SOLAR) {
                usable = 0;
            } else {
                usable = parseDouble(safeText(inputCapacity), 0) * efficiency / 100;
            }
            textUsablePreview.setText(getString(R.string.source_usable_energy) + " : "
                    + FormatUtils.wh(this, usable));
        };
        updatePreview.run();

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? R.string.add_source : R.string.edit_source)
                .setView(content)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String name = safeText(inputName).trim();
                    if (name.isEmpty()) {
                        nameLayout.setError(getString(R.string.error_required));
                        return;
                    }
                    nameLayout.setError(null);

                    PowerSource source = existing != null ? existing : new PowerSource();
                    source.setName(name);
                    source.setType(selectedType[0]);
                    source.setEfficiencyPercent((int) Math.max(10,
                            Math.min(100, parseDouble(safeText(inputEfficiency), 85))));
                    source.setCapacityWh(parseDouble(safeText(inputCapacity), 0));
                    source.setRatedWatts(parseDouble(safeText(inputRated), 0));
                    source.setFuelLiters(parseDouble(safeText(inputFuel), 0));
                    source.setFuelLitersPerHour(parseDouble(safeText(inputFuelRate), 0));
                    source.setSolarDailyWh(parseDouble(safeText(inputSolar), 0));
                    source.setEnabled(switchEnabled.isChecked());

                    if (selectedType[0] == SourceType.GENERATOR) {
                        source.setCapacityWh(0);
                        source.setSolarDailyWh(0);
                    } else if (selectedType[0] == SourceType.SOLAR) {
                        source.setCapacityWh(0);
                        source.setFuelLiters(0);
                        source.setFuelLitersPerHour(0);
                        source.setRatedWatts(0);
                    } else {
                        source.setFuelLiters(0);
                        source.setFuelLitersPerHour(0);
                        source.setRatedWatts(0);
                        source.setSolarDailyWh(0);
                    }

                    if (existing == null) {
                        dao.insert(source);
                    } else {
                        dao.update(source);
                    }
                    dialog.dismiss();
                    reload();
                }));

        dialog.show();
    }

    /** Affiche les champs utiles au type sélectionné. */
    private void applyTypeUi(SourceType type,
                             TextInputLayout capacityLayout,
                             View groupGenerator,
                             TextInputLayout solarLayout) {
        capacityLayout.setVisibility(type.usesCapacity() ? View.VISIBLE : View.GONE);
        groupGenerator.setVisibility(type == SourceType.GENERATOR ? View.VISIBLE : View.GONE);
        solarLayout.setVisibility(type == SourceType.SOLAR ? View.VISIBLE : View.GONE);
    }

    private static String safeText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    private static double parseDouble(String value, double fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
