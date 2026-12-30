package mod.crend.dynamiccrosshair.component;

import mod.crend.dynamiccrosshair.DynamicCrosshairMod;
import mod.crend.dynamiccrosshair.style.CrosshairStyle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CrosshairComponent {
    public static CrosshairComponent FORCE_CROSSHAIR;

    public static void init() {
        FORCE_CROSSHAIR = new CrosshairComponent(new Crosshair(InteractionType.FORCE_REGULAR_CROSSHAIR));
    }

    static {
        // DynamicCrosshairMod.config is assigned before init() is called from the mod constructor.
    }

    private final Crosshair crosshair;
    private CrosshairStyle primaryStyle;
    private CrosshairStyle secondaryStyle;
    private CrosshairStyle hitModifier;
    private final List<CrosshairStyle> stylesWithBlend = new ArrayList<CrosshairStyle>();
    private final List<CrosshairStyle> stylesWithoutBlend = new ArrayList<CrosshairStyle>();

    private enum Variant {
        NONE, REGULAR, ON_BLOCK, ON_ENTITY, HOLDING_BLOCK, HOLDING_TOOL,
        HOLDING_MELEE_WEAPON, HOLDING_RANGED_WEAPON, HOLDING_THROWABLE,
        HOLDING_USABLE_ITEM, HOLDING_SHIELD, CAN_INTERACT
    }

    private enum Modifier { NONE, CORRECT_TOOL, INCORRECT_TOOL }

    public CrosshairComponent(Crosshair crosshair) {
        this.crosshair = crosshair;
        Variant primary = Variant.REGULAR;
        Variant secondary = Variant.NONE;
        Modifier modifierHit = Modifier.NONE;

        switch (crosshair.primaryInteraction) {
            case TARGET_BLOCK:
                primary = Variant.ON_BLOCK;
                break;
            case TARGET_ENTITY:
                primary = Variant.ON_ENTITY;
                break;
            case MELEE_WEAPON:
                primary = Variant.HOLDING_MELEE_WEAPON;
                break;
            case TOOL:
                primary = Variant.HOLDING_TOOL;
                break;
            case CORRECT_TOOL:
                primary = Variant.HOLDING_TOOL;
                modifierHit = Modifier.CORRECT_TOOL;
                break;
            case INCORRECT_TOOL:
                primary = Variant.HOLDING_TOOL;
                modifierHit = Modifier.INCORRECT_TOOL;
                break;
            default:
                break;
        }

        if (crosshair.primaryInteraction != InteractionType.FORCE_REGULAR_CROSSHAIR) {
            switch (crosshair.secondaryInteraction) {
                case USE_ITEM:
                case EQUIP_ITEM:
                case CONSUME_ITEM:
                case CHARGE_ITEM:
                case USE_ITEM_ON_BLOCK:
                case PLACE_ITEM_ON_BLOCK:
                case FILL_ITEM_FROM_BLOCK:
                case FILL_BLOCK_FROM_ITEM:
                case USE_BLOCK:
                case USE_ITEM_ON_ENTITY:
                case PICK_UP_BLOCK:
                case PICK_UP_ENTITY:
                case PLACE_ITEM_ON_ENTITY:
                case FILL_ITEM_FROM_ENTITY:
                case FILL_ENTITY_FROM_ITEM:
                    secondary = Variant.HOLDING_USABLE_ITEM;
                    break;
                case SPYGLASS:
                    if (DynamicCrosshairMod.config.dynamicCrosshairForceHoldingSpyglass()) {
                        primary = Variant.REGULAR;
                    } else {
                        secondary = Variant.HOLDING_USABLE_ITEM;
                    }
                    break;
                case THROW_ITEM:
                    secondary = Variant.HOLDING_THROWABLE;
                    break;
                case PLACE_BLOCK:
                case PLACE_ENTITY:
                    secondary = Variant.HOLDING_BLOCK;
                    break;
                case INTERACT_WITH_BLOCK:
                case TAKE_ITEM_FROM_BLOCK:
                case MOUNT_BLOCK:
                case INTERACT_WITH_ENTITY:
                case TAKE_ITEM_FROM_ENTITY:
                case MOUNT_ENTITY:
                case PICK_UP_ITEM:
                    secondary = Variant.CAN_INTERACT;
                    break;
                case RANGED_WEAPON_CHARGING:
                    primary = Variant.REGULAR;
                    break;
                case RANGED_WEAPON:
                case RANGED_WEAPON_CHARGED:
                    secondary = Variant.HOLDING_RANGED_WEAPON;
                    break;
                case USABLE_TOOL:
                    primary = Variant.HOLDING_TOOL;
                    secondary = Variant.HOLDING_USABLE_ITEM;
                    break;
                case SHIELD:
                    secondary = Variant.HOLDING_SHIELD;
                    break;
                case FORCE_REGULAR_CROSSHAIR:
                    modifierHit = Modifier.NONE;
                    break;
                default:
                    break;
            }
        }

        primaryStyle = getCrosshairStyle(primary);
        secondaryStyle = getCrosshairStyle(secondary);
        if (DynamicCrosshairMod.config.dynamicCrosshairDisplayCorrectTool()) {
            if (modifierHit == Modifier.CORRECT_TOOL) {
                hitModifier = DynamicCrosshairMod.config.getCrosshairModifierCorrectTool();
            } else if (modifierHit == Modifier.INCORRECT_TOOL) {
                hitModifier = DynamicCrosshairMod.config.getCrosshairModifierIncorrectTool();
            }
        }

        if (primaryStyle != null) {
            if (secondaryStyle != null && !secondaryStyle.coalesce) {
                primaryStyle = null;
            } else if (!primaryStyle.coalesce) {
                secondaryStyle = null;
            }
        }

        if (primaryStyle != null) {
            addStyle(primaryStyle);
        } else if (secondaryStyle == null) {
            CrosshairStyle forceCrosshair = FORCE_CROSSHAIR != null ? FORCE_CROSSHAIR.primaryStyle : DynamicCrosshairMod.config.getCrosshairStyleRegular();
            if (forceCrosshair != null) addStyle(forceCrosshair);
        }
        if (secondaryStyle != null) {
            addStyle(secondaryStyle);
        }
        if (hitModifier != null) {
            addStyle(hitModifier);
        }
    }

    private void addStyle(CrosshairStyle style) {
        if (style.enableBlend) {
            stylesWithBlend.add(style);
        } else {
            stylesWithoutBlend.add(style);
        }
    }

    private CrosshairStyle getCrosshairStyle(Variant variant) {
        switch (variant) {
            case NONE:
                return null;
            case REGULAR:
                return DynamicCrosshairMod.config.getCrosshairStyleRegular();
            case ON_BLOCK:
                return DynamicCrosshairMod.config.getCrosshairStyleOnBlock();
            case ON_ENTITY:
                return DynamicCrosshairMod.config.getCrosshairStyleOnEntity();
            case HOLDING_BLOCK:
                return DynamicCrosshairMod.config.getCrosshairStyleHoldingBlock();
            case HOLDING_TOOL:
                return DynamicCrosshairMod.config.getCrosshairStyleHoldingTool();
            case HOLDING_MELEE_WEAPON:
                return DynamicCrosshairMod.config.getCrosshairStyleHoldingMeleeWeapon();
            case HOLDING_RANGED_WEAPON:
                return DynamicCrosshairMod.config.getCrosshairStyleHoldingRangedWeapon();
            case HOLDING_THROWABLE:
                return DynamicCrosshairMod.config.getCrosshairStyleHoldingThrowable();
            case HOLDING_USABLE_ITEM:
                return DynamicCrosshairMod.config.getCrosshairStyleUsableItem();
            case HOLDING_SHIELD:
                return DynamicCrosshairMod.config.getCrosshairStyleShield();
            case CAN_INTERACT:
                return DynamicCrosshairMod.config.getCrosshairStyleInteractable();
            default:
                return null;
        }
    }

    public Crosshair getCrosshair() {
        return crosshair;
    }

    public List<CrosshairStyle> getStylesWithBlend() {
        return Collections.unmodifiableList(stylesWithBlend);
    }

    public List<CrosshairStyle> getStylesWithoutBlend() {
        return Collections.unmodifiableList(stylesWithoutBlend);
    }
}
