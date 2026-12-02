package net.myriantics.kinetic_weaponry.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;

import java.util.Optional;

public class KineticBlockImpactCriterionTrigger extends SimpleCriterionTrigger<KineticBlockImpactCriterionTrigger.Conditions> {

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer serverPlayer, BlockInWorld blockInWorld) {
        this.trigger(serverPlayer, conditions -> conditions.matches(blockInWorld));
    }

    public record Conditions(Optional<ContextAwarePredicate> player, Optional<BlockPredicate> predicate) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                BlockPredicate.CODEC.optionalFieldOf("predicate").forGetter(Conditions::predicate)
        ).apply(instance, Conditions::new));

        public static Conditions create(BlockPredicate predicate) {
            return new Conditions(Optional.empty(), Optional.of(predicate));
        }

        boolean matches(BlockInWorld blockInWorld) {
            return predicate.isEmpty() || predicate.get().matches(blockInWorld);
        }
    }
}
