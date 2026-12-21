package net.myriantics.kinetic_weaponry.mixin.minecraft.crossbow_bolt;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ThrownEnderpearl.class)
public interface ThrownEnderpearlInvoker {
    @Invoker(value = "isAllowedToTeleportOwner")
    static boolean kinetic_weaponry$invokeIsAllowedToTeleportToOwner(Entity entity, Level level) {
        throw new AssertionError("Invoker");
    }
}
