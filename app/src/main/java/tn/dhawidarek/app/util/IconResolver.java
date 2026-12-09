package tn.dhawidarek.app.util;

import android.content.Context;
import android.graphics.drawable.Drawable;

import androidx.core.content.ContextCompat;

import tn.dhawidarek.app.R;
import tn.dhawidarek.app.model.SourceType;

/**
 * Convertit une clé métier (appareil ou type de source) en icône vectorielle.
 */
public final class IconResolver {

    private IconResolver() {
    }

    /** Icône d'un appareil à partir de sa clé. */
    public static Drawable deviceIcon(Context context, String iconKey) {
        int res = R.drawable.ic_device_other;
        if (iconKey != null) {
            switch (iconKey) {
                case "lamp":
                    res = R.drawable.ic_device_lamp;
                    break;
                case "tv":
                    res = R.drawable.ic_device_tv;
                    break;
                case "fridge":
                    res = R.drawable.ic_device_fridge;
                    break;
                case "fan":
                    res = R.drawable.ic_device_fan;
                    break;
                case "router":
                    res = R.drawable.ic_device_router;
                    break;
                case "phone":
                    res = R.drawable.ic_device_phone;
                    break;
                case "laptop":
                    res = R.drawable.ic_device_laptop;
                    break;
                default:
                    res = R.drawable.ic_device_other;
                    break;
            }
        }
        return ContextCompat.getDrawable(context, res);
    }

    /** Icône d'un type de source d'énergie. */
    public static Drawable sourceIcon(Context context, SourceType type) {
        int res;
        switch (type) {
            case POWERBANK:
                res = R.drawable.ic_powerbank;
                break;
            case GENERATOR:
                res = R.drawable.ic_generator;
                break;
            case SOLAR:
                res = R.drawable.ic_solar;
                break;
            case BATTERY:
            case OTHER:
            default:
                res = R.drawable.ic_battery;
                break;
        }
        return ContextCompat.getDrawable(context, res);
    }
}
