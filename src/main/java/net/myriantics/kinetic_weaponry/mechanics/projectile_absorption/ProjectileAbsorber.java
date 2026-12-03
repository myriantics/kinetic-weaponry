package net.myriantics.kinetic_weaponry.mechanics.projectile_absorption;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public interface ProjectileAbsorber {
    public boolean tryAbsorbProjectile(ServerLevel level, BlockState state, BlockPos pos, Projectile projectile, BlockHitResult hitResult);
}
