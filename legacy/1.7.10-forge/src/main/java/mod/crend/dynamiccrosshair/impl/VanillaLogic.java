package mod.crend.dynamiccrosshair.impl;

import mod.crend.dynamiccrosshair.DynamicCrosshairMod;
import mod.crend.dynamiccrosshair.compat.Compatibility;
import mod.crend.dynamiccrosshair.component.Crosshair;
import mod.crend.dynamiccrosshair.component.InteractionType;
import mod.crend.dynamiccrosshair.config.BlockCrosshairPolicy;
import mod.crend.dynamiccrosshair.config.CrosshairPolicy;
import mod.crend.dynamiccrosshair.config.UsableCrosshairPolicy;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockBeacon;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockCake;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockCocoa;
import net.minecraft.block.BlockCommandBlock;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockDaylightDetector;
import net.minecraft.block.BlockDeadBush;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockDropper;
import net.minecraft.block.BlockEnchantmentTable;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockEnderChest;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockFlower;
import net.minecraft.block.BlockFlowerPot;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockMushroom;
import net.minecraft.block.BlockNetherWart;
import net.minecraft.block.BlockNote;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneOre;
import net.minecraft.block.BlockSapling;
import net.minecraft.block.BlockSign;
import net.minecraft.block.BlockStem;
import net.minecraft.block.BlockTallGrass;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockVine;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBoat;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemEgg;
import net.minecraft.item.ItemEnderEye;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemExpBottle;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemGlassBottle;
import net.minecraft.item.ItemHangingEntity;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemLilyPad;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemMonsterPlacer;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemRedstone;
import net.minecraft.item.ItemReed;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemSign;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.MovingObjectPosition;

/**
 * Vanilla Minecraft 1.7.10 interaction classification, mirroring the behaviour of the modern mod for
 * the subset of content that exists in 1.7.10.
 */
public class VanillaLogic {

    // ----- helpers -------------------------------------------------------------------------------

    private static boolean isItem(ItemStack stack, String id) {
        return stack != null && CrosshairContext.itemId(stack).equals(id);
    }

    private static boolean isBlock(Block block, String id) {
        return CrosshairContext.blockId(block).equals(id);
    }

    private static boolean isIdPart(ItemStack stack, String... parts) {
        if (stack == null) return false;
        String id = CrosshairContext.itemId(stack);
        for (String part : parts) {
            if (id.equals(part) || id.endsWith(":" + part)) return true;
        }
        return false;
    }

    private static boolean isLiquidBlock(Block block, int meta) {
        if (block == null) return false;
        String id = CrosshairContext.blockId(block);
        return meta == 0 && (id.equals("minecraft:water") || id.equals("minecraft:flowing_water")
                || id.equals("minecraft:lava") || id.equals("minecraft:flowing_lava"));
    }

    private static boolean isWaterSource(Block block, int meta) {
        String id = CrosshairContext.blockId(block);
        return meta == 0 && (id.equals("minecraft:water") || id.equals("minecraft:flowing_water"));
    }

    private static boolean isRail(Block block) {
        return CrosshairContext.blockId(block).contains("rail");
    }

    private static boolean isShearableBlock(Block block) {
        return block instanceof BlockLeaves || block instanceof BlockVine || block instanceof BlockTallGrass
                || block instanceof BlockDeadBush;
    }

    private static boolean isFertilizable(Block block, int meta) {
        if (block instanceof BlockSapling) return meta < 15;
        if (block instanceof BlockCrops) return meta < 7;
        if (block instanceof BlockStem) return meta < 7;
        if (block instanceof BlockNetherWart) return meta < 3;
        if (block instanceof BlockCocoa) return meta < 8;
        return false;
    }

    private static boolean isPottable(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) return false;
        Block block = Block.getBlockFromItem(stack.getItem());
        if (block == null) return false;
        return block instanceof BlockFlower || block instanceof BlockSapling || block instanceof BlockMushroom
                || block instanceof BlockCactus || block instanceof BlockDeadBush;
    }

    private static boolean isLeatherArmor(ItemStack stack) {
        if (stack == null) return false;
        if (!(stack.getItem() instanceof ItemArmor)) return false;
        String id = CrosshairContext.itemId(stack);
        return id.contains("leather_");
    }

    private static boolean isWoolBlockItem(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) return false;
        return isBlock(Block.getBlockFromItem(stack.getItem()), "minecraft:wool");
    }

    private static boolean isHorseArmorItem(ItemStack stack) {
        return isIdPart(stack, "iron_horse_armor", "golden_horse_armor", "diamond_horse_armor");
    }

    // ----- block interactions --------------------------------------------------------------------

    public static boolean isAlwaysInteractableBlock(CrosshairContext ctx) {
        Block block = ctx.block;
        if (block == null) return false;
        if (block instanceof BlockChest || block instanceof BlockFurnace || block instanceof BlockWorkbench
                || block instanceof BlockEnchantmentTable || block instanceof BlockAnvil || block instanceof BlockBeacon
                || block instanceof BlockBrewingStand || block instanceof BlockDispenser || block instanceof BlockDropper
                || block instanceof BlockHopper || block instanceof BlockButton || block instanceof BlockLever
                || block instanceof BlockBasePressurePlate || block instanceof BlockFenceGate || block instanceof BlockNote
                || block instanceof BlockDaylightDetector || block instanceof BlockCommandBlock
                || block instanceof BlockEnderChest || block instanceof BlockBed || block instanceof BlockRedstoneDiode
                || block instanceof BlockSign) {
            return true;
        }
        if (block instanceof BlockDoor) {
            return isBlock(block, "minecraft:wooden_door");
        }
        if (block instanceof BlockTrapDoor) return true;
        if (block instanceof BlockRedstoneOre) return true;
        if (Compatibility.isAlwaysInteractableBlock(ctx)) return true;
        return isAdditionalInteractableBlock(block);
    }

    private static boolean isAdditionalInteractableBlock(Block block) {
        String id = CrosshairContext.blockId(block).toLowerCase();
        for (String entry : DynamicCrosshairMod.config.getAdditionalInteractableBlocks()) {
            if (entry.equals(id)) return true;
        }
        return false;
    }

    public static InteractionType computeBlockInteraction(CrosshairContext ctx) {
        if (!ctx.withBlock) return InteractionType.EMPTY;
        Block block = ctx.block;
        int meta = ctx.metadata;
        ItemStack stack = ctx.stack;
        if (block == null) return InteractionType.EMPTY;

        InteractionType compat = Compatibility.computeBlockInteraction(ctx);
        if (compat != null && compat != InteractionType.EMPTY) return compat;

        if (block instanceof BlockCake) {
            if (meta < 6 && ctx.player.canEat(false)) return InteractionType.USE_BLOCK;
            return InteractionType.NO_ACTION;
        }
        if (block instanceof BlockFence) {
            if (isItem(stack, "minecraft:lead")) return InteractionType.USE_ITEM_ON_BLOCK;
            return InteractionType.EMPTY;
        }
        if (block instanceof BlockFlowerPot) {
            if (meta == 0) {
                if (isPottable(stack)) return InteractionType.PLACE_ITEM_ON_BLOCK;
                return InteractionType.EMPTY;
            }
            if (!isPottable(stack)) return InteractionType.TAKE_ITEM_FROM_BLOCK;
            return InteractionType.EMPTY;
        }
        if (block instanceof BlockEndPortalFrame) {
            if ((meta & 4) == 0 && isItem(stack, "minecraft:ender_eye")) return InteractionType.PLACE_ITEM_ON_BLOCK;
            return InteractionType.EMPTY;
        }
        if (block instanceof BlockJukebox) {
            if (meta > 0) return InteractionType.TAKE_ITEM_FROM_BLOCK;
            if (stack != null && stack.getItem() instanceof ItemRecord) return InteractionType.PLACE_ITEM_ON_BLOCK;
            return InteractionType.EMPTY;
        }
        if (block instanceof BlockCauldron) {
            if (meta > 0) {
                if (isItem(stack, "minecraft:glass_bottle")
                        || (stack != null && stack.getItem() instanceof ItemPotion && stack.getItemDamage() == 0)
                        || isItem(stack, "minecraft:bucket")) {
                    return InteractionType.FILL_ITEM_FROM_BLOCK;
                }
                if (isLeatherArmor(stack) || isWoolBlockItem(stack)) return InteractionType.USE_ITEM_ON_BLOCK;
                return InteractionType.NO_ACTION;
            }
            // Empty cauldron: buckets fill it; leave that to the bucket item logic.
            if (stack != null && stack.getItem() instanceof ItemBucket) return InteractionType.NO_ACTION;
            return InteractionType.EMPTY;
        }

        if (isAlwaysInteractableBlock(ctx)) return InteractionType.INTERACT_WITH_BLOCK;
        return InteractionType.EMPTY;
    }

    // ----- entity interactions -------------------------------------------------------------------

    public static InteractionType computeEntityInteraction(CrosshairContext ctx) {
        if (!ctx.withEntity) return InteractionType.EMPTY;
        Entity entity = ctx.entity;
        ItemStack stack = ctx.stack;
        EntityPlayer player = ctx.player;

        InteractionType compat = Compatibility.computeEntityInteraction(ctx);
        if (compat != null && compat != InteractionType.EMPTY) return compat;

        if (entity instanceof EntityItemFrame) {
            EntityItemFrame frame = (EntityItemFrame) entity;
            ItemStack displayed = frame.getDisplayedItem();
            if (displayed == null) {
                if (stack != null) return InteractionType.PLACE_ITEM_ON_ENTITY;
                return InteractionType.NO_ACTION;
            }
            return InteractionType.TAKE_ITEM_FROM_ENTITY;
        }
        if (entity instanceof EntityLeashKnot) return InteractionType.INTERACT_WITH_ENTITY;

        if (entity instanceof EntityBoat) {
            if (!player.isSneaking()) return InteractionType.MOUNT_ENTITY;
            return InteractionType.NO_ACTION;
        }
        if (entity instanceof EntityMinecart) {
            return computeMinecartInteraction(ctx, (EntityMinecart) entity, stack);
        }

        if (entity instanceof EntityHorse) {
            return computeHorseInteraction(ctx, (EntityHorse) entity, stack);
        }

        if (entity instanceof EntityWolf) {
            EntityWolf wolf = (EntityWolf) entity;
            if (wolf.isTamed()) {
                if (stack != null && stack.getItem() instanceof ItemDye) {
                    int color = stack.getItemDamage() & 15;
                    int collar = wolf.getCollarColor();
                    if (collar != color) return InteractionType.USE_ITEM_ON_ENTITY;
                }
                if (stack != null && isWolfFood(stack)) return InteractionType.USE_ITEM_ON_ENTITY;
                if (stack != null && wolf.isBreedingItem(stack)) return InteractionType.USE_ITEM_ON_ENTITY;
                return InteractionType.INTERACT_WITH_ENTITY;
            }
            if (isItem(stack, "minecraft:bone") && !wolf.isAngry()) return InteractionType.USE_ITEM_ON_ENTITY;
            return InteractionType.NO_ACTION;
        }

        if (entity instanceof EntityOcelot) {
            EntityOcelot ocelot = (EntityOcelot) entity;
            if (ocelot.isTamed()) {
                if (stack != null && stack.getItem() instanceof ItemDye) {
                    return InteractionType.USE_ITEM_ON_ENTITY;
                }
                if (stack != null && ocelot.isBreedingItem(stack)) return InteractionType.USE_ITEM_ON_ENTITY;
                return InteractionType.INTERACT_WITH_ENTITY;
            }
            if (stack != null && CrosshairContext.itemId(stack).equals("minecraft:fish") && stack.getItemDamage() < 4) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
            return InteractionType.NO_ACTION;
        }

        if (entity instanceof EntitySheep) {
            EntitySheep sheep = (EntitySheep) entity;
            if (stack != null && stack.getItem() instanceof ItemShears && !sheep.isChild()) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
            if (stack != null && stack.getItem() instanceof ItemDye && !sheep.isChild()) {
                if ((stack.getItemDamage() & 15) != sheep.getFleeceColor()) {
                    return InteractionType.USE_ITEM_ON_ENTITY;
                }
            }
        }

        if (entity instanceof EntityMooshroom) {
            if (stack != null && stack.getItem() instanceof ItemShears && !((EntityMooshroom) entity).isChild()) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
        }

        if (entity instanceof EntityCow) {
            EntityCow cow = (EntityCow) entity;
            if (stack != null && isItem(stack, "minecraft:bucket") && !cow.isChild()) {
                return InteractionType.FILL_ITEM_FROM_ENTITY;
            }
            if (entity instanceof EntityMooshroom && stack != null && isItem(stack, "minecraft:bowl") && !cow.isChild()) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
        }

        if (entity instanceof EntityAnimal) {
            EntityAnimal animal = (EntityAnimal) entity;
            if (stack != null && !animal.isChild() && animal.isBreedingItem(stack)) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
        }

        if (entity instanceof EntityVillager) {
            return InteractionType.INTERACT_WITH_ENTITY;
        }
        if (entity instanceof EntityIronGolem) {
            if (isItem(stack, "minecraft:iron_ingot") && ((EntityIronGolem) entity).getHealth() < ((EntityIronGolem) entity).getMaxHealth()) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
        }
        if (entity instanceof EntityCreeper) {
            if (isItem(stack, "minecraft:flint_and_steel")) return InteractionType.USE_ITEM_ON_ENTITY;
        }
        if (entity instanceof EntityZombie) {
            EntityZombie zombie = (EntityZombie) entity;
            if (zombie.isVillager()) {
                if (isItem(stack, "minecraft:golden_apple")) return InteractionType.USE_ITEM_ON_ENTITY;
                if (stack != null && stack.getItem() instanceof ItemPotion) return InteractionType.USE_ITEM_ON_ENTITY;
            }
        }

        // Generic mob interactions: name tags and leads.
        if (entity instanceof EntityLivingBase && !(entity instanceof EntityPlayer)) {
            if (isItem(stack, "minecraft:name_tag") && stack.hasDisplayName()) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
            if (isItem(stack, "minecraft:lead")) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
        }

        return InteractionType.EMPTY;
    }

    private static boolean isWolfFood(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemFood
                && ((ItemFood) stack.getItem()).isWolfsFavoriteMeat();
    }

    private static InteractionType computeMinecartInteraction(CrosshairContext ctx, EntityMinecart minecart, ItemStack stack) {
        String name = minecart.getClass().getSimpleName();
        if (name.contains("Furnace")) {
            if (stack != null && TileEntityFurnace.isItemFuel(stack)) {
                return InteractionType.USE_ITEM_ON_ENTITY;
            }
            if (!ctx.player.isSneaking() && minecart.riddenByEntity == null) return InteractionType.MOUNT_ENTITY;
            return InteractionType.EMPTY;
        }
        if (name.contains("TNT")) {
            if (isItem(stack, "minecraft:flint_and_steel")) return InteractionType.USE_ITEM_ON_ENTITY;
            if (!ctx.player.isSneaking() && minecart.riddenByEntity == null) return InteractionType.MOUNT_ENTITY;
            return InteractionType.EMPTY;
        }
        if (name.contains("Chest") || name.contains("Hopper") || name.contains("Spawner")) {
            return InteractionType.INTERACT_WITH_ENTITY;
        }
        if (!ctx.player.isSneaking() && minecart.riddenByEntity == null) return InteractionType.MOUNT_ENTITY;
        return InteractionType.EMPTY;
    }

    private static InteractionType computeHorseInteraction(CrosshairContext ctx, EntityHorse horse, ItemStack stack) {
        if (horse.getHorseType() >= 3) return InteractionType.EMPTY; // zombie / skeleton horses

        if (horse.isChild()) {
            if (stack != null && horse.isBreedingItem(stack)) return InteractionType.USE_ITEM_ON_ENTITY;
            return InteractionType.EMPTY;
        }
        if (horse.isTame()) {
            if (horse.riddenByEntity != null) return InteractionType.EMPTY;
            if (ctx.player.isSneaking()) return InteractionType.INTERACT_WITH_ENTITY;
            if (isItem(stack, "minecraft:saddle") && !horse.isHorseSaddled()) {
                return InteractionType.PLACE_ITEM_ON_ENTITY;
            }
            if (isHorseArmorItem(stack) && horse.func_110241_cb() == 0) {
                return InteractionType.PLACE_ITEM_ON_ENTITY;
            }
            return InteractionType.MOUNT_ENTITY;
        }
        if (stack != null && (isItem(stack, "minecraft:apple") || isItem(stack, "minecraft:wheat")
                || isItem(stack, "minecraft:sugar") || isItem(stack, "minecraft:hay_block")
                || isItem(stack, "minecraft:golden_apple") || isItem(stack, "minecraft:golden_carrot"))) {
            return InteractionType.USE_ITEM_ON_ENTITY;
        }
        return InteractionType.INTERACT_WITH_ENTITY;
    }

    // ----- item interactions ---------------------------------------------------------------------

    private static boolean isSplashPotion(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemPotion && (stack.getItemDamage() & 16384) != 0;
    }

    private static boolean isThrowableItem(ItemStack stack) {
        if (stack == null) return false;
        if (stack.getItem() instanceof ItemSnowball || stack.getItem() instanceof ItemEgg
                || stack.getItem() instanceof ItemEnderPearl || stack.getItem() instanceof ItemExpBottle) {
            return true;
        }
        if (isSplashPotion(stack)) return true;
        return isInList(stack, DynamicCrosshairMod.config.getAdditionalThrowables());
    }

    private static boolean isAlwaysUsableItem(ItemStack stack) {
        if (stack == null) return false;
        if (isInList(stack, DynamicCrosshairMod.config.getAdditionalUsableItems())) return true;
        if (stack.getItem() instanceof ItemPotion && !isSplashPotion(stack)) return true;
        if (isItem(stack, "minecraft:milk_bucket") || isItem(stack, "minecraft:writable_book")
                || isItem(stack, "minecraft:written_book") || isItem(stack, "minecraft:map")
                || isItem(stack, "minecraft:filled_map") || isItem(stack, "minecraft:fireworks")
                || isItem(stack, "minecraft:ender_eye")) {
            return true;
        }
        return false;
    }

    private static boolean isInList(ItemStack stack, java.util.List<String> entries) {
        if (stack == null || entries == null) return false;
        String id = CrosshairContext.itemId(stack).toLowerCase();
        for (String entry : entries) {
            if (entry.equals(id)) return true;
        }
        return false;
    }

    private static boolean isThrowableByClassOrId(ItemStack stack) {
        return isThrowableItem(stack);
    }

    private static boolean isToolItem(CrosshairContext ctx) {
        ItemStack stack = ctx.stack;
        if (stack == null) return false;
        if (stack.getItem() instanceof ItemTool || stack.getItem() instanceof ItemShears) return true;
        return isInList(stack, DynamicCrosshairMod.config.getAdditionalTools());
    }

    private static boolean isMeleeWeaponItem(CrosshairContext ctx) {
        ItemStack stack = ctx.stack;
        if (stack == null) return false;
        if (stack.getItem() instanceof ItemSword || stack.getItem() instanceof ItemAxe) return true;
        return isInList(stack, DynamicCrosshairMod.config.getAdditionalMeleeWeapons());
    }

    private static boolean isRangedWeaponItem(CrosshairContext ctx) {
        ItemStack stack = ctx.stack;
        if (stack == null) return false;
        if (stack.getItem() instanceof ItemBow || stack.getItem() instanceof ItemFishingRod) return true;
        return isInList(stack, DynamicCrosshairMod.config.getAdditionalRangedWeapons());
    }

    private static boolean isShieldItem(ItemStack stack) {
        // Shields do not exist in vanilla 1.7.10, but modded items can still be listed.
        return isIdPart(stack, "shield");
    }

    private static boolean isFoodItem(CrosshairContext ctx) {
        if (ctx.stack == null || !(ctx.stack.getItem() instanceof ItemFood)) return false;
        if (isIdPart(ctx.stack, "golden_apple")) return true;
        return ctx.player.canEat(false);
    }

    private static boolean isPlaceableBlockItem(CrosshairContext ctx) {
        ItemStack stack = ctx.stack;
        if (stack == null) return false;
        if (stack.getItem() instanceof ItemBlock) return true;
        if (isInList(stack, DynamicCrosshairMod.config.getAdditionalUsableItems())) return false;
        return false;
    }

    public static InteractionType baseItemInteraction(CrosshairContext ctx) {
        ItemStack stack = ctx.stack;
        if (stack == null) return InteractionType.EMPTY;
        Item item = stack.getItem();
        String id = CrosshairContext.itemId(stack);

        // Weapon / tool classes have very specific crosshair rules.
        if (item instanceof ItemSword || item instanceof ItemAxe) return InteractionType.MELEE_WEAPON;
        if (item instanceof ItemHoe) return InteractionType.TOOL;
        if (item instanceof ItemShears) {
            if (ctx.withBlock && isShearableBlock(ctx.block)) return InteractionType.USABLE_TOOL;
            return InteractionType.TOOL;
        }
        if (item instanceof ItemTool) return InteractionType.TOOL;
        if (item instanceof ItemBow) return InteractionType.RANGED_WEAPON;
        if (item instanceof ItemFishingRod) {
            return ctx.player.fishEntity == null ? InteractionType.RANGED_WEAPON : InteractionType.USE_ITEM;
        }
        if (item instanceof ItemFlintAndSteel) {
            return ctx.withBlock ? InteractionType.USE_ITEM_ON_BLOCK : InteractionType.NO_ACTION;
        }
        if (isIdPart(stack, "fire_charge", "fireball")) {
            return ctx.withBlock ? InteractionType.USE_ITEM_ON_BLOCK : InteractionType.NO_ACTION;
        }
        if (isItem(stack, "minecraft:milk_bucket")) return InteractionType.USE_ITEM;
        if (item instanceof ItemBucket) {
            return computeBucketInteraction(ctx, stack);
        }
        if (item instanceof ItemPotion) {
            return isSplashPotion(stack) ? InteractionType.THROW_ITEM : InteractionType.USE_ITEM;
        }
        if (item instanceof ItemDye) {
            if ((stack.getItemDamage() & 15) == 15) { // bone meal
                if (ctx.withBlock && isFertilizable(ctx.block, ctx.metadata)) return InteractionType.USE_ITEM_ON_BLOCK;
                return InteractionType.NO_ACTION;
            }
            return InteractionType.EMPTY;
        }
        if (item instanceof ItemMonsterPlacer) {
            return ctx.withBlock ? InteractionType.USE_ITEM_ON_BLOCK : InteractionType.NO_ACTION;
        }
        if (item instanceof ItemMinecart) {
            return ctx.withBlock && isRail(ctx.block) ? InteractionType.PLACE_ENTITY : InteractionType.NO_ACTION;
        }
        if (item instanceof ItemHangingEntity) {
            return ctx.withBlock ? InteractionType.PLACE_ENTITY : InteractionType.NO_ACTION;
        }
        if (item instanceof ItemGlassBottle) {
            if (ctx.withBlock && isWaterSource(ctx.block, ctx.metadata)) return InteractionType.FILL_ITEM_FROM_BLOCK;
            return InteractionType.NO_ACTION;
        }
        if (item instanceof ItemEnderEye) {
            if (ctx.withBlock && ctx.block instanceof BlockEndPortalFrame && (ctx.metadata & 4) == 0) {
                return InteractionType.PLACE_ITEM_ON_BLOCK;
            }
            return InteractionType.NO_ACTION;
        }
        if (item instanceof ItemRecord) return InteractionType.NO_ACTION;
        if (item instanceof ItemArmor) return InteractionType.EQUIP_ITEM;
        if (item instanceof ItemMap) return InteractionType.USE_ITEM;
        if (item instanceof ItemDoor) {
            return ctx.withBlock ? InteractionType.PLACE_BLOCK : InteractionType.NO_ACTION;
        }
        if (item instanceof ItemBoat) {
            return ctx.withBlock ? InteractionType.PLACE_ENTITY : InteractionType.NO_ACTION;
        }
        if (item instanceof ItemSign) {
            return ctx.withBlock ? InteractionType.PLACE_ENTITY : InteractionType.NO_ACTION;
        }

        if (isItem(stack, "minecraft:writable_book") || isItem(stack, "minecraft:written_book")
                || isItem(stack, "minecraft:fireworks") || isItem(stack, "minecraft:empty_map")
                || isItem(stack, "minecraft:filled_map")) {
            return InteractionType.USE_ITEM;
        }
        if (isItem(stack, "minecraft:lead") || isItem(stack, "minecraft:name_tag")
                || isItem(stack, "minecraft:saddle") || isItem(stack, "minecraft:bone")
                || isItem(stack, "minecraft:bowl")) {
            return InteractionType.NO_ACTION;
        }

        if (item instanceof ItemSeeds || item instanceof ItemReed || item instanceof ItemLilyPad
                || item instanceof ItemRedstone || item instanceof ItemSkull) {
            return ctx.withBlock ? InteractionType.PLACE_BLOCK : InteractionType.NO_ACTION;
        }
        if (item instanceof ItemBlock) {
            return InteractionType.PLACE_BLOCK;
        }

        // Generic data-driven fallback, matching the order in the modern VanillaApiImpl.
        if (item instanceof ItemFood) {
            if (isFoodItem(ctx)) return InteractionType.CONSUME_ITEM;
        }
        InteractionType compat = Compatibility.computeItemInteraction(ctx);
        if (compat != null && compat != InteractionType.EMPTY) return compat;
        if (isAlwaysUsableItem(stack)) return InteractionType.USE_ITEM;
        if (isInList(stack, DynamicCrosshairMod.config.getAdditionalUsableItems())
                && ctx.withBlock) {
            return InteractionType.USE_ITEM_ON_BLOCK;
        }
        if (isInList(stack, DynamicCrosshairMod.config.getAdditionalUsableItems())
                && ctx.withEntity) {
            return InteractionType.USE_ITEM_ON_ENTITY;
        }
        if (isToolItem(ctx)) return InteractionType.TOOL;
        if (isThrowableByClassOrId(stack)) return InteractionType.THROW_ITEM;
        if (isShieldItem(stack)) return InteractionType.SHIELD;
        if (isMeleeWeaponItem(ctx)) return InteractionType.MELEE_WEAPON;
        if (isRangedWeaponItem(ctx)) return InteractionType.RANGED_WEAPON;
        if (isPlaceableBlockItem(ctx)) return InteractionType.PLACE_BLOCK;
        return InteractionType.EMPTY;
    }

    private static InteractionType computeBucketInteraction(CrosshairContext ctx, ItemStack stack) {
        String id = CrosshairContext.itemId(stack);
        if (id.equals("minecraft:bucket")) {
            if (ctx.withEntity && (ctx.entity instanceof EntityCow)) {
                return InteractionType.NO_ACTION; // handled by entity logic
            }
            MovingObjectPosition fluidHit = ctx.rayTraceFluid();
            if (fluidHit != null && fluidHit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                int fx = fluidHit.blockX, fy = fluidHit.blockY, fz = fluidHit.blockZ;
                Block hitBlock = ctx.world.getBlock(fx, fy, fz);
                int hitMeta = ctx.world.getBlockMetadata(fx, fy, fz);
                if (isLiquidBlock(hitBlock, hitMeta)) return InteractionType.FILL_ITEM_FROM_BLOCK;
                if (hitBlock instanceof BlockCauldron && hitMeta > 0) return InteractionType.FILL_ITEM_FROM_BLOCK;
            }
            if (ctx.withBlock && ctx.block instanceof BlockCauldron && ctx.metadata > 0) {
                return InteractionType.FILL_ITEM_FROM_BLOCK;
            }
            return InteractionType.NO_ACTION;
        }
        // Filled water/lava bucket.
        if (ctx.withBlock) {
            if (ctx.block instanceof BlockCauldron) {
                return ctx.metadata == 0 && id.equals("minecraft:water_bucket")
                        ? InteractionType.FILL_BLOCK_FROM_ITEM : InteractionType.PLACE_BLOCK;
            }
            return InteractionType.PLACE_BLOCK;
        }
        return InteractionType.NO_ACTION;
    }

    public static Crosshair computeItemCrosshair(CrosshairContext ctx) {
        if (ctx.stack == null) return new Crosshair();

        InteractionType interactionType = baseItemInteraction(ctx);
        boolean isRangedMeleeWeapon = false;

        switch (interactionType) {
            case MELEE_WEAPON:
                if (!ctx.includeMeleeWeapon()) interactionType = InteractionType.EMPTY;
                break;
            case RANGED_WEAPON:
            case RANGED_WEAPON_CHARGING:
            case RANGED_WEAPON_CHARGED:
                if (!ctx.includeRangedWeapon()) interactionType = InteractionType.EMPTY;
                break;
            case PLACE_BLOCK:
            case PLACE_ENTITY:
                if (!ctx.includeHoldingBlock()) interactionType = InteractionType.EMPTY;
                break;
            case SHIELD:
                if (!DynamicCrosshairMod.config.dynamicCrosshairHoldingShield()) interactionType = InteractionType.EMPTY;
                break;
            case TOOL:
            case CORRECT_TOOL:
            case INCORRECT_TOOL:
                if (!ctx.includeTool()) interactionType = InteractionType.EMPTY;
                break;
            case USABLE_TOOL:
                if (!ctx.includeTool()) interactionType = InteractionType.USE_ITEM_ON_BLOCK;
                break;
            case USE_ITEM:
            case USE_ITEM_ON_BLOCK:
            case USE_ITEM_ON_ENTITY:
            case CHARGE_ITEM:
            case EQUIP_ITEM:
            case CONSUME_ITEM:
            case FILL_ITEM_FROM_BLOCK:
            case FILL_BLOCK_FROM_ITEM:
            case FILL_ITEM_FROM_ENTITY:
            case FILL_ENTITY_FROM_ITEM:
            case TAKE_ITEM_FROM_BLOCK:
            case TAKE_ITEM_FROM_ENTITY:
            case PLACE_ITEM_ON_BLOCK:
            case PLACE_ITEM_ON_ENTITY:
            case USE_BLOCK:
                if (!ctx.includeUsableItem()) interactionType = InteractionType.EMPTY;
                break;
            case THROW_ITEM:
                if (!ctx.includeThrowable()) interactionType = InteractionType.EMPTY;
                break;
            default:
                break;
        }

        // Weapon special handling, matching VanillaApiImpl.overrideFromItem.
        if (isMeleeWeaponItem(ctx) && ctx.includeMeleeWeapon() && interactionType != InteractionType.USABLE_TOOL) {
            if (ctx.canUseWeaponAsTool() && ctx.block != null
                    && ctx.block.getBlockHardness(ctx.world, ctx.x, ctx.y, ctx.z) == 0.0f) {
                if (DynamicCrosshairMod.config.dynamicCrosshairMeleeWeaponOnBreakableBlock()) {
                    return new Crosshair(InteractionType.MELEE_WEAPON);
                }
                return new Crosshair(InteractionType.CORRECT_TOOL);
            }
            if (ctx.withEntity && !DynamicCrosshairMod.config.dynamicCrosshairMeleeWeaponOnEntity()) {
                return new Crosshair(InteractionType.NO_ACTION);
            }
            if (isRangedWeaponItem(ctx)) {
                isRangedMeleeWeapon = true;
                interactionType = InteractionType.RANGED_WEAPON;
            }
        }

        switch (interactionType) {
            case TOOL:
            case USABLE_TOOL: {
                Crosshair crosshair = new Crosshair(interactionType);
                if (ctx.withBlock) {
                    return Crosshair.combine(crosshair, new Crosshair(checkToolWithBlock(ctx)));
                }
                return crosshair;
            }
            case RANGED_WEAPON: {
                UsableCrosshairPolicy policy = DynamicCrosshairMod.config.dynamicCrosshairHoldingRangedWeapon();
                if (policy == UsableCrosshairPolicy.Disabled) return new Crosshair();
                if (policy == UsableCrosshairPolicy.Always) {
                    return new Crosshair(InteractionType.RANGED_WEAPON);
                }
                boolean charging = ctx.player.isUsingItem() && ctx.player.getItemInUse() == ctx.stack;
                if (ctx.stack.getItem() instanceof ItemBow && ctx.player.isUsingItem() && ctx.player.getItemInUse() == ctx.stack) {
                    int used = ctx.stack.getMaxItemUseDuration() - ctx.player.getItemInUseCount();
                    if (used >= 20) {
                        if (isRangedMeleeWeapon) {
                            return new Crosshair(InteractionType.MELEE_WEAPON, InteractionType.RANGED_WEAPON_CHARGED);
                        }
                        return new Crosshair(InteractionType.RANGED_WEAPON_CHARGED);
                    }
                    if (isRangedMeleeWeapon) {
                        return new Crosshair(InteractionType.MELEE_WEAPON, InteractionType.RANGED_WEAPON_CHARGING);
                    }
                    return new Crosshair(InteractionType.RANGED_WEAPON_CHARGING);
                }
                if (isRangedMeleeWeapon) return new Crosshair(InteractionType.MELEE_WEAPON);
                return new Crosshair(InteractionType.FORCE_REGULAR_CROSSHAIR);
            }
            case EMPTY: {
                UsableCrosshairPolicy policy = DynamicCrosshairMod.config.dynamicCrosshairHoldingUsableItem();
                if (policy != UsableCrosshairPolicy.Disabled) {
                    if ((policy == UsableCrosshairPolicy.Always || !ctx.isCoolingDown())
                            && isAlwaysUsableItem(ctx.stack)) {
                        return new Crosshair(InteractionType.USE_ITEM);
                    }
                    if (policy == UsableCrosshairPolicy.Always && isUsable(ctx)) {
                        return new Crosshair(InteractionType.USE_ITEM);
                    }
                }
                return new Crosshair();
            }
            case NO_ACTION:
                return new Crosshair(InteractionType.NO_ACTION);
            default:
                return new Crosshair(interactionType);
        }
    }

    private static boolean isUsable(CrosshairContext ctx) {
        return ctx.stack != null && (ctx.stack.getItem() instanceof ItemFood
                || ctx.stack.getItem() instanceof ItemPotion
                || isInList(ctx.stack, DynamicCrosshairMod.config.getAdditionalUsableItems())
                || ctx.stack.getItem() instanceof ItemMap);
    }

    public static InteractionType checkToolWithBlock(CrosshairContext ctx) {
        if (!ctx.withBlock || ctx.block == null) return InteractionType.TOOL;
        Block block = ctx.block;
        float hardness = block.getBlockHardness(ctx.world, ctx.x, ctx.y, ctx.z);
        if (hardness == 0.0f) return InteractionType.CORRECT_TOOL;
        if (hardness < 0.0f) return InteractionType.INCORRECT_TOOL;
        if (ctx.stack != null && ctx.stack.getItem() instanceof ItemShears && isShearableBlock(block)) {
            return InteractionType.CORRECT_TOOL;
        }
        boolean canHarvest = ctx.player.canHarvestBlock(block);
        float speed = 1.0f;
        try {
            speed = ctx.stack.getItem().getDigSpeed(ctx.stack, block, ctx.metadata);
        } catch (Throwable ignored) {
        }
        if ((ctx.stack != null && ctx.stack.getItem() instanceof ItemShears) && isShearableBlock(block)) {
            return InteractionType.CORRECT_TOOL;
        }
        return (canHarvest && speed > 1.0f) ? InteractionType.CORRECT_TOOL : InteractionType.INCORRECT_TOOL;
    }
}
