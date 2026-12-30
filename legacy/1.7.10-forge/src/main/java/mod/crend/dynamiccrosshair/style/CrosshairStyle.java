package mod.crend.dynamiccrosshair.style;

public class CrosshairStyle {
    public final String identifier;
    public final int color;
    public final boolean enableBlend;
    public final boolean coalesce;

    public CrosshairStyle(String identifier, int color, boolean enableBlend, boolean coalesce) {
        this.identifier = identifier;
        this.color = color;
        this.enableBlend = enableBlend;
        this.coalesce = coalesce;
    }

    @Override
    public String toString() {
        return "CrosshairStyle{" + identifier + ", " + Integer.toHexString(color) + ", blend=" + enableBlend + ", coalesce=" + coalesce + '}';
    }
}
