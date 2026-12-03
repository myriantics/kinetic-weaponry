package net.myriantics.kinetic_weaponry.registry.advancement;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.myriantics.kinetic_weaponry.block.absorption_capacitor.KineticAbsorptionCapacitorBlock;
import net.myriantics.kinetic_weaponry.entity.misc.PrimedKineticDetonatorEntity;
import org.jetbrains.annotations.Nullable;

public abstract class KWAdvancementTriggers {
    public static void triggerKineticItemCharge(ServerPlayer serverPlayer, ItemStack chargedStack) {
        KWCriteriaTriggers.KINETIC_ITEM_CHARGE.value().trigger(serverPlayer, chargedStack);
    }
    public static void triggerKineticBlockImpact(ServerPlayer serverPlayer, BlockInWorld blockInWorld, @Nullable Entity resultEntity) {
        KWCriteriaTriggers.KINETIC_BLOCK_IMPACT.value().trigger(serverPlayer, blockInWorld, resultEntity);
    }
    public static void triggerKineticEntityImpact(ServerPlayer serverPlayer, ServerLevel serverLevel, Entity target) {
        KWCriteriaTriggers.KINETIC_ENTITY_IMPACT.value().trigger(serverPlayer, serverLevel, target);
    }
    public static void triggerKineticImpactAbsorption(ServerPlayer serverPlayer, @Nullable Entity attacker, @Nullable EquipmentSlot absorberSlot, @Nullable ItemStack absorberStack) {
        KWCriteriaTriggers.KINETIC_IMPACT_ABSORPTION.value().trigger(serverPlayer, attacker, absorberSlot, absorberStack);
    }
    public static void triggerKineticAbsorptionCapacitorProjectileHit(ServerLevel serverLevel, ServerPlayer serverPlayer, Entity projectile, BlockPos capacitorPos, KineticAbsorptionCapacitorBlock.TransferOrChargeResult result) {
        KWCriteriaTriggers.KINETIC_ABSORPTION_CAPACITOR_PROJECTILE_HIT.value().trigger(serverLevel, serverPlayer, projectile, capacitorPos, result);
    }
    public static void triggerKineticDetonatorExplode(ServerPlayer player, PrimedKineticDetonatorEntity detonator) {
        KWCriteriaTriggers.KINETIC_DETONATOR_EXPLODE.value().trigger(player, detonator);
    }
}
