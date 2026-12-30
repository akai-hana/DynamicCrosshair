package mod.crend.dynamiccrosshair.config;

public enum CrosshairPolicy {
    Always,
    IfTargeting,
    Disabled;

    public static CrosshairPolicy fromString(String value, CrosshairPolicy fallback) {
        if (value == null) return fallback;
        for (CrosshairPolicy policy : values()) {
            if (policy.name().equalsIgnoreCase(value.trim())) return policy;
        }
        return fallback;
    }
}
