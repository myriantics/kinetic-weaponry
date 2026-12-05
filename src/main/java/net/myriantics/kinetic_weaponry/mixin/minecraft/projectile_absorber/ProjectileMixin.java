package net.myriantics.kinetic_weaponry.mixin.minecraft.projectile_absorber;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.myriantics.kinetic_weaponry.mechanics.projectile_absorption.ProjectileAbsorber;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Projectile.class)
public abstract class ProjectileMixin extends Entity {

    public ProjectileMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @WrapOperation(
            method = "hitTargetOrDeflectSelf",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/Projectile;onHit(Lnet/minecraft/world/phys/HitResult;)V")
    )
    private void kinetic_weaponry$discardProjectileIfAbsorbedByProjectileAbsorber(Projectile instance, HitResult result, Operation<Void> original) {
        if (result.getType() == HitResult.Type.BLOCK && this.level() instanceof ServerLevel level) {
            BlockPos targetPos = ((BlockHitResult) result).getBlockPos();
            BlockState targetState = level.getBlockState(targetPos);
            if (targetState.getBlock() instanceof ProjectileAbsorber absorber && absorber.tryAbsorbProjectile(level, targetState, targetPos, (Projectile) (Object) this, (BlockHitResult) result)) {
                this.discard();
                return;
            }
        }

        original.call(instance, result);
    }
}
