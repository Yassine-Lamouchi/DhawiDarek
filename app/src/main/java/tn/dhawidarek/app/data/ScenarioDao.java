package tn.dhawidarek.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import tn.dhawidarek.app.model.Scenario;

/**
 * Mémorise les paramètres du scénario de coupures dans SQLite.
 */
public class ScenarioDao {

    private final DatabaseHelper helper;

    public ScenarioDao(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    public Scenario load() {
        Scenario scenario = new Scenario();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(DbContract.ScenarioEntry.TABLE,
                null, null, null, null, null, null)) {
            while (cursor.moveToNext()) {
                String key = cursor.getString(
                        cursor.getColumnIndexOrThrow(DbContract.ScenarioEntry.KEY));
                String value = cursor.getString(
                        cursor.getColumnIndexOrThrow(DbContract.ScenarioEntry.VALUE));
                apply(scenario, key, value);
            }
        }
        return scenario;
    }

    public void save(Scenario scenario) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            put(db, DbContract.ScenarioEntry.K_OUTAGES, String.valueOf(scenario.getOutagesPerDay()));
            put(db, DbContract.ScenarioEntry.K_HOURS, String.valueOf(scenario.getAverageOutageHours()));
            put(db, DbContract.ScenarioEntry.K_DAYS, String.valueOf(scenario.getDays()));
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void put(SQLiteDatabase db, String key, String value) {
        ContentValues values = new ContentValues();
        values.put(DbContract.ScenarioEntry.KEY, key);
        values.put(DbContract.ScenarioEntry.VALUE, value);
        db.insertWithOnConflict(DbContract.ScenarioEntry.TABLE, null, values,
                SQLiteDatabase.CONFLICT_REPLACE);
    }

    private void apply(Scenario scenario, String key, String value) {
        try {
            switch (key) {
                case DbContract.ScenarioEntry.K_OUTAGES:
                    scenario.setOutagesPerDay(Integer.parseInt(value));
                    break;
                case DbContract.ScenarioEntry.K_HOURS:
                    scenario.setAverageOutageHours(Double.parseDouble(value));
                    break;
                case DbContract.ScenarioEntry.K_DAYS:
                    scenario.setDays(Integer.parseInt(value));
                    break;
                default:
                    break;
            }
        } catch (NumberFormatException ignored) {
            // Valeur corrompue : on conserve la valeur par défaut.
        }
    }
}
