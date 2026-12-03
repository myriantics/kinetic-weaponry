package net.myriantics.kinetic_weaponry.datagen.impl.advancement;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.myriantics.kinetic_weaponry.advancement.KineticAbsorptionCapacitorProjectileHitTrigger;
import net.myriantics.kinetic_weaponry.advancement.KineticBlockImpactCriterionTrigger;
import net.myriantics.kinetic_weaponry.advancement.KineticDetonatorExplodeCriterionTrigger;
import net.myriantics.kinetic_weaponry.advancement.KineticItemChargeCriterionTrigger;
import net.myriantics.kinetic_weaponry.registry.advancement.KWCriteriaTriggers;
import net.myriantics.kinetic_weaponry.registry.block.KWBlocks;
import net.myriantics.kinetic_weaponry.registry.item.KWItems;
import net.myriantics.kinetic_weaponry.tag.KWItemTags;
import net.myriantics.myrror.datagen.template.advancement.MyrrorAdvancementProvider;
import net.myriantics.myrror.datagen.template.advancement.MyrrorAdvancementSubProvider;

import java.util.function.Consumer;

public class KWAdvancementProvider extends MyrrorAdvancementSubProvider {

    public KWAdvancementProvider(MyrrorAdvancementProvider provider, Consumer<AdvancementHolder> consumer) {
        super(provider, consumer, "adventure");
    }

    @Override
    protected void generate() {
        AdvancementHolder revaulting = new AdvancementHolder(ResourceLocation.withDefaultNamespace("adventure/revaulting"), null);

        AdvancementHolder wearKineticRetentionModule = addTask(revaulting, "wear_kinetic_retention_module", KWItems.KINETIC_RETENTION_BACKTANK.value(), CriteriaTriggers.INVENTORY_CHANGED.createCriterion(InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(KWItemTags.KINETIC_RETENTION_MODULES)).triggerInstance()));
        AdvancementHolder chargeKineticShortbow = addTask(wearKineticRetentionModule, "charge_kinetic_shortbow", KWItems.KINETIC_SHORTBOW.value(), KWCriteriaTriggers.KINETIC_ITEM_CHARGE.value().createCriterion(KineticItemChargeCriterionTrigger.Conditions.create(ItemPredicate.Builder.item().of(KWItems.KINETIC_SHORTBOW.value()).build())));
        AdvancementHolder kineticImpactKineticDetonator = addTask(revaulting, "manual_kinetic_impact_on_kinetic_detonator", KWItems.KINETIC_DETONATOR.value(), KWCriteriaTriggers.KINETIC_BLOCK_IMPACT.value().createCriterion(KineticBlockImpactCriterionTrigger.Conditions.createSimple(BlockPredicate.Builder.block().of(KWBlocks.KINETIC_DETONATOR.value()).build())));
        AdvancementHolder detonateIgnitedKineticDetonator = addGoal(kineticImpactKineticDetonator, "explode_ignited_kinetic_detonator", Items.FIRE_CHARGE, KWCriteriaTriggers.KINETIC_DETONATOR_EXPLODE.value().createCriterion(KineticDetonatorExplodeCriterionTrigger.Conditions.createIgnitedDetonator()));
        AdvancementHolder kineticImpactKineticChargingBus = addTask(revaulting, "manual_kinetic_impact_on_kinetic_charging_bus", KWItems.KINETIC_CHARGING_BUS.value(), KWCriteriaTriggers.KINETIC_BLOCK_IMPACT.value().createCriterion(KineticBlockImpactCriterionTrigger.Conditions.createSimple(BlockPredicate.Builder.block().of(KWBlocks.KINETIC_CHARGING_BUS.value()).build())));
        AdvancementHolder absorbValidProjectileWithKineticAbsorptionCapacitor = addTask(revaulting, "absorb_projectile_with_kinetic_absorption_capacitor", KWItems.KINETIC_ABSORPTION_CAPACITOR.value(), KWCriteriaTriggers.KINETIC_ABSORPTION_CAPACITOR_PROJECTILE_HIT.value().createCriterion(KineticAbsorptionCapacitorProjectileHitTrigger.Conditions.createRequireAnySuccess()));
        ItemStack enchantedKineticAbsorptionCapacitor = new ItemStack(KWItems.KINETIC_ABSORPTION_CAPACITOR);
        enchantedKineticAbsorptionCapacitor.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        AdvancementHolder performManualKineticAbsorptionCapacitorStackedTransfer = addGoal(absorbValidProjectileWithKineticAbsorptionCapacitor, "perform_manual_kinetic_absorption_capacitor_stacked_transfer", enchantedKineticAbsorptionCapacitor, KWCriteriaTriggers.KINETIC_ABSORPTION_CAPACITOR_PROJECTILE_HIT.value().createCriterion(KineticAbsorptionCapacitorProjectileHitTrigger.Conditions.createRequireStackedTransfer()));
    }
}
