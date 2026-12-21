package net.myriantics.kinetic_weaponry.entity.crossbow_bolt.bolts;

import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.AbstractCrossbowBoltEntity;
import net.myriantics.kinetic_weaponry.registry.entity.KWEntityTypes;
import net.myriantics.kinetic_weaponry.registry.item.KWItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class RetractingBoltEntity extends AbstractCrossbowBoltEntity {
    public RetractingBoltEntity(EntityType<? extends AbstractCrossbowBoltEntity> entityType, Level level) {
        super(entityType, level);
    }

    public RetractingBoltEntity(Level level, double x, double y, double z, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(KWEntityTypes.BAIT_BOLT.value(), level, x, y, z, projectileStack, firedFromWeapon);
    }

    public RetractingBoltEntity(Level level, Position pos, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(KWEntityTypes.BAIT_BOLT.value(), level, pos, projectileStack, firedFromWeapon);
    }

    public RetractingBoltEntity(Level level, ItemStack projectileStack, LivingEntity owner, @Nullable ItemStack firedFromWeapon) {
        super(KWEntityTypes.BAIT_BOLT.value(), level, projectileStack, owner, firedFromWeapon);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity entity = result.getEntity();
        Vec3 reversedVelocity = this.getDeltaMovement().normalize().reverse().scale(1 + (0.2 * Math.clamp(this.getKineticCharge(), 0, 256)));
        // fling entities upwards if they're on the ground so boost is less pathetic
        entity.addDeltaMovement(entity.onGround() ? reversedVelocity.add(0, (double) this.getKineticCharge() / 20, 0) : reversedVelocity);
    }

    @Override
    public void runEndpointEffects() {
        final int kineticCharge = this.getKineticCharge();
        if (!(this.level() instanceof ServerLevel level) || kineticCharge <= 0) {
            return;
        }

        final double range = 2 * Math.min(this.getKineticCharge(), 8);

        // the given predicate checks piercing, i didnt want to bother w an accessor or AW
        List<Entity> centredEntities = level.getEntities(this, this.getBoundingBox().inflate(range), entity -> {
            if (!this.canHitEntity(entity)) {
                return false;
            }
            if (entity == this.getOwner()) {
                return false;
            }
            return true;
        });
        // yoink all found entities
        for (Entity entity : centredEntities) {
            Vec3 dragToCenter = this.getEyePosition().subtract(entity.position()).normalize().scale(0.3 * kineticCharge);
            entity.addDeltaMovement(entity.onGround() ? dragToCenter.add(0, (double) this.getKineticCharge() / 20, 0) : dragToCenter);
            entity.hurtMarked = true;
        }
        this.discard();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(KWItems.BAIT_BOLT);
    }
}
