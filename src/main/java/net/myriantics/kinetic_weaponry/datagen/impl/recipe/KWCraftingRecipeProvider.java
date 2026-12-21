package net.myriantics.kinetic_weaponry.datagen.impl.recipe;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.myriantics.kinetic_weaponry.KWCommon;
import net.myriantics.kinetic_weaponry.recipe.generic_cloning.GenericCloningRecipe;
import net.myriantics.kinetic_weaponry.recipe.stored_enchantment_reclamation.StoredEnchantmentReclamationRecipe;
import net.myriantics.kinetic_weaponry.registry.item.KWItems;
import net.myriantics.kinetic_weaponry.tag.KWItemTags;
import net.myriantics.myrror.datagen.template.recipe.MyrrorRecipeProvider;
import net.myriantics.myrror.datagen.template.recipe.providers.CraftingRecipeProvider;

import java.util.List;

public class KWCraftingRecipeProvider extends CraftingRecipeProvider {
    public KWCraftingRecipeProvider(MyrrorRecipeProvider provider, RecipeOutput output) {
        super(provider, output);
    }

    @Override
    protected void generateRecipes() {
        acceptRecipe(KWCommon.locate("special/guidebook_enchant_reclamation"), new StoredEnchantmentReclamationRecipe(Ingredient.of(KWItems.GUIDEBOOK.value()), new ItemStack(Items.ENCHANTED_BOOK), new ItemStack(Items.BOOK), CraftingBookCategory.MISC));
        acceptRecipe(KWCommon.locate("special/guidebook_cloning"), new GenericCloningRecipe(Ingredient.of(KWItems.GUIDEBOOK.value()), List.of(Ingredient.of(Items.WRITABLE_BOOK)), HolderSet.empty(), CraftingBookCategory.MISC));
        add2x2PackingUnpackingRecipes(KWItems.TRIAL_WEAVE.value(), KWItems.TRIAL_TWINE.value(), craftingBuilder -> craftingBuilder);
        add2x2UnpackingRecipe(
                Ingredient.of(KWItems.CRIMSON_TRIAL_WEAVE.value()),
                KWItems.TRIAL_TWINE.value(),
                shapelessBuilder -> shapelessBuilder
                        .category(CraftingBookCategory.MISC)
        );
        addShapedCraftingRecipe(
                new String[] {
                        "BWB",
                        " H ",
                        "ICI"
                },
                new ItemStack(KWItems.OMINOUS_ANVIL),
                builder -> builder
                        .associate('B', Items.IRON_BLOCK)
                        .associate('W', KWItems.CRIMSON_TRIAL_WEAVE.value())
                        .associate('H', Items.HEAVY_CORE)
                        .associate('I', Items.IRON_INGOT)
                        .associate('C', Items.CHISELED_COPPER)
                        .category(CraftingBookCategory.REDSTONE)
        );
        addShapedCraftingRecipe(
                new String[] {
                        " R ",
                        "RWR",
                        " R "
                },
                new ItemStack(KWItems.CRIMSON_TRIAL_WEAVE),
                shapedBuilder -> shapedBuilder
                        .associate('R', Items.REDSTONE)
                        .associate('W', KWItems.TRIAL_WEAVE.value())
                        .category(CraftingBookCategory.REDSTONE)
        );
        addShapedCraftingRecipe(
                new String[] {
                        "CBT",
                        "B T",
                        "HBT"
                },
                new ItemStack(KWItems.KINETIC_SHORTBOW),
                builder -> builder
                        .associate('C', KWItemTags.HEAT_SINKS)
                        .associate('T', KWItems.TRIAL_TWINE.value())
                        .associate('H', Items.HEAVY_CORE)
                        .associate('B', Items.BREEZE_ROD)
                        .category(CraftingBookCategory.EQUIPMENT)
        );
        addShapedCraftingRecipe(
                new String[] {
                        "DHD",
                        "DCD",
                        "DBD"
                },
                new ItemStack(KWItems.KINETIC_INTERFACE_RAIL, 6),
                builder -> builder
                        .associate('D', Items.DETECTOR_RAIL)
                        .associate('H', Items.HEAVY_CORE)
                        .associate('C', Items.CHISELED_COPPER)
                        .associate('B', Items.BREEZE_ROD)
        );
        addShapelessCraftingRecipe(
                new ItemStack(KWItems.KINETIC_CHARGING_BUS_MINECART),
                shapelessBuilder -> shapelessBuilder
                        .requires(KWItems.KINETIC_CHARGING_BUS.value())
                        .requires(Items.MINECART)
                        .category(CraftingBookCategory.REDSTONE)
        );
        addKineticCrossbowRecipe(Items.CHISELED_COPPER);
        addKineticCrossbowRecipe(Items.WAXED_CHISELED_COPPER);
        addKineticDetonatorRecipe(KWItems.KINETIC_DETONATOR, Items.CHISELED_COPPER);
        addKineticDetonatorRecipe(KWItems.KINETIC_DETONATOR,  Items.WAXED_CHISELED_COPPER);
        addKineticPulverizerRecipe(KWItems.KINETIC_PULVERIZER.value(), Items.CHISELED_COPPER);
        addKineticPulverizerRecipe(KWItems.KINETIC_PULVERIZER.value(), Items.WAXED_CHISELED_COPPER);
        addKineticChargingBusRecipe(KWItems.KINETIC_CHARGING_BUS, Items.CHISELED_COPPER);
        addKineticChargingBusRecipe(KWItems.KINETIC_CHARGING_BUS, Items.WAXED_CHISELED_COPPER);
        addKineticRetentionBacktankRecipe(KWItems.KINETIC_RETENTION_BACKTANK, Items.COPPER_BULB);
        addKineticRetentionBacktankRecipe(KWItems.KINETIC_RETENTION_BACKTANK, Items.WAXED_COPPER_BULB);
        addKineticRetentionHeadgearRecipe(KWItems.KINETIC_RETENTION_HEADGEAR, Items.COPPER_BULB);
        addKineticRetentionHeadgearRecipe(KWItems.KINETIC_RETENTION_HEADGEAR, Items.WAXED_COPPER_BULB);
        addCrossbowBoltRecipe(Items.BLAZE_ROD, Items.GOLD_INGOT, KWItems.BLAZING_BOLT.value());
        addCrossbowBoltRecipe(Items.BREEZE_ROD, Items.COPPER_INGOT, KWItems.BREEZY_BOLT.value());
        addCrossbowBoltRecipe(Items.FISHING_ROD, Items.IRON_INGOT, KWItems.BAIT_BOLT.value());
        addCrossbowBoltRecipe(Items.END_ROD, Items.DIAMOND, KWItems.ABYSSAL_BOLT.value());
        addCrossbowBoltRecipe(Items.LIGHTNING_ROD, Items.QUARTZ, KWItems.ZAP_BOLT.value());
    }

    protected void addCrossbowBoltRecipe(Item rodItem, Item pointItem, Item outputItem) {
        addShapedCraftingRecipe(
                new String[] {
                        "P",
                        "R"
                },
                new ItemStack(outputItem, 4),
                builder -> builder
                        .associate('R', rodItem)
                        .associate('P', pointItem)
                        .category(CraftingBookCategory.EQUIPMENT)
                        .group("kinetic_weaponry/crossbow_bolts")
        );
    }

    private void addKineticCrossbowRecipe(Item chiseledBlock) {
        addShapedCraftingRecipe(
                new String[] {
                        "BHB",
                        "TCT",
                        " c "
                },
                new ItemStack(KWItems.KINETIC_CROSSBOW),
                builder -> builder
                        .associate('B', Items.BREEZE_ROD)
                        .associate('T', KWItems.TRIAL_TWINE.value())
                        .associate('H', Items.HEAVY_CORE)
                        .associate('C', chiseledBlock)
                        .associate('c', Items.COPPER_INGOT)
                        .category(CraftingBookCategory.EQUIPMENT)
        );
    }

    private void addKineticRetentionHeadgearRecipe(Holder<Item> result, Item bulb) {
        addShapedCraftingRecipe(
                new String[]{
                        "CHI",
                        "IWB",
                        "   "
                },
                new ItemStack(result),
                builder -> builder
                        .associate('H', Items.HEAVY_CORE)
                        .associate('W', KWItems.TRIAL_WEAVE.value())
                        .associate('B', Items.BREEZE_ROD)
                        .associate('I', Items.COPPER_INGOT)
                        .associate('C', bulb)
                        .category(CraftingBookCategory.EQUIPMENT)
        );
    }

    private void addKineticRetentionBacktankRecipe(Holder<Item> result, Item bulb) {
        addShapedCraftingRecipe(
                new String[]{
                        "IHI",
                        "BWB",
                        " C "
                },
                new ItemStack(result),
                builder -> builder
                        .associate('H', Items.HEAVY_CORE)
                        .associate('W', KWItems.TRIAL_WEAVE.value())
                        .associate('B', Items.BREEZE_ROD)
                        .associate('I', Items.COPPER_INGOT)
                        .associate('C', bulb)
                        .category(CraftingBookCategory.EQUIPMENT)
        );
    }

    private void addKineticChargingBusRecipe(Holder<Item> result, Item chiseledBlock) {
        addShapedCraftingRecipe(
                new String[]{
                        "IHI",
                        "RWR",
                        "ICI"
                },
                new ItemStack(result),
                builder -> builder
                        .associate('I', Items.COPPER_INGOT)
                        .associate('R', Items.BREEZE_ROD)
                        .associate('W', KWItems.TRIAL_WEAVE.value())
                        .associate('H', Items.HEAVY_CORE)
                        .associate('C', chiseledBlock)
                        .category(CraftingBookCategory.REDSTONE)
        );
    }

    private void addKineticPulverizerRecipe(Item result, Item chiseledCopperBlock) {
        this.addShapedCraftingRecipe(
                new String[] {
                        "HC",
                        "WP",
                },
                new ItemStack(result),
                builder -> builder
                        .associate('C', chiseledCopperBlock)
                        .associate('H', Items.HEAVY_CORE)
                        .associate('P', Items.PISTON)
                        .associate('W', KWItems.TRIAL_WEAVE.value())
                        .category(CraftingBookCategory.REDSTONE)
        );
    }

    private void addKineticDetonatorRecipe(Holder<Item> result, Item chiseledBlock) {
        addShapedCraftingRecipe(
                new String[]{
                        "IHI",
                        "RMR",
                        "ICI"
                },
                new ItemStack(result),
                builder -> builder
                        .associate('I', Items.COPPER_INGOT)
                        .associate('R', Items.BREEZE_ROD)
                        .associate('H', Items.HEAVY_CORE)
                        .associate('M', Items.TNT_MINECART)
                        .associate('C', chiseledBlock)
                        .category(CraftingBookCategory.REDSTONE)
        );
    }
}
