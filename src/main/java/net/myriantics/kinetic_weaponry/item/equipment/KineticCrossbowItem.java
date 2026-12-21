package net.myriantics.kinetic_weaponry.item.equipment;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.AbstractCrossbowBoltEntity;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.SimpleKineticItem;
import net.myriantics.kinetic_weaponry.mechanics.kinetic_charge.storage.KineticChargeStorage;
import net.myriantics.kinetic_weaponry.mechanics.swingable.SwingableItem;
import net.myriantics.kinetic_weaponry.registry.advancement.KWAdvancementTriggers;
import net.myriantics.kinetic_weaponry.registry.item.KWDataComponents;
import net.myriantics.kinetic_weaponry.registry.item.KWItems;
import net.myriantics.kinetic_weaponry.registry.misc.KWSoundEvents;
import net.myriantics.kinetic_weaponry.tag.KWItemTags;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class KineticCrossbowItem extends CrossbowItem implements SwingableItem, SimpleKineticItem {

    public static final Predicate<ItemStack> PROJECTILES = (itemStack) -> itemStack.is(KWItemTags.KINETIC_CROSSBOW_PROJECTILES);

    public KineticCrossbowItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onSwing(LivingEntity livingEntity, ItemStack swungStack, InteractionHand hand) {
        boolean cooldown = livingEntity instanceof Player player && player.getCooldowns().isOnCooldown(this);

        if (cooldown) {
            return;
        }

        @Nullable KineticChargeStorage storage = KineticChargeStorage.ITEM.find(swungStack, ContainerItemContext.withConstant(swungStack));
        ChargedProjectiles projectiles = swungStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        int oldCharge = this.getCharge(swungStack);
        int maxCharge = this.getMaxCharge(swungStack);

        if (!livingEntity.level().isClientSide() && storage != null && oldCharge < maxCharge && !projectiles.isEmpty()) {
            try (Transaction tx = Transaction.openOuter()) {
                long extracted = this.extractChargeFromEntity(livingEntity,1, tx);
                if (extracted > 0) {
                    this.setCharge(swungStack, oldCharge + 1);
                    tx.commit();
                    if (livingEntity instanceof ServerPlayer serverPlayer) {
                        livingEntity.level().playSound(
                                null,
                                livingEntity.getOnPos(),
                                KWSoundEvents.KINETIC_RECHARGE_CONSUME,
                                livingEntity.getSoundSource(),
                                1.0F,
                                0.2f + (0.3f * livingEntity.getRandom().nextFloat()) + (0.5f * (oldCharge + 1))
                        );

                        livingEntity.gameEvent(GameEvent.ITEM_INTERACT_FINISH);

                        KWAdvancementTriggers.triggerKineticItemCharge(serverPlayer, swungStack);
                        serverPlayer.getCooldowns().addCooldown(this, swungStack.getOrDefault(KWDataComponents.SWING_CHARGE_COOLDOWN.value(), 0));
                    }
                } else {
                    tx.abort();
                }
            }
        }
    }

    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return PROJECTILES;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return PROJECTILES;
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        int charge = this.getCharge(weapon);
        if (projectile instanceof AbstractCrossbowBoltEntity crossbowBolt) {
            crossbowBolt.setKineticCharge(charge);
            crossbowBolt.setRaycastTicks(charge * 4);
        }
        projectile.addDeltaMovement(projectile.getDeltaMovement().scale(0.1 * charge));
        return projectile;
    }

    @Override
    public void performShooting(Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, float velocity, float inaccuracy, @Nullable LivingEntity target) {
        super.performShooting(level, shooter, hand, weapon, velocity, inaccuracy, target);
        // reset charge after finished shooting
        this.setCharge(weapon, 0);
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative() || player.getMainHandItem().getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty();
    }

    public ItemStack getDefaultProjectile() {
        return new ItemStack(KWItems.BLAZING_BOLT);
    }

    /**
     * Assumes that this is the item that said LivingEntity is using
     * @param livingEntity The entity using the item
     * @param usedStack The Kinetic Shortbow's stack
     * @return Float from 0 to 1 representing charge progress.
     */
    public float getDrawProgress(LivingEntity livingEntity, ItemStack usedStack) {
        return CrossbowItem.isCharged(usedStack) ? 0.0F : (float)(usedStack.getUseDuration(livingEntity) - livingEntity.getUseItemRemainingTicks()) / (float)getChargeDuration(usedStack, livingEntity);
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(KWItemTags.KINETIC_CROSSBOW_REPAIR_ITEMS) || super.isValidRepairItem(stack, repairCandidate);
    }
}
