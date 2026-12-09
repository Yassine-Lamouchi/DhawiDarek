package tn.dhawidarek.app.ui;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import tn.dhawidarek.app.R;
import tn.dhawidarek.app.data.DeviceDao;
import tn.dhawidarek.app.model.Device;
import tn.dhawidarek.app.ui.adapter.DeviceAdapter;
import tn.dhawidarek.app.util.FormatUtils;
import tn.dhawidarek.app.util.IconResolver;

/**
 * Liste des appareils du foyer : ajout, modification et suppression.
 */
public class DevicesActivity extends AppBarActivity implements DeviceAdapter.Listener {

    private DeviceDao dao;
    private DeviceAdapter adapter;
    private RecyclerView recycler;
    private View emptyState;

    @Override
    protected int getLayoutId() {
        return R.layout.activity_devices;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHeader(R.string.devices_title, R.string.devices_subtitle);

        dao = new DeviceDao(this);
        recycler = findViewById(R.id.recyclerDevices);
        emptyState = findViewById(R.id.emptyState);

        adapter = new DeviceAdapter(this);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapter);

        findViewById(R.id.fabAddDevice).setOnClickListener(v -> showDeviceDialog(null));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        List<Device> devices = dao.findAll();
        adapter.submit(devices);
        boolean empty = devices.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEdit(Device device) {
        showDeviceDialog(device);
    }

    @Override
    public void onDelete(Device device) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.action_delete, (d, w) -> {
                    dao.delete(device.getId());
                    reload();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    /** Boîte de dialogue de création / modification d'un appareil. */
    private void showDeviceDialog(Device existing) {
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_device, null, false);

        TextInputLayout inputNameLayout = content.findViewById(R.id.inputNameLayout);
        TextInputLayout inputPowerLayout = content.findViewById(R.id.inputPowerLayout);
        TextInputEditText inputName = content.findViewById(R.id.inputName);
        TextInputEditText inputPower = content.findViewById(R.id.inputPower);
        TextInputEditText inputQuantity = content.findViewById(R.id.inputQuantity);
        TextInputEditText inputHours = content.findViewById(R.id.inputHours);
        MaterialSwitch switchCritical = content.findViewById(R.id.switchCritical);
        LinearLayout iconRow = content.findViewById(R.id.iconRow);
        TextView textPowerPreview = content.findViewById(R.id.textPowerPreview);

        final String[] selectedIcon = {existing != null ? existing.getIconKey() : Device.IconKey.OTHER};

        if (existing != null) {
            inputName.setText(existing.getName());
            inputPower.setText(FormatUtils.integer(existing.getPowerWatts()));
            inputQuantity.setText(String.valueOf(existing.getQuantity()));
            inputHours.setText(String.valueOf(existing.getHoursPerDay()));
            switchCritical.setChecked(existing.isCritical());
        }

        // Rangée d'icônes
        final ImageView[] selectedViews = new ImageView[1];
        for (String key : Device.IconKey.ALL) {
            View item = LayoutInflater.from(this).inflate(R.layout.item_icon_choice, iconRow, false);
            ImageView image = item.findViewById(R.id.imageChoice);
            image.setImageDrawable(IconResolver.deviceIcon(this, key));
            applyIconSelection(image, key.equals(selectedIcon[0]));
            if (key.equals(selectedIcon[0])) {
                selectedViews[0] = image;
            }
            image.setOnClickListener(v -> {
                if (selectedViews[0] != null) {
                    applyIconSelection(selectedViews[0], false);
                }
                selectedViews[0] = image;
                selectedIcon[0] = key;
                applyIconSelection(image, true);
            });
            iconRow.addView(item);
        }

        // Aperçu de la puissance totale
        Runnable updatePreview = () -> {
            double watts = parseDouble(safeText(inputPower), 0);
            int qty = (int) parseDouble(safeText(inputQuantity), 1);
            textPowerPreview.setText(getString(R.string.device_power_total) + " : "
                    + FormatUtils.watts(this, watts * Math.max(1, qty)));
        };
        updatePreview.run();

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? R.string.add_device : R.string.edit_device)
                .setView(content)
                .setPositiveButton(R.string.action_save, null)
                .setNegativeButton(R.string.action_cancel, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String name = safeText(inputName).trim();
                    double power = parseDouble(safeText(inputPower), -1);
                    int qty = (int) parseDouble(safeText(inputQuantity), 1);
                    int hours = (int) parseDouble(safeText(inputHours), 1);

                    boolean valid = true;
                    if (name.isEmpty()) {
                        inputNameLayout.setError(getString(R.string.error_required));
                        valid = false;
                    } else {
                        inputNameLayout.setError(null);
                    }
                    if (power <= 0) {
                        inputPowerLayout.setError(getString(R.string.error_positive));
                        valid = false;
                    } else {
                        inputPowerLayout.setError(null);
                    }
                    if (!valid) {
                        return;
                    }

                    Device device = existing != null ? existing : new Device();
                    device.setName(name);
                    device.setPowerWatts(power);
                    device.setQuantity(Math.max(1, qty));
                    device.setHoursPerDay(Math.max(0, hours));
                    device.setCritical(switchCritical.isChecked());
                    device.setIconKey(selectedIcon[0]);

                    if (existing == null) {
                        dao.insert(device);
                    } else {
                        dao.update(device);
                    }
                    dialog.dismiss();
                    reload();
                }));

        dialog.show();
    }

    private void applyIconSelection(ImageView image, boolean selected) {
        image.setBackgroundResource(R.drawable.bg_pill);
        image.setPadding(dp(10), dp(10), dp(10), dp(10));
        image.setAlpha(selected ? 1f : 0.55f);
        image.setColorFilter(selected
                ? getColor(R.color.dd_primary)
                : getColor(R.color.dd_text_secondary));
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private static String safeText(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }

    private static double parseDouble(String value, double fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(value.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
