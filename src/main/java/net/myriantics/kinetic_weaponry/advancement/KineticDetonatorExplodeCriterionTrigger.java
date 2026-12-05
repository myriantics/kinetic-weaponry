package net.myriantics.kinetic_weaponry.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityFlagsPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.myriantics.kinetic_weaponry.entity.misc.PrimedKineticDetonatorEntity;

import java.util.Optional;

public class KineticDetonatorExplodeCriterionTrigger extends SimpleCriterionTrigger<KineticDetonatorExplodeCriterionTrigger.Conditions> {

    public void trigger(ServerPlayer serverPlayer, PrimedKineticDetonatorEntity detonator) {
        LootContext context = EntityPredicate.createContext(serverPlayer, detonator);
        this.trigger(serverPlayer, conditions -> conditions.matches(serverPlayer, detonator, context));
    }

    @Override
    public Codec<Conditions> codec() {
        return Conditions.CODEC;
    }

    public record Conditions(Optional<ContextAwarePredicate> player, Optional<ContextAwarePredicate> detonatorPredicate) implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("detonator").forGetter(Conditions::detonatorPredicate)
        ).apply(instance, Conditions::new));

        public static Conditions createIgnitedDetonator() {
            ContextAwarePredicate detonatorPredicate = EntityPredicate.wrap(EntityPredicate.Builder.entity().flags(EntityFlagsPredicate.Builder.flags().setOnFire(true)).build());
            return new Conditions(Optional.empty(), Optional.of(detonatorPredicate));
        }

        public boolean matches(ServerPlayer serverPlayer, PrimedKineticDetonatorEntity detonator, LootContext context) {
            if (this.detonatorPredicate.isPresent() && !this.detonatorPredicate.get().matches(context)) {
                return false;
            }

            return true;
        }
    }
}
