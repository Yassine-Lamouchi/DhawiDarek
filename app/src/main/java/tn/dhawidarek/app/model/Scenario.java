package tn.dhawidarek.app.model;

/**
 * Scénario de coupures saisi par l'utilisateur.
 * <p>
 * Exemple : « 2 coupures par jour d'une durée moyenne de 2 h, simulées
 * sur 7 jours ».
 */
public class Scenario {

    public static final int MIN_OUTAGES = 1;
    public static final int MAX_OUTAGES = 8;
    public static final int MIN_DAYS = 1;
    public static final int MAX_DAYS = 14;

    private int outagesPerDay = 2;
    private double averageOutageHours = 2.0;
    private int days = 7;

    public int getOutagesPerDay() {
        return outagesPerDay;
    }

    public void setOutagesPerDay(int outagesPerDay) {
        this.outagesPerDay = outagesPerDay;
    }

    public double getAverageOutageHours() {
        return averageOutageHours;
    }

    public void setAverageOutageHours(double averageOutageHours) {
        this.averageOutageHours = averageOutageHours;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    /** Durée totale de coupure sur une journée, en heures. */
    public double dailyOutageHours() {
        return outagesPerDay * averageOutageHours;
    }

    /** Durée passée sur le réseau électrique sur une journée, en heures. */
    public double dailyGridHours() {
        return Math.max(0, 24 - dailyOutageHours());
    }
}
