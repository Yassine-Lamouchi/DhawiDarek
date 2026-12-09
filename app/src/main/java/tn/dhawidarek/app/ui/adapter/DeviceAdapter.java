package tn.dhawidarek.app.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import tn.dhawidarek.app.R;
import tn.dhawidarek.app.model.Device;
import tn.dhawidarek.app.util.FormatUtils;
import tn.dhawidarek.app.util.IconResolver;

/**
 * Liste des appareils du foyer avec actions modifier / supprimer.
 */
public class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder> {

    /** Callbacks déclenchés depuis une ligne de la liste. */
    public interface Listener {
        void onEdit(Device device);

        void onDelete(Device device);
    }

    private final List<Device> items = new ArrayList<>();
    private final Listener listener;

    public DeviceAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<Device> devices) {
        items.clear();
        items.addAll(devices);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_device, parent, false);
        return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class DeviceViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imageIcon;
        private final TextView textName;
        private final TextView textDetails;
        private final TextView textBadge;

        DeviceViewHolder(@NonNull View itemView) {
            super(itemView);
            imageIcon = itemView.findViewById(R.id.imageIcon);
            textName = itemView.findViewById(R.id.textName);
            textDetails = itemView.findViewById(R.id.textDetails);
            textBadge = itemView.findViewById(R.id.textBadge);

            itemView.findViewById(R.id.buttonEdit).setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onEdit(items.get(position));
                }
            });
            itemView.findViewById(R.id.buttonDelete).setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onDelete(items.get(position));
                }
            });
        }

        void bind(Device device) {
            imageIcon.setImageDrawable(IconResolver.deviceIcon(itemView.getContext(), device.getIconKey()));
            textName.setText(device.getName());

            String details = FormatUtils.watts(itemView.getContext(), device.getPowerWatts())
                    + " · ×" + device.getQuantity()
                    + " · " + device.getHoursPerDay() + " h/j";
            textDetails.setText(details);

            if (device.isCritical()) {
                textBadge.setText(R.string.badge_critical);
                textBadge.setTextColor(itemView.getContext().getColor(R.color.dd_primary));
                textBadge.setBackgroundResource(R.drawable.bg_badge_amber);
            } else {
                textBadge.setText(R.string.badge_standard);
                textBadge.setTextColor(itemView.getContext().getColor(R.color.dd_text_secondary));
                textBadge.setBackgroundResource(R.drawable.bg_badge_green);
            }
        }
    }
}
