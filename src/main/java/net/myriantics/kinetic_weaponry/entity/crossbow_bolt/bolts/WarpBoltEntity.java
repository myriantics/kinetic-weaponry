package net.myriantics.kinetic_weaponry.entity.crossbow_bolt.bolts;

import com.mojang.serialization.Codec;
import net.minecraft.core.Position;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.myriantics.kinetic_weaponry.entity.crossbow_bolt.AbstractCrossbowBoltEntity;
import net.myriantics.kinetic_weaponry.mixin.minecraft.crossbow_bolt.ThrownEnderpearlInvoker;
import net.myriantics.kinetic_weaponry.registry.entity.KWEntityTypes;
import net.myriantics.kinetic_weaponry.registry.item.KWItems;
import net.myriantics.kinetic_weaponry.registry.misc.KWNbtIds;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

public class WarpBoltEntity extends AbstractCrossbowBoltEntity {

    private static final Codec<HashMap<UUID, Integer>> PIERCED_ENTITY_TP_EXPIRY_MAP_CODEC = Codec.unboundedMap(
            UUIDUtil.STRING_CODEC,
            Codec.INT
    ).xmap(HashMap::new, Function.identity());
    private HashMap<UUID, Integer> piercedEntityTpExpiryMap = null;

    public WarpBoltEntity(EntityType<? extends AbstractCrossbowBoltEntity> entityType, Level level) {
        super(entityType, level);
    }

    public WarpBoltEntity(Level level, double x, double y, double z, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(KWEntityTypes.ABYSSAL_BOLT.value(), level, x, y, z, projectileStack, firedFromWeapon);
    }

    public WarpBoltEntity(Level level, Position pos, ItemStack projectileStack, ItemStack firedFromWeapon) {
        super(KWEntityTypes.ABYSSAL_BOLT.value(), level, pos, projectileStack, firedFromWeapon);
    }

    public WarpBoltEntity(Level level, ItemStack projectileStack, LivingEntity owner, @Nullable ItemStack firedFromWeapon) {
        super(KWEntityTypes.ABYSSAL_BOLT.value(), level, projectileStack, owner, firedFromWeapon);
    }

    @Override
    public void tick() {
        super.tick();
    }

    public void tagEntityForWarp(Entity entity) {
        if (this.getKineticCharge() <= 0) {
            return;
        }
        if (this.piercedEntityTpExpiryMap == null) {
            this.piercedEntityTpExpiryMap = new HashMap<>();
        }
        this.piercedEntityTpExpiryMap.put(entity.getUUID(), entity.tickCount + (20 * 30 * this.getKineticCharge()));
    }

    public void tryResetWarpData() {
        if (this.piercedEntityTpExpiryMap != null) {
            this.piercedEntityTpExpiryMap.clear();
        }
    }

    @Override
    public void runEndpointEffects(HitResult result) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        @Nullable Entity owner = this.getOwner();
        boolean hasPlayer = false;
        int successes = 0;
        if (this.getKineticCharge() > 0) {

            if (this.mayTeleportEntity(level, owner)) {
                successes++;
                hasPlayer |= owner instanceof Player;
            }
            if (this.piercedEntityTpExpiryMap != null) {
                for (Map.Entry<UUID, Integer> entry : this.piercedEntityTpExpiryMap.entrySet()) {
                    @Nullable Entity teleported = level.getEntity(entry.getKey());
                    if (teleported == null || teleported.tickCount > entry.getValue()) {
                        continue;
                    }
                    if (this.tryTeleportEntity(level, teleported)) {
                        successes++;
                        hasPlayer |= teleported instanceof Player;
                    }
                }
            }

            if (owner != null && hasPlayer) {
                this.trySpawnEndermite(level, 0.05f * successes, owner.position(), owner.getXRot(), owner.getYRot());
            }

            if (owner != null && hasPlayer && this.random.nextFloat() < (0.05F * successes) && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
                Endermite endermite = EntityType.ENDERMITE.create(level);
                if (endermite != null) {
                    endermite.moveTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), owner.getXRot());
                    level.addFreshEntity(endermite);
                }
            }

            if (owner != null) {
                this.teleportEntityToCenter(level, owner);
            }
        }

        if (!this.isRemoved() && successes <= 1 && this.trySpawnEndermite(level, 0.025f, this.getEyePosition(), this.getXRot(), this.getYRot())) {
            successes++;
        }

        if (successes > 0) {
            this.discard();
        }
    }

    protected boolean trySpawnEndermite(ServerLevel level, float chance, Vec3 spawnLocation, float xRot, float yRot) {
        if (this.random.nextFloat() < chance && level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
            Endermite endermite = EntityType.ENDERMITE.create(level);
            if (endermite != null) {
                endermite.moveTo(spawnLocation.x(), spawnLocation.y(), spawnLocation.z(), yRot, xRot);
                level.addFreshEntity(endermite);
                return true;
            }
        }
        return false;
    }

    protected boolean tryTeleportEntity(ServerLevel level, Entity entity) {
        if (!this.mayTeleportEntity(level, entity)) {
            return false;
        }
        this.teleportEntityToCenter(level, entity);
        return true;
    }

    protected boolean mayTeleportEntity(ServerLevel level, Entity entity) {
        if (entity == null) {
            return false;
        }
        if (!ThrownEnderpearlInvoker.kinetic_weaponry$invokeIsAllowedToTeleportToOwner(entity, level)) {
            return false;
        }
        return true;
    }

    // yoinked from le ender pearl
    protected void teleportEntityToCenter(ServerLevel level, Entity entity) {
        if (entity.isPassenger()) {
            entity.unRide();
        }

        if (entity instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.connection.isAcceptingMessages()) {

                entity.changeDimension(
                        new DimensionTransition(level, this.position(), entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(), DimensionTransition.DO_NOTHING)
                );
                entity.resetFallDistance();
                serverPlayer.resetCurrentImpulseContext();
                entity.hurt(this.damageSources().fall(), 5.0F);
                this.playSound(level, this.position());
            }
        } else {
            entity.changeDimension(
                    new DimensionTransition(level, this.position(), entity.getDeltaMovement(), entity.getYRot(), entity.getXRot(), DimensionTransition.DO_NOTHING)
            );
            entity.resetFallDistance();
            this.playSound(level, this.position());
        }

    }

    private void playSound(Level level, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.piercedEntityTpExpiryMap != null && !this.piercedEntityTpExpiryMap.isEmpty()) {
            PIERCED_ENTITY_TP_EXPIRY_MAP_CODEC.encode(this.piercedEntityTpExpiryMap, NbtOps.INSTANCE, new CompoundTag()).ifSuccess(tag ->
                compound.put(KWNbtIds.PIERCED_ENTITY_UUIDS_WITH_EXPIRIES, tag)
            );
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        PIERCED_ENTITY_TP_EXPIRY_MAP_CODEC.decode(NbtOps.INSTANCE, compound.get(KWNbtIds.PIERCED_ENTITY_UUIDS_WITH_EXPIRIES)).ifSuccess(mapTagPair -> {
           this.piercedEntityTpExpiryMap = mapTagPair.getFirst();
        });
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(KWItems.ABYSSAL_BOLT);
    }
}
