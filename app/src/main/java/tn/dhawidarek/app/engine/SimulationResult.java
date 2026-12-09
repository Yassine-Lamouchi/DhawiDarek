package tn.dhawidarek.app.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Résultat complet d'une simulation d'autonomie.
 * <p>
 * L'objet est immuable : il est construit par {@link EnergyCalculator} puis
 * simplement affiché par l'interface.
 */
public class SimulationResult {

    /** Statut global affiché en couleur. */
    public enum Status {
        GOOD,
        WARNING,
        CRITICAL
    }

    private final double totalPowerWatts;
    private final double outagePowerWatts;
    private final double totalUsableWh;
    private final double autonomyHours;
    private final double dailyNeedWh;
    private final double dailyInputWh;
    private final double firstDayEndWh;
    private final int daysCovered;
    private final double minReserveWh;
    private final int simulatedDays;
    private final double dailyOutageHours;
    private final Status status;
    private final String criticalDeviceName;
    private final List<DayPoint> timeline;
    private final List<String> notes;

    SimulationResult(double totalPowerWatts,
                     double outagePowerWatts,
                     double totalUsableWh,
                     double autonomyHours,
                     double dailyNeedWh,
                     double dailyInputWh,
                     double firstDayEndWh,
                     int daysCovered,
                     double minReserveWh,
                     int simulatedDays,
                     double dailyOutageHours,
                     Status status,
                     String criticalDeviceName,
                     List<DayPoint> timeline,
                     List<String> notes) {
        this.totalPowerWatts = totalPowerWatts;
        this.outagePowerWatts = outagePowerWatts;
        this.totalUsableWh = totalUsableWh;
        this.autonomyHours = autonomyHours;
        this.dailyNeedWh = dailyNeedWh;
        this.dailyInputWh = dailyInputWh;
        this.firstDayEndWh = firstDayEndWh;
        this.daysCovered = daysCovered;
        this.minReserveWh = minReserveWh;
        this.simulatedDays = simulatedDays;
        this.dailyOutageHours = dailyOutageHours;
        this.status = status;
        this.criticalDeviceName = criticalDeviceName;
        this.timeline = Collections.unmodifiableList(new ArrayList<>(timeline));
        this.notes = Collections.unmodifiableList(new ArrayList<>(notes));
    }

    public double getTotalPowerWatts() {
        return totalPowerWatts;
    }

    /** Puissance des seuls appareils critiques. */
    public double getOutagePowerWatts() {
        return outagePowerWatts;
    }

    /** Énergie réellement disponible après application des rendements. */
    public double getTotalUsableWh() {
        return totalUsableWh;
    }

    /** Autonomie théorique à pleine charge, en heures. */
    public double getAutonomyHours() {
        return autonomyHours;
    }

    /** Énergie nécessaire pour couvrir une journée de coupures. */
    public double getDailyNeedWh() {
        return dailyNeedWh;
    }

    /** Énergie apportée quotidiennement (solaire, groupe en recharge…). */
    public double getDailyInputWh() {
        return dailyInputWh;
    }

    /** Réserve restante à la fin du premier jour simulé. */
    public double getFirstDayEndWh() {
        return firstDayEndWh;
    }

    /** Nombre de jours entiers couverts par la réserve actuelle. */
    public int getDaysCovered() {
        return daysCovered;
    }

    /** Réserve la plus basse atteinte pendant la simulation. */
    public double getMinReserveWh() {
        return minReserveWh;
    }

    public int getSimulatedDays() {
        return simulatedDays;
    }

    public double getDailyOutageHours() {
        return dailyOutageHours;
    }

    public Status getStatus() {
        return status;
    }

    /** Appareil critique qui tombe en premier en cas de pénurie, ou null. */
    public String getCriticalDeviceName() {
        return criticalDeviceName;
    }

    public List<DayPoint> getTimeline() {
        return timeline;
    }

    public List<String> getNotes() {
        return notes;
    }

    /** Point journalier de la chronologie (réserve en Wh à la fin du jour). */
    public static class DayPoint {
        private final int day;
        private final double remainingWh;

        public DayPoint(int day, double remainingWh) {
            this.day = day;
            this.remainingWh = remainingWh;
        }

        public int getDay() {
            return day;
        }

        public double getRemainingWh() {
            return remainingWh;
        }
    }
}
