package tn.dhawidarek.app.engine;

import java.util.ArrayList;
import java.util.List;

import tn.dhawidarek.app.model.Device;
import tn.dhawidarek.app.model.PowerSource;
import tn.dhawidarek.app.model.Scenario;

/**
 * Moteur de calcul d'autonomie énergétique de DhawiDarek.
 * <p>
 * Modèle « intermédiaire » retenu pour le projet académique :
 * <ul>
 *   <li>Autonomie = énergie disponible (Wh) ÷ puissance sollicitée (W) ;</li>
 *   <li>l'énergie disponible tient compte du rendement global de chaque
 *       source (batteries, onduleur, groupe électrogène) ;</li>
 *   <li>la simulation répète des cycles coupure / retour du courant sur
 *       plusieurs jours, avec recharge pendant les heures de réseau
 *       (panneaux solaires) et déstockage pendant les coupures.</li>
 * </ul>
 * <p>
 * Règles du foyer : pendant une coupure, seuls les appareils marqués
 * « critique » sont alimentés ; les autres le sont uniquement lorsque le
 * courant est présent.
 */
public final class EnergyCalculator {

    /** Rendement appliqué aux panneaux solaires (onduleur + pertes). */
    private static final double SOLAR_EFFICIENCY = 0.80;

    private EnergyCalculator() {
        // Classe utilitaire.
    }

    /** Puissance de tous les appareils du foyer, en W. */
    public static double totalPowerProfile(List<Device> devices) {
        double total = 0;
        for (Device device : devices) {
            total += device.totalPowerWatts();
        }
        return total;
    }

    /** Puissance sollicitée pendant une coupure (appareils critiques). */
    public static double outagePower(List<Device> devices) {
        double total = 0;
        for (Device device : devices) {
            if (device.isCritical()) {
                total += device.totalPowerWatts();
            }
        }
        return total;
    }

    /** Énergie réellement disponible dans toutes les sources activées. */
    public static double totalUsableWh(List<PowerSource> sources) {
        double total = 0;
        for (PowerSource source : sources) {
            if (source.isEnabled()) {
                total += source.usableWh();
            }
        }
        return total;
    }

    /**
     * Calcule la simulation complète.
     *
     * @param devices appareils du foyer (peut être vide)
     * @param sources sources d'énergie (peut être vide)
     * @param scenario scénario de coupures
     */
    public static SimulationResult simulate(List<Device> devices,
                                            List<PowerSource> sources,
                                            Scenario scenario) {
        List<String> notes = new ArrayList<>();

        double totalPower = totalPowerProfile(devices);
        double outagePower = outagePower(devices);
        double usableWh = totalUsableWh(sources);
        double dailyOutageHours = scenario.dailyOutageHours();

        // Énergie apportée quotidiennement par les panneaux solaires.
        double dailyInputWh = 0;
        for (PowerSource source : sources) {
            if (source.isEnabled() && source.dailyInputWh() > 0) {
                dailyInputWh += source.dailyInputWh() * SOLAR_EFFICIENCY;
            }
        }

        // Énergie nécessaire pendant une journée de coupures.
        double dailyNeedWh = outagePower * dailyOutageHours;

        // 1) Autonomie théorique à pleine charge (tous appareils allumés).
        double autonomyHours = totalPower > 0 ? usableWh / totalPower : 0;

        // 2) Simulation jour par jour de la réserve restante.
        List<SimulationResult.DayPoint> timeline = new ArrayList<>();
        double reserve = usableWh;
        double minReserve = usableWh;
        int daysCovered = 0;
        int simulatedDays = Math.max(1, scenario.getDays());
        double firstDayEnd = reserve;

        // Appareil critique le plus gourmand, pour le diagnostic.
        String biggestCritical = null;
        double biggestCriticalPower = -1;
        for (Device device : devices) {
            if (device.isCritical() && device.totalPowerWatts() > biggestCriticalPower) {
                biggestCriticalPower = device.totalPowerWatts();
                biggestCritical = device.getName();
            }
        }

        String firstFailingDevice = null;
        for (int day = 1; day <= simulatedDays; day++) {
            // Coupures du jour : déstockage.
            reserve -= dailyNeedWh;

            // Retour du courant : recharge éventuelle (solaire).
            if (reserve > 0) {
                reserve += dailyInputWh;
            }

            if (reserve <= 0) {
                reserve = 0;
                if (firstFailingDevice == null && biggestCritical != null) {
                    firstFailingDevice = biggestCritical;
                }
            } else {
                daysCovered++;
            }

            minReserve = Math.min(minReserve, reserve);
            timeline.add(new SimulationResult.DayPoint(day, reserve));

            if (day == 1) {
                firstDayEnd = reserve;
            }
            if (reserve <= 0) {
                // La réserve est épuisée : le reste de la chronologie reste à 0.
                for (int rest = day + 1; rest <= simulatedDays; rest++) {
                    timeline.add(new SimulationResult.DayPoint(rest, 0));
                }
                break;
            }
        }

        // 3) Diagnostics pédagogiques.
        SimulationResult.Status status;
        double dayNeed = dailyNeedWh > 0 ? dailyNeedWh : 1;
        double ratio = firstDayEnd / dayNeed;

        if (usableWh <= 0 || outagePower <= 0) {
            status = SimulationResult.Status.CRITICAL;
            if (usableWh <= 0) {
                notes.add("NOTE_NO_SOURCE");
            }
            if (outagePower <= 0) {
                notes.add("NOTE_NO_CRITICAL");
            }
        } else if (daysCovered >= simulatedDays) {
            status = SimulationResult.Status.GOOD;
        } else if (ratio >= 1.0 || daysCovered >= 1) {
            status = SimulationResult.Status.WARNING;
        } else {
            status = SimulationResult.Status.CRITICAL;
        }

        if (daysCovered < simulatedDays && usableWh > 0 && outagePower > 0) {
            notes.add("NOTE_NOT_ENOUGH");
        }
        if (autonomyHours > 0 && autonomyHours < dailyOutageHours) {
            notes.add("NOTE_SHORT_AUTONOMY");
        }
        if (dailyInputWh > 0) {
            notes.add("NOTE_SOLAR_HELP");
        }

        return new SimulationResult(
                totalPower,
                outagePower,
                usableWh,
                autonomyHours,
                dailyNeedWh,
                dailyInputWh,
                firstDayEnd,
                daysCovered,
                minReserve,
                simulatedDays,
                dailyOutageHours,
                status,
                firstFailingDevice,
                timeline,
                notes);
    }
}
