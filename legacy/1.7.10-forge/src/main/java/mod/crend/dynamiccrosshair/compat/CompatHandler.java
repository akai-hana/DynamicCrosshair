package mod.crend.dynamiccrosshair.compat;

import mod.crend.dynamiccrosshair.component.InteractionType;
import mod.crend.dynamiccrosshair.impl.CrosshairContext;

/**
 * Extension point for add-on mods that know how to classify their blocks, entities and items.
 * Returning {@link InteractionType#EMPTY} (or {@code false}) means "not handled" and lets the
 * vanilla logic continue.
 */
public interface CompatHandler {
    default boolean isAlwaysInteractableBlock(CrosshairContext context) {
        return false;
    }

    default InteractionType computeBlockInteraction(CrosshairContext context) {
        return InteractionType.EMPTY;
    }

    default InteractionType computeEntityInteraction(CrosshairContext context) {
        return InteractionType.EMPTY;
    }

    default InteractionType computeItemInteraction(CrosshairContext context) {
        return InteractionType.EMPTY;
    }
}
