package net.myriantics.kinetic_weaponry.entity.crossbow_bolt.bolts;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.AbstractCrossbowBoltEntity;
import net.myriantics.kinetic_weaponry.registry.entity.KWEntityTypes;
import net.myriantics.kinetic_weaponry.registry.item.KWItems;
import net.myriantics.kinetic_weaponry.registry.misc.KWNbtIds;
import net.myriantics.kinetic_weaponry.tag.KWEntityTypeTags;
import org.apache.commons.lang3.AnnotationUtils;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class ZapBoltEntity extends AbstractCrossbowBoltEntity {

    protected int nextAllowedStrikeTick = 0;
    protected UUID lastHitUUID = null;
    protected boolean hasDealtTrueDamage = false;

    public ZapBoltEntity(EntityType<? extends AbstractCrossbowBoltEntity> entityType, Level level) {
        super(entityType, level);
    }

    public ZapBoltEntity(Level level, double x, double y, double z, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(KWEntityTypes.ZAP_BOLT.value(), level, x, y, z, projectileStack, firedFromWeapon);
    }

    public ZapBoltEntity(Level level, Position pos, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(KWEntityTypes.ZAP_BOLT.value(), level, pos, projectileStack, firedFromWeapon);
    }

    public ZapBoltEntity(Level level, ItemStack projectileStack, LivingEntity owner, @Nullable ItemStack firedFromWeapon) {
        super(KWEntityTypes.ZAP_BOLT.value(), level, projectileStack, owner, firedFromWeapon);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!this.hasDealtTrueDamage && result.getEntity() instanceof LivingEntity livingEntity) {
            this.lastHitUUID = livingEntity.getUUID();
        }
    }

    @Override
    public void runEndpointEffects(HitResult result) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        if (!this.hasDealtTrueDamage) {
            @Nullable Entity trueDamageTarget = result.getType() == HitResult.Type.ENTITY ? ((EntityHitResult) result).getEntity() : this.lastHitUUID == null ? null : level.getEntity(this.lastHitUUID);
            if (trueDamageTarget instanceof LivingEntity livingEntity) {
                livingEntity.setHealth(Math.clamp(livingEntity.getHealth() - (0.5f * this.getKineticCharge()), 0, livingEntity.getMaxHealth()));
                this.hasDealtTrueDamage = true;
            }
            this.lastHitUUID = null;
        }

        BlockPos resultLocation = BlockPos.containing(result.getLocation());
        if (result.getType() == HitResult.Type.BLOCK) {
            BlockPos hitPos = ((BlockHitResult) result).getBlockPos();
            if (level.getBlockState(hitPos).propagatesSkylightDown(level, hitPos)) {
                resultLocation = hitPos;
            }
        }
        float chance;
        if (this.nextAllowedStrikeTick > this.tickCount || !level.canSeeSky(resultLocation)) {
            chance = 0f;
        } else if (level.isThundering()) {
            chance = 1.0f;
        } else {
            int kineticCharge = this.getKineticCharge();
            if (kineticCharge > 0) {
                switch (result.getType()) {
                    case ENTITY -> {
                        if (((EntityHitResult) result).getEntity().getType().is(KWEntityTypeTags.METALLIC_ENTITIES)) {
                            kineticCharge++;
                        }
                    }
                    case BLOCK -> {
                        BlockHitResult blockHitResult = (BlockHitResult) result;
                        BlockState state = level.getBlockState(blockHitResult.getBlockPos());
                        if (state.is(Blocks.LIGHTNING_ROD)) {
                            kineticCharge++;
                        }
                    }
                }
            }
            chance = (float) kineticCharge / 4;
        }
        if (this.getRandom().nextFloat() < chance) {
            LightningBolt bolt = new LightningBolt(EntityType.LIGHTNING_BOLT, level);
            if (this.getOwner() instanceof ServerPlayer player) {
                bolt.setCause(player);
            }
            bolt.moveTo(Vec3.atBottomCenterOf(resultLocation));
            level.addFreshEntity(bolt);
            this.nextAllowedStrikeTick = this.tickCount + Math.max(100 - 20 * this.getKineticCharge(), 0);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.nextAllowedStrikeTick > this.tickCount) {
            compound.putInt(KWNbtIds.NEXT_ALLOWED_STRIKE_TIMESTAMP, this.nextAllowedStrikeTick);
        }
        if (!this.hasDealtTrueDamage) {
            if (this.lastHitUUID != null) {
                compound.putUUID(KWNbtIds.LAST_HURT_ENTITY_UUID, this.lastHitUUID);
            }
        } else {
            compound.putBoolean(KWNbtIds.HAS_DEALT_TRUE_DAMAGE, true);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains(KWNbtIds.NEXT_ALLOWED_STRIKE_TIMESTAMP, CompoundTag.TAG_INT)) {
            int timestamp = compound.getInt(KWNbtIds.NEXT_ALLOWED_STRIKE_TIMESTAMP);
            if (timestamp > this.tickCount) {
                this.nextAllowedStrikeTick = timestamp;
            }
        }
        if (compound.contains(KWNbtIds.HAS_DEALT_TRUE_DAMAGE)) {
            this.hasDealtTrueDamage = compound.getBoolean(KWNbtIds.HAS_DEALT_TRUE_DAMAGE);
        }
        if (!this.hasDealtTrueDamage && compound.contains(KWNbtIds.LAST_HURT_ENTITY_UUID)) {
            this.lastHitUUID = compound.getUUID(KWNbtIds.LAST_HURT_ENTITY_UUID);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(KWItems.ZAP_BOLT);
    }
}
