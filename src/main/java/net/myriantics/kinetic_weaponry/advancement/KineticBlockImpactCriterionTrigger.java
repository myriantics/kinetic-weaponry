package net.myriantics.kinetic_weaponry.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class KineticBlockImpactCriterionTrigger extends SimpleCriterionTrigger<KineticBlockImpactCriterionTrigger.Conditions> {

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayer serverPlayer, BlockInWorld blockInWorld, @Nullable Entity resultEntity) {
        this.trigger(serverPlayer, conditions -> conditions.matches(serverPlayer, blockInWorld, resultEntity));
    }

    public record Conditions(Optional<ContextAwarePredicate> player, Optional<BlockPredicate> predicate, Optional<EntityPredicate> resultEntityPredicate) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                BlockPredicate.CODEC.optionalFieldOf("block_predicate").forGetter(Conditions::predicate),
                EntityPredicate.CODEC.optionalFieldOf("result_entity_predicate").forGetter(Conditions::resultEntityPredicate)
        ).apply(instance, Conditions::new));

        public static Conditions createSimple(BlockPredicate predicate) {
            return new Conditions(Optional.empty(), Optional.of(predicate), Optional.empty());
        }

        boolean matches(ServerPlayer serverPlayer, BlockInWorld blockInWorld, @Nullable Entity resultEntity) {
            if (this.predicate.isPresent() && !this.predicate.get().matches(blockInWorld)) {
                return false;
            }

            if (this.resultEntityPredicate.isPresent() && this.resultEntityPredicate.get().matches(serverPlayer, resultEntity)) {
                return false;
            }

            return true;
        }
    }
}
