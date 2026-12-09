package tn.dhawidarek.app.model;

/**
 * Source d'énergie de secours du foyer (batterie, powerbank, groupe
 * électrogène ou panneau solaire).
 */
public class PowerSource {

    private long id;
    private String name;
    private SourceType type = SourceType.BATTERY;
    private double capacityWh;
    private int efficiencyPercent = 85;
    private double fuelLiters;
    private double fuelLitersPerHour;
    private double ratedWatts;
    private double solarDailyWh;
    private boolean enabled = true;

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

    public SourceType getType() {
        return type;
    }

    public void setType(SourceType type) {
        this.type = type;
    }

    public double getCapacityWh() {
        return capacityWh;
    }

    public void setCapacityWh(double capacityWh) {
        this.capacityWh = capacityWh;
    }

    public int getEfficiencyPercent() {
        return efficiencyPercent;
    }

    public void setEfficiencyPercent(int efficiencyPercent) {
        this.efficiencyPercent = efficiencyPercent;
    }

    public double getFuelLiters() {
        return fuelLiters;
    }

    public void setFuelLiters(double fuelLiters) {
        this.fuelLiters = fuelLiters;
    }

    public double getFuelLitersPerHour() {
        return fuelLitersPerHour;
    }

    public void setFuelLitersPerHour(double fuelLitersPerHour) {
        this.fuelLitersPerHour = fuelLitersPerHour;
    }

    public double getRatedWatts() {
        return ratedWatts;
    }

    public void setRatedWatts(double ratedWatts) {
        this.ratedWatts = ratedWatts;
    }

    public double getSolarDailyWh() {
        return solarDailyWh;
    }

    public void setSolarDailyWh(double solarDailyWh) {
        this.solarDailyWh = solarDailyWh;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /** Rendement normalisé entre 0 et 1. */
    public double efficiencyRatio() {
        int clamped = Math.max(10, Math.min(100, efficiencyPercent));
        return clamped / 100.0;
    }

    /**
     * Énergie réellement disponible, en Wh, après application du rendement.
     * <p>
     * Pour un groupe électrogène, l'énergie équivalente est calculée à partir
     * du carburant : (litres / consommation horaire) × puissance nominale.
     */
    public double usableWh() {
        switch (type) {
            case GENERATOR:
                if (fuelLitersPerHour <= 0) {
                    return 0;
                }
                return (fuelLiters / fuelLitersPerHour) * ratedWatts * efficiencyRatio();
            case SOLAR:
                return 0;
            case BATTERY:
            case POWERBANK:
            case OTHER:
            default:
                return capacityWh * efficiencyRatio();
        }
    }

    /** Recharge quotidienne apportée par la source, en Wh. */
    public double dailyInputWh() {
        return type == SourceType.SOLAR ? solarDailyWh : 0;
    }
}
