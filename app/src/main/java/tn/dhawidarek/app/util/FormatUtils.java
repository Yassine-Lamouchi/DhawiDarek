package tn.dhawidarek.app.util;

import android.content.Context;

import java.util.Locale;

import tn.dhawidarek.app.R;

/**
 * Formatage localisé des nombres, durées et énergies.
 */
public final class FormatUtils {

    private FormatUtils() {
    }

    /** Puissance en watts, sans décimale inutile : « 320 W ». */
    public static String watts(Context context, double value) {
        return context.getString(R.string.unit_watts, formatDecimal(value, Math.abs(value) < 100 ? 1 : 0));
    }

    /** Énergie en wattheures : « 1 200 Wh ». */
    public static String wh(Context context, double value) {
        return context.getString(R.string.unit_wh, formatDecimal(Math.max(0, value), 0));
    }

    /** Durée en heures / minutes : « 3 h 45 min ». */
    public static String duration(Context context, double hours) {
        if (hours <= 0 || Double.isNaN(hours) || Double.isInfinite(hours)) {
            return context.getString(R.string.unit_duration_zero);
        }
        int totalMinutes = (int) Math.round(hours * 60);
        int h = totalMinutes / 60;
        int m = totalMinutes % 60;
        if (m == 0) {
            return context.getString(R.string.unit_duration_hours, h);
        }
        return context.getString(R.string.unit_duration, h, m);
    }

    /** Nombre entier localisé. */
    public static String integer(double value) {
        return String.format(Locale.getDefault(), "%.0f", value);
    }

    /** Nombre avec une décimale au maximum. */
    public static String formatDecimal(double value, int decimals) {
        String pattern = decimals > 0 ? "%." + decimals + "f" : "%.0f";
        return String.format(Locale.getDefault(), pattern, value);
    }
}
