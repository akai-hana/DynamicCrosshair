package mod.crend.dynamiccrosshair.config;

import net.minecraftforge.common.config.Configuration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Configuration for the 1.7.10 Forge backport. Keys and defaults intentionally follow the modern mod's
 * configuration as closely as Forge 1.7.10's flat Configuration format allows.
 */
public class Config {
    public boolean dynamicCrosshair = true;
    public boolean disableDebugCrosshair = false;
    public boolean thirdPersonCrosshair = false;
    public boolean hideWithScreen = true;
    public boolean hideWithMap = true;
    public boolean fixCenteredCrosshair = false;

    public CrosshairConfig crosshairConfig = new CrosshairConfig();

    public static class CrosshairConfig {
        public boolean onBlock = true;
        public boolean onInteractableBlock = true;
        public boolean onEntity = true;
        public CrosshairPolicy holdingTool = CrosshairPolicy.Always;
        public boolean displayCorrectTool = true;
        public boolean holdingMeleeWeapon = true;
        public boolean meleeWeaponOnEntity = false;
        public boolean meleeWeaponOnBreakableBlock = false;
        public UsableCrosshairPolicy holdingRangedWeapon = UsableCrosshairPolicy.Always;
        public UsableCrosshairPolicy holdingThrowable = UsableCrosshairPolicy.IfInteractable;
        public boolean holdingShield = true;
        public BlockCrosshairPolicy holdingBlock = BlockCrosshairPolicy.IfInteractable;
        public boolean holdingBlockInOffhand = true;
        public UsableCrosshairPolicy holdingUsableItem = UsableCrosshairPolicy.IfInteractable;
        public boolean forceHoldingSpyglass = false;
    }

    public static class CrosshairColorSettings {
        public boolean overrideColor = false;
        public int customColor = 0xFFAABBCC;
        public boolean enableBlend = true;
    }

    public static class CrosshairStyleSettings {
        public String style = "crosshair";
        public boolean overrideColor = false;
        public int customColor = 0xFFAABBCC;
        public boolean enableBlend = true;
        public boolean coalesce = true;
    }

    public static class CrosshairStyles {
        public CrosshairStyleSettings regular = new CrosshairStyleSettings();
        public CrosshairStyleSettings onBlock = new CrosshairStyleSettings();
        public CrosshairStyleSettings onEntity = new CrosshairStyleSettings();
        public CrosshairStyleSettings holdingTool = new CrosshairStyleSettings();
        public CrosshairStyleSettings holdingMeleeWeapon = new CrosshairStyleSettings();
        public CrosshairStyleSettings holdingRangedWeapon = new CrosshairStyleSettings();
        public CrosshairStyleSettings holdingThrowable = new CrosshairStyleSettings();
        public CrosshairStyleSettings holdingBlock = new CrosshairStyleSettings();
        public CrosshairStyleSettings interact = new CrosshairStyleSettings();
        public CrosshairStyleSettings useItem = new CrosshairStyleSettings();
        public CrosshairStyleSettings shield = new CrosshairStyleSettings();

        public CrosshairStyles() {
            regular.style = "cross-open";
            onBlock.style = "cross-open";
            onEntity.style = "cross-open-diagonal";
            holdingTool.style = "square";
            holdingMeleeWeapon.style = "cross-open";
            holdingRangedWeapon.style = "cross-open-diagonal";
            holdingThrowable.style = "circle-large";
            holdingBlock.style = "diamond";
            interact.style = "brackets";
            useItem.style = "brackets-round";
            shield.style = "brackets-bottom";
            holdingRangedWeapon.coalesce = false;
            holdingBlock.coalesce = false;
        }
    }

    public static class CrosshairModifiers {
        public CrosshairStyleSettings modCorrectTool = new CrosshairStyleSettings();
        public CrosshairStyleSettings modIncorrectTool = new CrosshairStyleSettings();

        public CrosshairModifiers() {
            modCorrectTool.style = "dot";
            modCorrectTool.overrideColor = true;
            modCorrectTool.customColor = 0xFF00FF00;
            modCorrectTool.enableBlend = false;
            modIncorrectTool.style = "cross-diagonal-small";
            modIncorrectTool.overrideColor = true;
            modIncorrectTool.customColor = 0xFFFF0000;
            modIncorrectTool.enableBlend = false;
        }
    }

    public CrosshairColorSettings color = new CrosshairColorSettings();
    public boolean dynamicCrosshairStyle = true;
    public CrosshairStyles crosshairStyle = new CrosshairStyles();
    public CrosshairModifiers crosshairModifiers = new CrosshairModifiers();

    public boolean enableTweaks = true;
    public List<String> additionalTools = new ArrayList<String>();
    public List<String> additionalMeleeWeapons = new ArrayList<String>();
    public List<String> additionalRangedWeapons = new ArrayList<String>();
    public List<String> additionalThrowables = new ArrayList<String>();
    public List<String> additionalUsableItems = new ArrayList<String>();
    public List<String> additionalInteractableBlocks = new ArrayList<String>();

    public void load(Configuration cfg) {
        dynamicCrosshair = cfg.getBoolean("dynamicCrosshair", "general", dynamicCrosshair, "Only show the crosshair when there is an interaction available");
        disableDebugCrosshair = cfg.getBoolean("disableDebugCrosshair", "general", disableDebugCrosshair, "Replace the debug crosshair with the dynamic crosshair while the F3 debug screen is open");
        thirdPersonCrosshair = cfg.getBoolean("thirdPersonCrosshair", "general", thirdPersonCrosshair, "Also render the dynamic crosshair in third person");
        hideWithScreen = cfg.getBoolean("hideWithScreen", "general", hideWithScreen, "Hide the crosshair while any GUI screen is open");
        hideWithMap = cfg.getBoolean("hideWithMap", "general", hideWithMap, "Hide the crosshair while holding a filled map");
        fixCenteredCrosshair = cfg.getBoolean("fixCenteredCrosshair", "general", fixCenteredCrosshair, "Center the 15x15 crosshair on the exact screen center");

        crosshairConfig.onBlock = cfg.getBoolean("onBlock", "crosshair", crosshairConfig.onBlock, "Show a crosshair when targeting a block");
        crosshairConfig.onInteractableBlock = cfg.getBoolean("onInteractableBlock", "crosshair", crosshairConfig.onInteractableBlock, "Show block interaction hints");
        crosshairConfig.onEntity = cfg.getBoolean("onEntity", "crosshair", crosshairConfig.onEntity, "Show a crosshair when targeting an entity");
        crosshairConfig.holdingTool = CrosshairPolicy.fromString(
                cfg.getString("holdingTool", "crosshair", crosshairConfig.holdingTool.name(), "Always, IfTargeting, or Disabled"),
                crosshairConfig.holdingTool);
        crosshairConfig.displayCorrectTool = cfg.getBoolean("displayCorrectTool", "crosshair", crosshairConfig.displayCorrectTool, "Show correct/incorrect tool indicator");
        crosshairConfig.holdingMeleeWeapon = cfg.getBoolean("holdingMeleeWeapon", "crosshair", crosshairConfig.holdingMeleeWeapon, "Show a crosshair while holding a melee weapon");
        crosshairConfig.meleeWeaponOnEntity = cfg.getBoolean("meleeWeaponOnEntity", "crosshair", crosshairConfig.meleeWeaponOnEntity, "Use the melee weapon crosshair while targeting entities");
        crosshairConfig.meleeWeaponOnBreakableBlock = cfg.getBoolean("meleeWeaponOnBreakableBlock", "crosshair", crosshairConfig.meleeWeaponOnBreakableBlock, "Use the melee weapon crosshair on zero-hardness blocks");
        crosshairConfig.holdingRangedWeapon = UsableCrosshairPolicy.fromString(
                cfg.getString("holdingRangedWeapon", "crosshair", crosshairConfig.holdingRangedWeapon.name(), "Always, IfInteractable, or Disabled"),
                crosshairConfig.holdingRangedWeapon);
        crosshairConfig.holdingThrowable = UsableCrosshairPolicy.fromString(
                cfg.getString("holdingThrowable", "crosshair", crosshairConfig.holdingThrowable.name(), "Always, IfInteractable, or Disabled"),
                crosshairConfig.holdingThrowable);
        crosshairConfig.holdingShield = cfg.getBoolean("holdingShield", "crosshair", crosshairConfig.holdingShield, "Show a crosshair while holding a shield");
        crosshairConfig.holdingBlock = BlockCrosshairPolicy.fromString(
                cfg.getString("holdingBlock", "crosshair", crosshairConfig.holdingBlock.name(), "Always, IfTargeting, IfInteractable, or Disabled"),
                crosshairConfig.holdingBlock);
        crosshairConfig.holdingBlockInOffhand = cfg.getBoolean("holdingBlockInOffhand", "crosshair", crosshairConfig.holdingBlockInOffhand, "Show block placement crosshair for an offhand block (unused in 1.7.10)");
        crosshairConfig.holdingUsableItem = UsableCrosshairPolicy.fromString(
                cfg.getString("holdingUsableItem", "crosshair", crosshairConfig.holdingUsableItem.name(), "Always, IfInteractable, or Disabled"),
                crosshairConfig.holdingUsableItem);
        crosshairConfig.forceHoldingSpyglass = cfg.getBoolean("forceHoldingSpyglass", "crosshair", crosshairConfig.forceHoldingSpyglass, "Show the regular crosshair while holding a spyglass (unused in 1.7.10)");

        color.overrideColor = cfg.getBoolean("overrideColor", "color", color.overrideColor, "Override the default crosshair color");
        color.customColor = parseColor(cfg.getString("customColor", "color", formatColor(color.customColor), "ARGB hex color"), color.customColor);
        color.enableBlend = cfg.getBoolean("enableBlend", "color", color.enableBlend, "Use the inverting Minecraft crosshair blend mode");
        dynamicCrosshairStyle = cfg.getBoolean("dynamicCrosshairStyle", "style", dynamicCrosshairStyle, "Use the dynamic crosshair styles; false uses the vanilla crosshair texture tinted with the configured color");

        loadStyle(cfg, "regular", crosshairStyle.regular);
        loadStyle(cfg, "onBlock", crosshairStyle.onBlock);
        loadStyle(cfg, "onEntity", crosshairStyle.onEntity);
        loadStyle(cfg, "holdingTool", crosshairStyle.holdingTool);
        loadStyle(cfg, "holdingMeleeWeapon", crosshairStyle.holdingMeleeWeapon);
        loadStyle(cfg, "holdingRangedWeapon", crosshairStyle.holdingRangedWeapon);
        loadStyle(cfg, "holdingThrowable", crosshairStyle.holdingThrowable);
        loadStyle(cfg, "holdingBlock", crosshairStyle.holdingBlock);
        loadStyle(cfg, "interact", crosshairStyle.interact);
        loadStyle(cfg, "useItem", crosshairStyle.useItem);
        loadStyle(cfg, "shield", crosshairStyle.shield);

        loadStyle(cfg, "modCorrectTool", crosshairModifiers.modCorrectTool);
        loadStyle(cfg, "modIncorrectTool", crosshairModifiers.modIncorrectTool);

        enableTweaks = cfg.getBoolean("enableTweaks", "tweaks", enableTweaks, "Enable custom item and block lists");
        additionalTools = readList(cfg, "additionalTools", additionalTools);
        additionalMeleeWeapons = readList(cfg, "additionalMeleeWeapons", additionalMeleeWeapons);
        additionalRangedWeapons = readList(cfg, "additionalRangedWeapons", additionalRangedWeapons);
        additionalThrowables = readList(cfg, "additionalThrowables", additionalThrowables);
        additionalUsableItems = readList(cfg, "additionalUsableItems", additionalUsableItems);
        additionalInteractableBlocks = readList(cfg, "additionalInteractableBlocks", additionalInteractableBlocks);

        if (cfg.hasChanged()) cfg.save();
    }

    private static void loadStyle(Configuration cfg, String prefix, CrosshairStyleSettings style) {
        String category = "style." + prefix;
        style.style = cfg.getString("style", category, style.style, "Built-in style name or custom-<name>");
        style.overrideColor = cfg.getBoolean("overrideColor", category, style.overrideColor, "Use a custom color for this style");
        style.customColor = parseColor(cfg.getString("customColor", category, formatColor(style.customColor), "ARGB hex color"), style.customColor);
        style.enableBlend = cfg.getBoolean("enableBlend", category, style.enableBlend, "Use the inverting blend mode");
        style.coalesce = cfg.getBoolean("coalesce", category, style.coalesce, "Allow this style to be combined with another style");
    }

    private static List<String> readList(Configuration cfg, String name, List<String> defaults) {
        String[] values = cfg.getStringList(name, "tweaks", defaults.toArray(new String[defaults.size()]), "Comma-separated or one entry per line; use registry names like minecraft:stick");
        return new ArrayList<String>(Arrays.asList(values));
    }

    public static int parseColor(String value, int fallback) {
        if (value == null) return fallback;
        try {
            String s = value.trim();
            if (s.startsWith("#")) s = s.substring(1);
            if (s.startsWith("0x") || s.startsWith("0X")) s = s.substring(2);
            return (int) Long.parseLong(s, 16);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static String formatColor(int color) {
        return String.format("%08X", color);
    }
}
