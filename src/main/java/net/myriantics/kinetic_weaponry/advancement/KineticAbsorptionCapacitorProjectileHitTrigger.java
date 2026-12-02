package net.myriantics.kinetic_weaponry.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.myriantics.kinetic_weaponry.block.absorption_capacitor.KineticAbsorptionCapacitorBlock;

import java.util.List;
import java.util.Optional;

public class KineticAbsorptionCapacitorProjectileHitTrigger extends SimpleCriterionTrigger<KineticAbsorptionCapacitorProjectileHitTrigger.Conditions> {

    public void trigger(ServerLevel serverLevel, ServerPlayer player, Entity projectile, BlockPos pos, KineticAbsorptionCapacitorBlock.TransferOrChargeResult result) {
        LootContext lootContext = EntityPredicate.createContext(player, projectile);
        this.trigger(player, conditions -> conditions.matches(serverLevel, lootContext, pos, result));
    }

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public record Conditions(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> projectile, Optional<BlockPredicate> blockPredicate, Optional<List<KineticAbsorptionCapacitorBlock.TransferOrChargeResult>> validResults) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("projectile").forGetter(Conditions::projectile),
                BlockPredicate.CODEC.optionalFieldOf("block_predicate").forGetter(Conditions::blockPredicate),
                KineticAbsorptionCapacitorBlock.TransferOrChargeResult.CODEC.listOf().optionalFieldOf("impact_result").forGetter(Conditions::validResults)
        ).apply(instance, Conditions::new));

        public static Conditions createRequireAnySuccess() {
            return new Conditions(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(List.of(KineticAbsorptionCapacitorBlock.TransferOrChargeResult.CHARGE, KineticAbsorptionCapacitorBlock.TransferOrChargeResult.TRANSFER, KineticAbsorptionCapacitorBlock.TransferOrChargeResult.STACK_TRANSFER)));
        }

        public static Conditions createRequireStackedTransfer() {
            return new Conditions(Optional.empty(), Optional.empty(), Optional.empty(), Optional.of(List.of(KineticAbsorptionCapacitorBlock.TransferOrChargeResult.STACK_TRANSFER)));
        }

        public boolean matches(ServerLevel serverLevel, LootContext context, BlockPos pos, KineticAbsorptionCapacitorBlock.TransferOrChargeResult result) {
            if (this.validResults.isPresent() && this.validResults.get().stream().noneMatch(r -> r == result)) {
                return false;
            }
            if (this.player.isPresent() && !this.player.get().matches(context)) {
                return false;
            }
            if (this.projectile.isPresent() && !this.projectile.get().matches(context)) {
                return false;
            }
            if (this.blockPredicate.isPresent() && !this.blockPredicate.get().matches(serverLevel, pos)) {
                return false;
            }
            return true;
        }
    }
}
