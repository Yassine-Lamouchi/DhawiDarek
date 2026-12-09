package tn.dhawidarek.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import tn.dhawidarek.app.model.PowerSource;
import tn.dhawidarek.app.model.SourceType;

/**
 * Accès aux sources d'énergie dans SQLite.
 */
public class SourceDao {

    private final DatabaseHelper helper;

    public SourceDao(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public List<PowerSource> findAll() {
        List<PowerSource> sources = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(DbContract.SourceEntry.TABLE,
                null, null, null, null, null, DbContract.SourceEntry.ID + " ASC")) {
            while (cursor.moveToNext()) {
                sources.add(readSource(cursor));
            }
        }
        return sources;
    }

    public long insert(PowerSource source) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long id = db.insert(DbContract.SourceEntry.TABLE, null, toValues(source));
        source.setId(id);
        return id;
    }

    public void update(PowerSource source) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.update(DbContract.SourceEntry.TABLE, toValues(source),
                DbContract.SourceEntry.ID + " = ?",
                new String[]{String.valueOf(source.getId())});
    }

    public void delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete(DbContract.SourceEntry.TABLE,
                DbContract.SourceEntry.ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    private ContentValues toValues(PowerSource source) {
        ContentValues values = new ContentValues();
        values.put(DbContract.SourceEntry.NAME, source.getName());
        values.put(DbContract.SourceEntry.TYPE, source.getType().getKey());
        values.put(DbContract.SourceEntry.CAPACITY, source.getCapacityWh());
        values.put(DbContract.SourceEntry.EFFICIENCY, source.getEfficiencyPercent());
        values.put(DbContract.SourceEntry.FUEL_LITERS, source.getFuelLiters());
        values.put(DbContract.SourceEntry.FUEL_RATE, source.getFuelLitersPerHour());
        values.put(DbContract.SourceEntry.RATED_WATTS, source.getRatedWatts());
        values.put(DbContract.SourceEntry.SOLAR_DAILY, source.getSolarDailyWh());
        values.put(DbContract.SourceEntry.ENABLED, source.isEnabled() ? 1 : 0);
        return values;
    }

    private PowerSource readSource(Cursor cursor) {
        PowerSource source = new PowerSource();
        source.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.ID)));
        source.setName(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.NAME)));
        source.setType(SourceType.fromKey(
                cursor.getString(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.TYPE))));
        source.setCapacityWh(cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.CAPACITY)));
        source.setEfficiencyPercent(cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.EFFICIENCY)));
        source.setFuelLiters(cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.FUEL_LITERS)));
        source.setFuelLitersPerHour(cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.FUEL_RATE)));
        source.setRatedWatts(cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.RATED_WATTS)));
        source.setSolarDailyWh(cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.SOLAR_DAILY)));
        source.setEnabled(cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.SourceEntry.ENABLED)) == 1);
        return source;
    }
}
