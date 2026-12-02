package net.myriantics.kinetic_weaponry.registry.block;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.myriantics.kinetic_weaponry.KWCommon;
import net.myriantics.kinetic_weaponry.block.absorption_capacitor.KineticAbsorptionCapacitorBlock;
import net.myriantics.kinetic_weaponry.block.charging_bus.CreativeKineticChargingBusBlock;
import net.myriantics.kinetic_weaponry.block.charging_bus.KineticChargingBusBlock;
import net.myriantics.kinetic_weaponry.block.detonator.KineticDetonatorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.myriantics.kinetic_weaponry.block.interface_rail.KineticInterfaceRailBlock;
import net.myriantics.kinetic_weaponry.block.ominous_anvil.OminousAnvilBlock;
import net.myriantics.kinetic_weaponry.block.pulverizer.KineticPulverizerBlock;
import net.myriantics.kinetic_weaponry.block.pulverizer.enchanted.EnchantedKineticPulverizerBlock;
import net.myriantics.kinetic_weaponry.block.repulsor.KineticRepulsorBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.headgear.CreativeKineticRetentionHeadgearBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.headgear.KineticRetentionHeadgearBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.backtank.CreativeKineticRetentionBacktankBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.backtank.KineticRetentionBacktankBlock;
import net.myriantics.kinetic_weaponry.block.trial_weave.RedstoneTrialWeaveBlock;
import net.myriantics.kinetic_weaponry.block.trial_weave.TrialWeaveBlock;

import java.util.function.Function;

public abstract class KWBlocks {

    public static final Holder<Block> TRIAL_WEAVE = register(
            "trial_weave",
            TrialWeaveBlock::new,
            copyProperties(Blocks.WHITE_WOOL)
                    .lightLevel(state -> state.getValue(TrialWeaveBlock.STATE).isActive() ? 6 : 0)
                    .mapColor(MapColor.COLOR_CYAN)
                    .emissiveRendering((blockState, blockGetter, blockPos) -> blockState.getValue(TrialWeaveBlock.STATE).isActive())
    );

    public static final Holder<Block> CRIMSON_TRIAL_WEAVE = register(
            "crimson_trial_weave",
            RedstoneTrialWeaveBlock::new,
            copyProperties(TRIAL_WEAVE)
                    .mapColor(MapColor.FIRE)
                    .emissiveRendering((blockState, blockGetter, blockPos) -> blockState.getValue(TrialWeaveBlock.STATE).isActive())
    );

    public static final Holder<Block> OMINOUS_ANVIL = register(
            "ominous_anvil",
            OminousAnvilBlock::new,
            copyProperties(Blocks.ANVIL)
                    .pushReaction(PushReaction.PUSH_ONLY)
    );

    public static final Holder<Block> KINETIC_DETONATOR = register(
            "kinetic_detonator",
            KineticDetonatorBlock::new,
            copyProperties(Blocks.COPPER_BLOCK)
    );

    public static final Holder<Block> KINETIC_PULVERIZER = register(
            "kinetic_pulverizer",
            KineticPulverizerBlock::new,
            copyProperties(Blocks.COPPER_BLOCK)
    );

    public static final Holder<Block> ENCHANTED_KINETIC_PULVERIZER = register(
            "enchanted_kinetic_pulverizer",
            EnchantedKineticPulverizerBlock::new,
            copyProperties(KINETIC_PULVERIZER.value())
                    .sound(SoundType.AMETHYST)
    );

    public static final Holder<Block> KINETIC_INTERFACE_RAIL = register(
            "kinetic_interface_rail",
            KineticInterfaceRailBlock::new,
            copyProperties(Blocks.COPPER_BLOCK)
    );

    public static final Holder<Block> KINETIC_REPULSOR = register(
            "kinetic_repulsor",
            KineticRepulsorBlock::new,
            copyProperties(Blocks.COPPER_BLOCK)
    );

    public static final Holder<Block> KINETIC_ABSORPTION_CAPACITOR = register(
            "kinetic_absorption_capacitor",
            KineticAbsorptionCapacitorBlock::new,
            copyProperties(Blocks.COPPER_BLOCK)
    );

    public static final Holder<Block> KINETIC_RETENTION_BACKTANK = register(
            "kinetic_retention_backtank",
            KineticRetentionBacktankBlock::new,
            copyProperties(Blocks.COPPER_BLOCK)
                    .lightLevel((state) -> state.getValue(KineticRetentionBacktankBlock.KINETIC_CHARGE) > 0 ? 15 : 0)
                    .pushReaction(PushReaction.DESTROY)
                    .forceSolidOn()
    );

    public static final Holder<Block> CREATIVE_KINETIC_RETENTION_BACKTANK = register(
            "creative_kinetic_retention_backtank",
            CreativeKineticRetentionBacktankBlock::new,
            copyProperties(KINETIC_RETENTION_BACKTANK)
                    .lightLevel((state) -> 15)
    );

    public static final Holder<Block> KINETIC_RETENTION_HEADGEAR = register(
            "kinetic_retention_headgear",
            KineticRetentionHeadgearBlock::new,
            copyProperties(KINETIC_RETENTION_BACKTANK)
                    .lightLevel((state) -> state.getValue(KineticRetentionHeadgearBlock.KINETIC_CHARGE) > 0 ? 15 : 0)
    );

    public static final Holder<Block> CREATIVE_KINETIC_RETENTION_HEADGEAR = register(
            "creative_kinetic_retention_headgear",
            CreativeKineticRetentionHeadgearBlock::new,
            copyProperties(KINETIC_RETENTION_HEADGEAR)
                    .lightLevel((state) -> 15)
    );

    public static final Holder<Block> KINETIC_CHARGING_BUS = register(
            "kinetic_charging_bus",
            KineticChargingBusBlock::new,
            copyProperties(Blocks.COPPER_BLOCK)
                    .lightLevel((state) -> (int) (15.0 / 4) * (state.getValue(KWBlockStateProperties.KINETIC_CHARGING_BUS_KINETIC_CHARGE) / 2))
                    .isRedstoneConductor(Blocks::never)
    );

    public static final Holder<Block> CREATIVE_KINETIC_CHARGING_BUS = register(
            "creative_kinetic_charging_bus",
            CreativeKineticChargingBusBlock::new,
            copyProperties(KINETIC_CHARGING_BUS)
                    .lightLevel((state) -> 15)
                    .isRedstoneConductor(Blocks::never)
    );

    private static BlockBehaviour.Properties copyProperties(Holder<Block> holder) {
        return copyProperties(holder.value());
    }

    private static BlockBehaviour.Properties copyProperties(Block block) {
        return BlockBehaviour.Properties.ofFullCopy(block);
    }

    private static Holder<Block> register(String name, Function<BlockBehaviour.Properties, Block> initializer, BlockBehaviour.Properties properties) {
        return Registry.registerForHolder(BuiltInRegistries.BLOCK, KWCommon.locate(name), initializer.apply(properties));
    }

    public static void init() {
        KWCommon.LOGGER.info("Registered Kinetic Weaponry's Blocks!");
    }
}
