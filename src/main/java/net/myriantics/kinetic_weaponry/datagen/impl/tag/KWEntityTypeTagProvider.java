package net.myriantics.kinetic_weaponry.datagen.impl.tag;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.myriantics.kinetic_weaponry.registry.entity.KWEntityTypes;
import net.myriantics.kinetic_weaponry.tag.KWEntityTypeTags;

import java.util.concurrent.CompletableFuture;

public class KWEntityTypeTagProvider extends FabricTagProvider<EntityType<?>> {
    public KWEntityTypeTagProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, Registries.ENTITY_TYPE, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        getOrCreateTagBuilder(KWEntityTypeTags.TRIAL_TWINE_DROP_TRIGGERING_ATTACKERS)
                .add(EntityType.BREEZE);
        getOrCreateTagBuilder(ConventionalEntityTypeTags.MINECARTS)
                .add(KWEntityTypes.KINETIC_CHARGING_BUS_MINECART.value())
                .add(KWEntityTypes.CREATIVE_KINETIC_CHARGING_BUS_MINECART.value());
        getOrCreateTagBuilder(KWEntityTypeTags.KINETIC_ABSORPTION_CAPACITOR_CHARGING_PROJECTILES)
                .add(EntityType.WIND_CHARGE)
                .add(EntityType.BREEZE_WIND_CHARGE)
                .add(KWEntityTypes.BREEZY_BOLT.value());
        getOrCreateTagBuilder(EntityTypeTags.IMPACT_PROJECTILES)
                .addOptionalTag(KWEntityTypeTags.CROSSBOW_BOLTS);
        getOrCreateTagBuilder(KWEntityTypeTags.CROSSBOW_BOLTS)
                .add(KWEntityTypes.BLAZING_BOLT.value())
                .add(KWEntityTypes.BREEZY_BOLT.value())
                .add(KWEntityTypes.BAIT_BOLT.value())
                .add(KWEntityTypes.ABYSSAL_BOLT.value())
                .add(KWEntityTypes.ZAP_BOLT.value());
    }
}
