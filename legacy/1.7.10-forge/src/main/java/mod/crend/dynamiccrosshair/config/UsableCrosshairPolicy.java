package mod.crend.dynamiccrosshair.config;

public enum UsableCrosshairPolicy {
    Always,
    IfInteractable,
    Disabled;

    public static UsableCrosshairPolicy fromString(String value, UsableCrosshairPolicy fallback) {
        if (value == null) return fallback;
        for (UsableCrosshairPolicy policy : values()) {
            if (policy.name().equalsIgnoreCase(value.trim())) return policy;
        }
        return fallback;
    }
}
