package mod.crend.dynamiccrosshair.config;

import mod.crend.dynamiccrosshair.style.CrosshairStyle;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ConfigHandler {
    public final Configuration forgeConfig;
    public final Config config = new Config();

    public ConfigHandler(File file) {
        forgeConfig = new Configuration(file);
        // Make the generated file easier to read and edit by hand.
        forgeConfig.getCategory("general").setLanguageKey("dynamiccrosshair.config.general");
        try {
            forgeConfig.load();
        } catch (RuntimeException e) {
            // Keep going with defaults if the user's config file is malformed.
        }
        config.load(forgeConfig);
    }

    public void save() {
        if (forgeConfig.hasChanged()) forgeConfig.save();
    }

    public Config config() {
        return config;
    }

    public boolean isDynamicCrosshair() { return config.dynamicCrosshair; }
    public boolean isDisableDebugCrosshair() { return config.disableDebugCrosshair; }
    public boolean isThirdPersonCrosshair() { return config.thirdPersonCrosshair; }
    public boolean isHideWithScreen() { return config.hideWithScreen; }
    public boolean isHideWithMap() { return config.hideWithMap; }
    public boolean isFixCenteredCrosshair() { return config.fixCenteredCrosshair; }

    public boolean dynamicCrosshairOnBlock() { return config.crosshairConfig.onBlock; }
    public boolean dynamicCrosshairOnInteractableBlock() { return config.crosshairConfig.onInteractableBlock; }
    public boolean dynamicCrosshairOnEntity() { return config.crosshairConfig.onEntity; }
    public CrosshairPolicy dynamicCrosshairHoldingTool() { return config.crosshairConfig.holdingTool; }
    public boolean dynamicCrosshairDisplayCorrectTool() { return config.crosshairConfig.displayCorrectTool; }
    public boolean dynamicCrosshairHoldingMeleeWeapon() { return config.crosshairConfig.holdingMeleeWeapon; }
    public boolean dynamicCrosshairMeleeWeaponOnEntity() { return config.crosshairConfig.meleeWeaponOnEntity; }
    public boolean dynamicCrosshairMeleeWeaponOnBreakableBlock() { return config.crosshairConfig.meleeWeaponOnBreakableBlock; }
    public UsableCrosshairPolicy dynamicCrosshairHoldingRangedWeapon() { return config.crosshairConfig.holdingRangedWeapon; }
    public UsableCrosshairPolicy dynamicCrosshairHoldingThrowable() { return config.crosshairConfig.holdingThrowable; }
    public boolean dynamicCrosshairHoldingShield() { return config.crosshairConfig.holdingShield; }
    public BlockCrosshairPolicy dynamicCrosshairHoldingBlock() { return config.crosshairConfig.holdingBlock; }
    public boolean dynamicCrosshairHoldingBlockInOffhand() { return config.crosshairConfig.holdingBlockInOffhand; }
    public UsableCrosshairPolicy dynamicCrosshairHoldingUsableItem() { return config.crosshairConfig.holdingUsableItem; }
    public boolean dynamicCrosshairForceHoldingSpyglass() { return config.crosshairConfig.forceHoldingSpyglass; }

    public boolean isDynamicCrosshairStyle() { return config.dynamicCrosshairStyle; }

    public CrosshairStyle getDefaultStyle() {
        return new CrosshairStyle(
                "crosshair",
                config.color.overrideColor ? config.color.customColor : 0xFFFFFFFF,
                config.color.enableBlend,
                true
        );
    }

    private CrosshairStyle configToCrosshairStyle(Config.CrosshairStyleSettings cfg) {
        return new CrosshairStyle(
                cfg.style,
                cfg.overrideColor ? cfg.customColor : getDefaultStyle().color,
                cfg.enableBlend,
                cfg.coalesce
        );
    }

    public CrosshairStyle getCrosshairStyleRegular() { return configToCrosshairStyle(config.crosshairStyle.regular); }
    public CrosshairStyle getCrosshairStyleOnBlock() { return configToCrosshairStyle(config.crosshairStyle.onBlock); }
    public CrosshairStyle getCrosshairStyleOnEntity() { return configToCrosshairStyle(config.crosshairStyle.onEntity); }
    public CrosshairStyle getCrosshairStyleHoldingTool() { return configToCrosshairStyle(config.crosshairStyle.holdingTool); }
    public CrosshairStyle getCrosshairStyleHoldingMeleeWeapon() { return configToCrosshairStyle(config.crosshairStyle.holdingMeleeWeapon); }
    public CrosshairStyle getCrosshairStyleHoldingRangedWeapon() { return configToCrosshairStyle(config.crosshairStyle.holdingRangedWeapon); }
    public CrosshairStyle getCrosshairStyleHoldingThrowable() { return configToCrosshairStyle(config.crosshairStyle.holdingThrowable); }
    public CrosshairStyle getCrosshairStyleHoldingBlock() { return configToCrosshairStyle(config.crosshairStyle.holdingBlock); }
    public CrosshairStyle getCrosshairStyleInteractable() { return configToCrosshairStyle(config.crosshairStyle.interact); }
    public CrosshairStyle getCrosshairStyleUsableItem() { return configToCrosshairStyle(config.crosshairStyle.useItem); }
    public CrosshairStyle getCrosshairStyleShield() { return configToCrosshairStyle(config.crosshairStyle.shield); }
    public CrosshairStyle getCrosshairModifierCorrectTool() { return configToCrosshairStyle(config.crosshairModifiers.modCorrectTool); }
    public CrosshairStyle getCrosshairModifierIncorrectTool() { return configToCrosshairStyle(config.crosshairModifiers.modIncorrectTool); }

    public boolean isTweaksEnabled() {
        return config.enableTweaks;
    }

    private static List<String> normalize(List<String> values) {
        if (values == null || values.isEmpty()) return Collections.emptyList();
        List<String> result = new ArrayList<String>();
        for (String value : values) {
            if (value == null) continue;
            for (String part : value.split(",")) {
                String entry = part.trim();
                if (!entry.isEmpty()) result.add(entry.toLowerCase());
            }
        }
        return result;
    }

    public List<String> getAdditionalTools() {
        return isTweaksEnabled() ? normalize(config.additionalTools) : Collections.<String>emptyList();
    }
    public List<String> getAdditionalMeleeWeapons() {
        return isTweaksEnabled() ? normalize(config.additionalMeleeWeapons) : Collections.<String>emptyList();
    }
    public List<String> getAdditionalRangedWeapons() {
        return isTweaksEnabled() ? normalize(config.additionalRangedWeapons) : Collections.<String>emptyList();
    }
    public List<String> getAdditionalThrowables() {
        return isTweaksEnabled() ? normalize(config.additionalThrowables) : Collections.<String>emptyList();
    }
    public List<String> getAdditionalUsableItems() {
        return isTweaksEnabled() ? normalize(config.additionalUsableItems) : Collections.<String>emptyList();
    }
    public List<String> getAdditionalInteractableBlocks() {
        return isTweaksEnabled() ? normalize(config.additionalInteractableBlocks) : Collections.<String>emptyList();
    }
}
