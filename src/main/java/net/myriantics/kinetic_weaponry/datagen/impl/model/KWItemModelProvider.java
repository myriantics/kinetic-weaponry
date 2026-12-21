package net.myriantics.kinetic_weaponry.datagen.impl.model;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.myriantics.kinetic_weaponry.block.retention_module.backtank.KineticRetentionBacktankBlock;
import net.myriantics.kinetic_weaponry.block.retention_module.headgear.KineticRetentionHeadgearBlock;
import net.myriantics.kinetic_weaponry.registry.item.KWItems;
import net.myriantics.kinetic_weaponry.registry.render.KWItemModelPredicateIds;
import net.myriantics.kinetic_weaponry.registry.render.KWModelTemplates;
import net.myriantics.kinetic_weaponry.registry.render.KWTextures;
import net.myriantics.myrror.datagen.template.model.FancierItemModelBuilder;
import net.myriantics.myrror.datagen.template.model.MyrrorItemModelSubProvider;
import net.myriantics.myrror.datagen.template.model.MyrrorModelProvider;

import java.util.Map;

public class KWItemModelProvider extends MyrrorItemModelSubProvider {
    public KWItemModelProvider(MyrrorModelProvider provider, ItemModelGenerators generators) {
        super(provider, generators);
    }

    @Override
    public void generate() {
        generateKineticShortbow();
        generateKineticCrossbow();
        generateKineticRetentionModule(KWItems.KINETIC_RETENTION_BACKTANK.value(), 6);
        generateKineticRetentionModule(KWItems.KINETIC_RETENTION_HEADGEAR.value(), KineticRetentionHeadgearBlock.MAX_CHARGES);
        addSimpleItem(KWItems.BLAZING_BOLT.value());
        addSimpleItem(KWItems.BREEZY_BOLT.value());
        addSimpleItem(KWItems.BAIT_BOLT.value());
        addSimpleItem(KWItems.ABYSSAL_BOLT.value());
        addSimpleItem(KWItems.ZAP_BOLT.value());
        addSimpleItem(KWItems.TRIAL_TWINE.value());
        addSimpleItem(KWItems.GUIDEBOOK.value());
        addSimpleItem(KWItems.KINETIC_CHARGING_BUS_MINECART.value());
        addSimpleItem(KWItems.CREATIVE_KINETIC_CHARGING_BUS_MINECART.value());
        addSimpleItem(KWItems.CREATIVE_KINETIC_RETENTION_HEADGEAR.value());
        addSimpleItem(KWItems.CREATIVE_KINETIC_RETENTION_BACKTANK.value());
    }

    private void generateKineticCrossbow() {
        ResourceLocation modelId = getItemId(BuiltInRegistries.ITEM.getKey(KWItems.KINETIC_CROSSBOW.value()));

        TextureSlot layer0 = TextureSlot.LAYER0;
        TextureSlot layer1 = TextureSlot.LAYER1;

        add(
                KWModelTemplates.KINETIC_CROSSBOW,
                modelId,
                Map.of(
                        layer0, KWTextures.KINETIC_CROSSBOW_BASE_STANDBY,
                        layer1, KWTextures.KINETIC_CROSSBOW_HEAVY_CORE_CHARGE_0
                ),
                builder -> builder
                        .textureOverride(KWItemModelPredicateIds.KINETIC_CHARGE, layer1.getId())
                        .add(0f/4, KWTextures.KINETIC_CROSSBOW_HEAVY_CORE_CHARGE_0)
                        .add(1f/4, KWTextures.KINETIC_CROSSBOW_HEAVY_CORE_CHARGE_1)
                        .add(2f/4, KWTextures.KINETIC_CROSSBOW_HEAVY_CORE_CHARGE_2)
                        .add(3f/4, KWTextures.KINETIC_CROSSBOW_HEAVY_CORE_CHARGE_3)
                        .add(4f/4, KWTextures.KINETIC_CROSSBOW_HEAVY_CORE_CHARGE_4)
                        .endOverride()
                        .textureOverride(KWItemModelPredicateIds.PULL_PROGRESS, layer0.getId())
                        .add(0f/3, KWTextures.KINETIC_CROSSBOW_BASE_STANDBY)
                        .add(1f/3, KWTextures.KINETIC_CROSSBOW_BASE_PULLING_0)
                        .add(2f/3, KWTextures.KINETIC_CROSSBOW_BASE_PULLING_1)
                        .add(3f/3, KWTextures.KINETIC_CROSSBOW_BASE_PULLING_2)
                        .endOverride()
        );
    }

    private void generateKineticShortbow() {
        ResourceLocation modelId = getItemId(BuiltInRegistries.ITEM.getKey(KWItems.KINETIC_SHORTBOW.value()));

        TextureSlot layer0 = TextureSlot.LAYER0;
        TextureSlot layer1 = TextureSlot.LAYER1;
        TextureSlot layer2 = TextureSlot.LAYER2;

        add(
                KWModelTemplates.KINETIC_SHORTBOW,
                modelId,
                Map.of(
                        layer0, KWTextures.KINETIC_SHORTBOW_HEAT_SINK_INERT,
                        layer1, KWTextures.KINETIC_SHORTBOW_BASE_PULLING_0,
                        layer2, KWTextures.KINETIC_SHORTBOW_HEAVY_CORE_STATIC
                ),
                builder -> builder
                        .textureOverride(KWItemModelPredicateIds.HEAT_UNIT, layer0.getId())
                        .add(0f/100, KWTextures.KINETIC_SHORTBOW_HEAT_SINK_INERT)
                        .add(10f/100, KWTextures.KINETIC_SHORTBOW_HEAT_SINK_HOT)
                        .add(20f/100, KWTextures.KINETIC_SHORTBOW_HEAT_SINK_HOTTEST)
                        .endOverride()
                        .textureOverride(KWItemModelPredicateIds.PULL_PROGRESS, layer1.getId())
                        .add(0.0f, KWTextures.KINETIC_SHORTBOW_BASE_PULLING_0)
                        .add(0.65f, KWTextures.KINETIC_SHORTBOW_BASE_PULLING_1)
                        .add(0.95f, KWTextures.KINETIC_SHORTBOW_BASE_PULLING_2)
                        .endOverride()
        );
    }

    private void addSimpleItem(Item item) {
        generators.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
    }

    protected void generateKineticRetentionModule(Item item, int maxCharge) {
        TextureSlot layer0 = TextureSlot.LAYER0;
        TextureSlot layer1 = TextureSlot.LAYER1;
        TextureSlot layer2 = TextureSlot.LAYER2;

        ResourceLocation modelLocation = ModelLocationUtils.getModelLocation(item);
        add(
                ModelTemplates.TWO_LAYERED_ITEM,
                modelLocation,
                Map.of(
                        layer0, modelLocation.withSuffix("/base"),
                        layer1, modelLocation.withSuffix("/gauge/charge_0")
                ),
                builder -> {
                    FancierItemModelBuilder.FancierTextureOverrideBuilder texOverrideBuilder = builder.textureOverride(KWItemModelPredicateIds.KINETIC_CHARGE, layer1.getId());
                    texOverrideBuilder.add(0f / maxCharge, modelLocation.withSuffix("/gauge/charge_0"));
                    texOverrideBuilder.add(0.1f / maxCharge, modelLocation.withSuffix("/gauge/charge_1"));
                    for (int i = 2; i <= maxCharge; i++) {
                        texOverrideBuilder.add((float) i / maxCharge, modelLocation.withSuffix("/gauce/charge_" + i));
                    }
                    return texOverrideBuilder.endOverride();
                }
        );
    }
}
