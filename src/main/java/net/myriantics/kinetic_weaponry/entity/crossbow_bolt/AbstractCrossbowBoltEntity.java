package net.myriantics.kinetic_weaponry.entity.crossbow_bolt;

import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.myriantics.kinetic_weaponry.registry.misc.KWNbtIds;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractCrossbowBoltEntity extends AbstractArrow {
    protected int raycastTicks = 0;

    protected static final EntityDataAccessor<Integer> DATA_KINETIC_CHARGE = SynchedEntityData.defineId(AbstractCrossbowBoltEntity.class, EntityDataSerializers.INT);

    public AbstractCrossbowBoltEntity(EntityType<? extends AbstractCrossbowBoltEntity> entityType, Level level) {
        super(entityType, level);
    }

    public AbstractCrossbowBoltEntity(EntityType<? extends AbstractCrossbowBoltEntity> type, Level level, double x, double y, double z, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(type, x, y, z, level, projectileStack, firedFromWeapon);
    }

    public AbstractCrossbowBoltEntity(EntityType<? extends AbstractCrossbowBoltEntity> type, Level level, Position pos, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(type, pos.x(), pos.y(), pos.z(), level, projectileStack, firedFromWeapon);
    }

    public AbstractCrossbowBoltEntity(EntityType<? extends AbstractCrossbowBoltEntity> type, Level level, ItemStack projectileStack, LivingEntity owner, @Nullable ItemStack firedFromWeapon) {
        super(type, owner, level, projectileStack, firedFromWeapon);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_KINETIC_CHARGE, 0);
    }

    @Override
    public void tick() {
        while (this.raycastTicks > 0) {
            super.tick();
            if (this.level() instanceof ServerLevel && (this.inGround || this.isRemoved())) {
                this.raycastTicks = 0;
                break;
            }
            this.raycastTicks--;
        }

        super.tick();
    }

    @Override
    public boolean isNoGravity() {
        return super.isNoGravity() || this.raycastTicks > 0;
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        this.runEndpointEffects(result);
        super.onHitBlock(result);
    }

    public abstract void runEndpointEffects(HitResult result);

    public void setRaycastTicks(int raycastTicks) {
        this.raycastTicks = raycastTicks;
    }

    public int getKineticCharge() {
        return this.getEntityData().get(DATA_KINETIC_CHARGE);
    }

    public void setKineticCharge(int kineticCharge) {
        this.getEntityData().set(DATA_KINETIC_CHARGE, kineticCharge);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt(KWNbtIds.KINETIC_CHARGE, this.getKineticCharge());
        if (this.raycastTicks > 0) {
            compound.putInt(KWNbtIds.RAYCAST_TICKS, this.raycastTicks);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains(KWNbtIds.KINETIC_CHARGE, Tag.TAG_INT)) {
            this.setKineticCharge(Math.max(compound.getInt(KWNbtIds.KINETIC_CHARGE), 0));
        }
        if (compound.contains(KWNbtIds.RAYCAST_TICKS, Tag.TAG_INT)) {
            this.raycastTicks = Math.max(compound.getInt(KWNbtIds.RAYCAST_TICKS), 0);
        }
    }
}
