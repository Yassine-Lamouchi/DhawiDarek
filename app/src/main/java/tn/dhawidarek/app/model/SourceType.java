package tn.dhawidarek.app.model;

/**
 * Types de sources d'énergie de secours prises en charge.
 * <p>
 * Les trois premiers stockent de l'énergie disponible immédiatement ;
 * le panneau solaire recharge la réserve pendant les périodes de retour
 * du courant.
 */
public enum SourceType {

    BATTERY("battery", true, true, true),
    POWERBANK("powerbank", true, true, false),
    GENERATOR("generator", true, false, true),
    SOLAR("solar", false, false, false),
    OTHER("other", true, true, false);

    private final String key;
    private final boolean storage;
    private final boolean usesCapacity;
    private final boolean usesFuel;

    SourceType(String key, boolean storage, boolean usesCapacity, boolean usesFuel) {
        this.key = key;
        this.storage = storage;
        this.usesCapacity = usesCapacity;
        this.usesFuel = usesFuel;
    }

    /** Clé stable utilisée pour la persistance SQLite. */
    public String getKey() {
        return key;
    }

    /** Vrai si la source peut fournir de l'énergie immédiatement. */
    public boolean isStorage() {
        return storage;
    }

    /** Vrai si le formulaire doit demander une capacité en Wh. */
    public boolean usesCapacity() {
        return usesCapacity;
    }

    /** Vrai si le formulaire doit demander carburant / consommation. */
    public boolean usesFuel() {
        return usesFuel;
    }

    public static SourceType fromKey(String key) {
        if (key != null) {
            for (SourceType type : values()) {
                if (type.key.equals(key)) {
                    return type;
                }
            }
        }
        return OTHER;
    }
}
