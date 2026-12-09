package tn.dhawidarek.app.data;

/**
 * Contrat de la base SQLite locale : noms de tables, colonnes et requêtes.
 * <p>
 * Toutes les données restent sur le téléphone ; aucun serveur distant
 * n'est utilisé.
 */
public final class DbContract {

    public static final String DB_NAME = "dhawidarek.db";
    public static final int DB_VERSION = 1;

    private DbContract() {
    }

    /** Table des appareils électriques. */
    public static final class DeviceEntry {
        public static final String TABLE = "devices";
        public static final String ID = "_id";
        public static final String NAME = "name";
        public static final String ICON = "icon_key";
        public static final String POWER = "power_watts";
        public static final String QUANTITY = "quantity";
        public static final String HOURS = "hours_per_day";
        public static final String CRITICAL = "critical";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " ("
                        + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + NAME + " TEXT NOT NULL, "
                        + ICON + " TEXT NOT NULL DEFAULT 'other', "
                        + POWER + " REAL NOT NULL DEFAULT 0, "
                        + QUANTITY + " INTEGER NOT NULL DEFAULT 1, "
                        + HOURS + " INTEGER NOT NULL DEFAULT 1, "
                        + CRITICAL + " INTEGER NOT NULL DEFAULT 0)";

        private DeviceEntry() {
        }
    }

    /** Table des sources d'énergie de secours. */
    public static final class SourceEntry {
        public static final String TABLE = "sources";
        public static final String ID = "_id";
        public static final String NAME = "name";
        public static final String TYPE = "type_key";
        public static final String CAPACITY = "capacity_wh";
        public static final String EFFICIENCY = "efficiency_percent";
        public static final String FUEL_LITERS = "fuel_liters";
        public static final String FUEL_RATE = "fuel_rate";
        public static final String RATED_WATTS = "rated_watts";
        public static final String SOLAR_DAILY = "solar_daily_wh";
        public static final String ENABLED = "enabled";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " ("
                        + ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + NAME + " TEXT NOT NULL, "
                        + TYPE + " TEXT NOT NULL DEFAULT 'battery', "
                        + CAPACITY + " REAL NOT NULL DEFAULT 0, "
                        + EFFICIENCY + " INTEGER NOT NULL DEFAULT 85, "
                        + FUEL_LITERS + " REAL NOT NULL DEFAULT 0, "
                        + FUEL_RATE + " REAL NOT NULL DEFAULT 0, "
                        + RATED_WATTS + " REAL NOT NULL DEFAULT 0, "
                        + SOLAR_DAILY + " REAL NOT NULL DEFAULT 0, "
                        + ENABLED + " INTEGER NOT NULL DEFAULT 1)";

        private SourceEntry() {
        }
    }

    /** Préférences du scénario de coupures (clé / valeur). */
    public static final class ScenarioEntry {
        public static final String TABLE = "scenario";
        public static final String KEY = "pref_key";
        public static final String VALUE = "pref_value";

        public static final String SQL_CREATE =
                "CREATE TABLE " + TABLE + " ("
                        + KEY + " TEXT PRIMARY KEY, "
                        + VALUE + " TEXT NOT NULL)";

        public static final String K_OUTAGES = "outages_per_day";
        public static final String K_HOURS = "average_outage_hours";
        public static final String K_DAYS = "days";

        private ScenarioEntry() {
        }
    }
}
