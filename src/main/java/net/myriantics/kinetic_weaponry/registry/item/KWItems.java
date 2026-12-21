package net.myriantics.kinetic_weaponry.registry.item;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Unit;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.myriantics.kinetic_weaponry.KWCommon;
import net.myriantics.kinetic_weaponry.block.retention_module.headgear.AbstractKineticRetentionHeadgearBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.headgear.KineticRetentionHeadgearBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.backtank.KineticRetentionBacktankBlock;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.bolts.BlazingBoltEntity;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.bolts.BreezyBoltEntity;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.bolts.RetractingBoltEntity;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.bolts.WarpBoltEntity;
import net.myriantics.kinetic_weaponry.entity.minecart.KWMinecartType;
import net.myriantics.kinetic_weaponry.item.ammo.CrossbowBoltItem;
import net.myriantics.kinetic_weaponry.item.blockitem.EnchantableBlockItem;
import net.myriantics.kinetic_weaponry.item.equipment.KineticCrossbowItem;
import net.myriantics.kinetic_weaponry.item.equipment.KineticShortbowItem;
import net.myriantics.kinetic_weaponry.item.minecart.KWMinecartItem;
import net.myriantics.kinetic_weaponry.item.misc.GuidebookItem;
import net.myriantics.kinetic_weaponry.mechanics.weapon_heat.OverheatWeapon;
import net.myriantics.kinetic_weaponry.registry.block.KWBlocks;
import net.myriantics.kinetic_weaponry.item.equipment.KineticRetentionModuleItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;

import java.util.List;
import java.util.function.Function;

public abstract class KWItems {

    public static final Holder<Item> TRIAL_WEAVE = register(
            "trial_weave",
            properties -> new BlockItem(KWBlocks.TRIAL_WEAVE.value(), properties),
            new Item.Properties()
    );

    public static final Holder<Item> CRIMSON_TRIAL_WEAVE = register(
            "crimson_trial_weave",
            properties -> new BlockItem(KWBlocks.CRIMSON_TRIAL_WEAVE.value(), properties),
            new Item.Properties()
    );

    public static final Holder<Item> TRIAL_TWINE = register(
            "trial_twine",
            Item::new,
            new Item.Properties()
    );

    public static final Holder<Item> GUIDEBOOK = register(
            "guidebook",
            GuidebookItem::new,
            new Item.Properties()
                    .rarity(Rarity.UNCOMMON)
                    .component(KWDataComponents.ENCHANTMENT_CARRIER.value(), Unit.INSTANCE)
                    .component(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY)
                    .stacksTo(1)
    );

    public static final Holder<Item> OMINOUS_ANVIL = register(
            "ominous_anvil",
            BlockItem::new,
            KWBlocks.OMINOUS_ANVIL.value(),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_DETONATOR = register(
            "kinetic_detonator",
            BlockItem::new,
            KWBlocks.KINETIC_DETONATOR.value(),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_PULVERIZER = register(
            "kinetic_pulverizer",
            properties -> new EnchantableBlockItem(KWBlocks.KINETIC_PULVERIZER.value(), KWBlocks.ENCHANTED_KINETIC_PULVERIZER.value(), 8, properties),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_REPULSOR = register(
            "kinetic_repulsor",
            BlockItem::new,
            KWBlocks.KINETIC_REPULSOR.value(),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_ABSORPTION_CAPACITOR = register(
            "kinetic_absorption_capacitor",
            BlockItem::new,
            KWBlocks.KINETIC_ABSORPTION_CAPACITOR.value(),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_INTERFACE_RAIL = register(
            "kinetic_interface_rail",
            BlockItem::new,
            KWBlocks.KINETIC_INTERFACE_RAIL.value(),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_RETENTION_BACKTANK = register(
            "kinetic_retention_backtank",
            properties -> new KineticRetentionModuleItem(KWBlocks.KINETIC_RETENTION_BACKTANK.value(), ArmorItem.Type.CHESTPLATE, KWArmorMaterials.KINETIC_COPPER, properties),
            new Item.Properties()
                    .component(KWDataComponents.KINETIC_CHARGE.value(), 0)
                    .component(KWDataComponents.MAX_KINETIC_CHARGE.value(), KineticRetentionBacktankBlock.MAX_CHARGES)
                    .durability(352)
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> CREATIVE_KINETIC_RETENTION_BACKTANK = register(
            "creative_kinetic_retention_backtank",
            properties -> new KineticRetentionModuleItem(KWBlocks.CREATIVE_KINETIC_RETENTION_BACKTANK.value(), ArmorItem.Type.CHESTPLATE, KWArmorMaterials.KINETIC_CREATIVE, properties),
            new Item.Properties()
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .component(KWDataComponents.INFINITE_KINETIC_CHARGE.value(), Unit.INSTANCE)
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_RETENTION_HEADGEAR = register(
            "kinetic_retention_headgear",
            properties -> new KineticRetentionModuleItem(KWBlocks.KINETIC_RETENTION_HEADGEAR.value(), ArmorItem.Type.HELMET, KWArmorMaterials.KINETIC_COPPER, properties),
            new Item.Properties()
                    .component(KWDataComponents.KINETIC_CHARGE.value(), 0)
                    .component(KWDataComponents.MAX_KINETIC_CHARGE.value(), KineticRetentionHeadgearBlock.MAX_CHARGES)
                    .component(KWDataComponents.KINETIC_IMPACT_CONVERSION_EFFICIENCY.value(), AbstractKineticRetentionHeadgearBlock.IMPACT_CONVERSION_EFFICIENCY)
                    .durability(222)
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> CREATIVE_KINETIC_RETENTION_HEADGEAR = register(
            "creative_kinetic_retention_headgear",
            properties -> new KineticRetentionModuleItem(KWBlocks.CREATIVE_KINETIC_RETENTION_HEADGEAR.value(), ArmorItem.Type.HELMET, KWArmorMaterials.KINETIC_CREATIVE, properties),
            new Item.Properties()
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .component(KWDataComponents.INFINITE_KINETIC_CHARGE.value(), Unit.INSTANCE)
                    .stacksTo(1)
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_CHARGING_BUS = register(
            "kinetic_charging_bus",
            BlockItem::new,
            KWBlocks.KINETIC_CHARGING_BUS.value(),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> CREATIVE_KINETIC_CHARGING_BUS = register(
            "creative_kinetic_charging_bus",
            BlockItem::new,
            KWBlocks.CREATIVE_KINETIC_CHARGING_BUS.value(),
            new Item.Properties()
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_CHARGING_BUS_MINECART = register(
            "kinetic_charging_bus_minecart",
            (properties -> new KWMinecartItem(KWMinecartType.KINETIC_CHARGING_BUS, properties)),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .stacksTo(1)
    );

    public static final Holder<Item> CREATIVE_KINETIC_CHARGING_BUS_MINECART = register(
            "creative_kinetic_charging_bus_minecart",
            (properties -> new KWMinecartItem(KWMinecartType.CREATIVE_KINETIC_CHARGING_BUS, properties)),
            new Item.Properties()
                    .rarity(Rarity.EPIC)
                    .stacksTo(1)
    );

    public static final Holder<Item> KINETIC_SHORTBOW = register(
            "kinetic_shortbow",
            KineticShortbowItem::new,
            new Item.Properties()
                    .component(KWDataComponents.KINETIC_CHARGE.value(), 0)
                    .component(KWDataComponents.MAX_KINETIC_CHARGE.value(), 128)
                    .component(KWDataComponents.MAX_HEAT_UNITS.value(), 100)
                    .component(KWDataComponents.HEAT_UNIT_DISSIPATION_RATE.value(), OverheatWeapon.DEFAULT_HEAT_UNIT_DISSIPATION_RATE)
                    .component(KWDataComponents.HEAT_SOUND_THRESHOLDS.value(), List.of(KineticShortbowItem.HEAT_UNIT_HOT_THRESHOLD, KineticShortbowItem.HEAT_UNIT_HOTTEST_THRESHOLD))
                    .component(KWDataComponents.KINETIC_SHORTBOW_CONFIG.value(), KineticShortbowItem.DEFAULT)
                    .durability(512)
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> KINETIC_CROSSBOW = register(
            "kinetic_crossbow",
            KineticCrossbowItem::new,
            new Item.Properties()
                    .component(KWDataComponents.KINETIC_CHARGE.value(), 0)
                    .component(KWDataComponents.MAX_KINETIC_CHARGE.value(), 4)
                    .component(KWDataComponents.SWING_CHARGE_COOLDOWN.value(), 20)
                    .component(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY)
                    .durability(512)
                    .rarity(Rarity.EPIC)
    );

    public static final Holder<Item> BLAZING_BOLT = register(
            "blazing_bolt",
            properties -> new CrossbowBoltItem(properties, BlazingBoltEntity::new, BlazingBoltEntity::new),
            new Item.Properties()
    );

    public static final Holder<Item> BREEZY_BOLT = register(
            "breezy_bolt",
            properties -> new CrossbowBoltItem(properties, BreezyBoltEntity::new, BreezyBoltEntity::new),
            new Item.Properties()
    );

    public static final Holder<Item> BAIT_BOLT = register(
            "bait_bolt",
            properties -> new CrossbowBoltItem(properties, RetractingBoltEntity::new, RetractingBoltEntity::new),
            new Item.Properties()
    );

    public static final Holder<Item> ABYSSAL_BOLT = register(
            "abyssal_bolt",
            properties -> new CrossbowBoltItem(properties, WarpBoltEntity::new, WarpBoltEntity::new),
            new Item.Properties()
    );

    private static Holder<Item> register(String name, SimpleBlockItemInitializer initializer, Block block, Item.Properties properties) {
        return Registry.registerForHolder(BuiltInRegistries.ITEM, KWCommon.locate(name), initializer.create(block, properties));
    }

    private static Holder<Item> register(String name, Function<Item.Properties, Item> constructor, Item.Properties properties) {
        return Registry.registerForHolder(BuiltInRegistries.ITEM, KWCommon.locate(name), constructor.apply(properties));
    }

    public static void init() {
        KWCommon.LOGGER.info("Registered Kinetic Weaponry's Items!");
    }

    private interface SimpleBlockItemInitializer {
        BlockItem create(Block block, Item.Properties properties);
    }
}
