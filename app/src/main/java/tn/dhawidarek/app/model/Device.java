package tn.dhawidarek.app.model;

/**
 * Appareil électrique du foyer.
 * <p>
 * La consommation est exprimée en watts et multipliée par la quantité.
 * La durée d'utilisation quotidienne sert à estimer l'énergie consommée
 * lorsque l'application simule une journée complète.
 */
public class Device {

    private long id;
    private String name;
    private String iconKey;
    private double powerWatts;
    private int quantity;
    private int hoursPerDay;
    private boolean critical;

    public Device() {
        this.quantity = 1;
        this.hoursPerDay = 1;
        this.iconKey = IconKey.OTHER;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIconKey() {
        return iconKey;
    }

    public void setIconKey(String iconKey) {
        this.iconKey = iconKey;
    }

    public double getPowerWatts() {
        return powerWatts;
    }

    public void setPowerWatts(double powerWatts) {
        this.powerWatts = powerWatts;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getHoursPerDay() {
        return hoursPerDay;
    }

    public void setHoursPerDay(int hoursPerDay) {
        this.hoursPerDay = hoursPerDay;
    }

    public boolean isCritical() {
        return critical;
    }

    public void setCritical(boolean critical) {
        this.critical = critical;
    }

    /** Puissance totale de tous les appareils de ce modèle (quantité incluse). */
    public double totalPowerWatts() {
        return powerWatts * Math.max(1, quantity);
    }

    /** Énergie consommée sur une journée complète, en Wh. */
    public double dailyEnergyWh() {
        return totalPowerWatts() * Math.max(0, hoursPerDay);
    }

    /** Clés d'icônes autorisées pour les appareils. */
    public static final class IconKey {
        public static final String LAMP = "lamp";
        public static final String TV = "tv";
        public static final String FRIDGE = "fridge";
        public static final String FAN = "fan";
        public static final String ROUTER = "router";
        public static final String PHONE = "phone";
        public static final String LAPTOP = "laptop";
        public static final String OTHER = "other";

        private IconKey() {
        }

        public static final String[] ALL = {LAMP, TV, FRIDGE, FAN, ROUTER, PHONE, LAPTOP, OTHER};
    }
}
