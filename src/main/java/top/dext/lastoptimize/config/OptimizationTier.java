package top.dext.lastoptimize.config;

import java.util.Locale;

public enum OptimizationTier {
    LITE("lite"),
    NORMAL("normal"),
    PERFORMANCE("performance"),
    STRICT("strict");

    private final String id;

    OptimizationTier(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public boolean atLeast(OptimizationTier other) {
        return this.ordinal() >= other.ordinal();
    }

    public static OptimizationTier parse(String raw) {
        String normalized = raw.toLowerCase(Locale.ROOT);
        for (OptimizationTier tier : values()) {
            if (tier.id.equals(normalized)) {
                return tier;
            }
        }
        throw new IllegalArgumentException("Unknown tier: " + raw);
    }
}
