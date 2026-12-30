package mod.crend.dynamiccrosshair.config;

public enum BlockCrosshairPolicy {
    Always,
    IfTargeting,
    IfInteractable,
    Disabled;

    public static BlockCrosshairPolicy fromString(String value, BlockCrosshairPolicy fallback) {
        if (value == null) return fallback;
        for (BlockCrosshairPolicy policy : values()) {
            if (policy.name().equalsIgnoreCase(value.trim())) return policy;
        }
        return fallback;
    }
}
