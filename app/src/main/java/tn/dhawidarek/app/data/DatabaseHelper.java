package tn.dhawidarek.app.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Crée et versionne la base SQLite locale de DhawiDarek.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static volatile DatabaseHelper instance;

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DbContract.DB_NAME, null, DbContract.DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(DbContract.DeviceEntry.SQL_CREATE);
        db.execSQL(DbContract.SourceEntry.SQL_CREATE);
        db.execSQL(DbContract.ScenarioEntry.SQL_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Première version publiée : aucune migration nécessaire.
    }
}
