package domain;

/**
 * @file ClusterStratType.java
 * @class ClusterStratType
 * @brief Enumeration of available centroid initialization strategies with factory method.
 * @author Victor Ariño
 */
public enum ClusterStratType {
    /**
     * @brief Random initialization strategy.
     */
    RANDOM(0),
    
    /**
     * @brief K-means++ initialization strategy (intelligent spread).
     */
    PLUS_PLUS(1);

    /** 
     * @brief Integer value representing the strategy type. 
     */
    private final int value;

    /**
     * @brief Private constructor for enum constants.
     * @param value Integer code associated with this strategy type.
     */
    ClusterStratType(int value) {
        this.value = value;
    }

    /**
     * @brief Get the integer value of this strategy type.
     * @return Integer representation of the strategy (0 for RANDOM, 1 for PLUS_PLUS).
     */
    public int getValue() {
        return value;
    }

    /**
     * @brief Convert an integer to the corresponding strategy type.
     * @param value Integer representation (0 = RANDOM, 1 = PLUS_PLUS).
     * @return Corresponding ClusterStratType.
     * @throws IllegalArgumentException if value is not recognized.
     */
    public static ClusterStratType fromInt(int value) {
        for (ClusterStratType type : values()) {
            if (type.value == value) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown strategy type: " + value);
    }

    /**
     * @brief Create a ClusterStrat instance from this enum value.
     * @return Instance of the corresponding strategy.
     */
    public ClusterStrat createStrategy() {
        switch (this) {
            case RANDOM:
                return new StratRandom();
            case PLUS_PLUS:
                return new StratPP();
            default:
                throw new IllegalArgumentException("Unsupported strategy: " + this);
        }
    }

    /**
     * @brief Create a ClusterStrat instance from an integer code.
     * @param strategyType 0 for RANDOM, 1 for PLUS_PLUS.
     * @return Instance of the corresponding strategy.
     * @throws IllegalArgumentException if strategyType is invalid.
     */
    public static ClusterStrat createStrategy(int strategyType) {
        return fromInt(strategyType).createStrategy();
    }
}