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
import tn.dhawidarek.app.model.PowerSource;
import tn.dhawidarek.app.util.FormatUtils;
import tn.dhawidarek.app.util.IconResolver;

/**
 * Liste des sources d'énergie avec action supprimer.
 */
public class SourceAdapter extends RecyclerView.Adapter<SourceAdapter.SourceViewHolder> {

    public interface Listener {
        void onEdit(PowerSource source);

        void onDelete(PowerSource source);
    }

    /** Libellés des types de sources, résolus via les chaînes localisées. */
    public static int labelFor(tn.dhawidarek.app.model.SourceType type) {
        switch (type) {
            case POWERBANK:
                return R.string.type_powerbank;
            case GENERATOR:
                return R.string.type_generator;
            case SOLAR:
                return R.string.type_solar;
            case OTHER:
                return R.string.type_other;
            case BATTERY:
            default:
                return R.string.type_battery;
        }
    }

    private final List<PowerSource> items = new ArrayList<>();
    private final Listener listener;

    public SourceAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<PowerSource> sources) {
        items.clear();
        items.addAll(sources);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SourceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_source, parent, false);
        return new SourceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SourceViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class SourceViewHolder extends RecyclerView.ViewHolder {

        private final ImageView imageIcon;
        private final TextView textName;
        private final TextView textType;
        private final TextView textUsable;
        private final TextView textEfficiency;
        private final TextView textState;

        SourceViewHolder(@NonNull View itemView) {
            super(itemView);
            imageIcon = itemView.findViewById(R.id.imageIcon);
            textName = itemView.findViewById(R.id.textName);
            textType = itemView.findViewById(R.id.textType);
            textUsable = itemView.findViewById(R.id.textUsable);
            textEfficiency = itemView.findViewById(R.id.textEfficiency);
            textState = itemView.findViewById(R.id.textState);

            itemView.findViewById(R.id.buttonDelete).setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onDelete(items.get(position));
                }
            });
            itemView.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onEdit(items.get(position));
                }
            });
        }

        void bind(PowerSource source) {
            imageIcon.setImageDrawable(IconResolver.sourceIcon(itemView.getContext(), source.getType()));
            textName.setText(source.getName());
            textType.setText(labelFor(source.getType()));

            double usable = source.usableWh();
            textUsable.setText(FormatUtils.wh(itemView.getContext(), usable));
            textEfficiency.setText(FormatUtils.integer(source.getEfficiencyPercent()) + " %");

            if (source.isEnabled()) {
                textState.setText(R.string.source_chip_on);
                textState.setTextColor(itemView.getContext().getColor(R.color.dd_green));
                textState.setBackgroundResource(R.drawable.bg_badge_green);
            } else {
                textState.setText(R.string.source_chip_off);
                textState.setTextColor(itemView.getContext().getColor(R.color.dd_text_secondary));
                textState.setBackgroundResource(R.drawable.bg_badge_red);
            }
        }
    }
}
