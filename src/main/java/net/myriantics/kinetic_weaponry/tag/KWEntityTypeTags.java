package net.myriantics.kinetic_weaponry.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.myriantics.kinetic_weaponry.KWCommon;

public abstract class KWEntityTypeTags {

    public static final TagKey<EntityType<?>> TRIAL_TWINE_DROP_TRIGGERING_ATTACKERS = of("trial_twine_drop_triggering_attackers");
    public static final TagKey<EntityType<?>> KINETIC_ABSORPTION_CAPACITOR_CHARGING_PROJECTILES = of("kinetic_absorption_capacitor_charging_projectiles");
    public static final TagKey<EntityType<?>> METALLIC_ENTITIES = of("metallic_entities");
    public static final TagKey<EntityType<?>> CROSSBOW_BOLTS = of("crossbow_bolts");

    private static TagKey<EntityType<?>> of(String name) {
        return TagKey.create(Registries.ENTITY_TYPE, KWCommon.locate(name));
    }
}
