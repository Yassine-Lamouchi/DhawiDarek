package tn.dhawidarek.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import tn.dhawidarek.app.model.Device;

/**
 * Accès aux appareils électriques dans SQLite.
 */
public class DeviceDao {

    private final DatabaseHelper helper;

    public DeviceDao(Context context) {
        this.helper = DatabaseHelper.getInstance(context);
    }

    /** Liste tous les appareils, du plus ancien au plus récent. */
    public List<Device> findAll() {
        List<Device> devices = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cursor = db.query(DbContract.DeviceEntry.TABLE,
                null, null, null, null, null, DbContract.DeviceEntry.ID + " ASC")) {
            while (cursor.moveToNext()) {
                devices.add(readDevice(cursor));
            }
        }
        return devices;
    }

    /** Insère un appareil et retourne son identifiant. */
    public long insert(Device device) {
        SQLiteDatabase db = helper.getWritableDatabase();
        long id = db.insert(DbContract.DeviceEntry.TABLE, null, toValues(device));
        device.setId(id);
        return id;
    }

    /** Met à jour un appareil existant. */
    public void update(Device device) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.update(DbContract.DeviceEntry.TABLE, toValues(device),
                DbContract.DeviceEntry.ID + " = ?",
                new String[]{String.valueOf(device.getId())});
    }

    /** Supprime un appareil. */
    public void delete(long id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.delete(DbContract.DeviceEntry.TABLE,
                DbContract.DeviceEntry.ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    private ContentValues toValues(Device device) {
        ContentValues values = new ContentValues();
        values.put(DbContract.DeviceEntry.NAME, device.getName());
        values.put(DbContract.DeviceEntry.ICON, device.getIconKey());
        values.put(DbContract.DeviceEntry.POWER, device.getPowerWatts());
        values.put(DbContract.DeviceEntry.QUANTITY, device.getQuantity());
        values.put(DbContract.DeviceEntry.HOURS, device.getHoursPerDay());
        values.put(DbContract.DeviceEntry.CRITICAL, device.isCritical() ? 1 : 0);
        return values;
    }

    private Device readDevice(Cursor cursor) {
        Device device = new Device();
        device.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DbContract.DeviceEntry.ID)));
        device.setName(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.DeviceEntry.NAME)));
        device.setIconKey(cursor.getString(cursor.getColumnIndexOrThrow(DbContract.DeviceEntry.ICON)));
        device.setPowerWatts(cursor.getDouble(cursor.getColumnIndexOrThrow(DbContract.DeviceEntry.POWER)));
        device.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.DeviceEntry.QUANTITY)));
        device.setHoursPerDay(cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.DeviceEntry.HOURS)));
        device.setCritical(cursor.getInt(cursor.getColumnIndexOrThrow(DbContract.DeviceEntry.CRITICAL)) == 1);
        return device;
    }
}
