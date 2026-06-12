package me.fukudck.vex.datagen;

import me.fukudck.vex.registries.VExBlocks;
import me.fukudck.vex.registries.VExItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.level.ItemLike;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class VExRecipeProvider extends FabricRecipeProvider {
    public VExRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        return new RecipeProvider(registries, output) {
            @Override
            public void buildRecipes() {
                //them cong thuc o day
                List<ItemLike> FLOURITE_SMELTABLES = List.of(VExItems.RAW_FLUORITE, VExBlocks.RAW_FLUORITE_BLOCK);

                oreSmelting(FLOURITE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.BLOCKS, VExItems.FLUORITE, 0.25f, 200, "fluorite");
                oreBlasting(FLOURITE_SMELTABLES, RecipeCategory.MISC, CookingBookCategory.BLOCKS, VExItems.FLUORITE, 0.25f, 100, "fluorite");

                nineBlockStorageRecipes(RecipeCategory.MISC, VExItems.FLUORITE, RecipeCategory.BUILDING_BLOCKS, VExBlocks.FLUORITE_BLOCK);

                shaped(RecipeCategory.MISC, VExBlocks.RAW_FLUORITE_BLOCK)
                        .pattern("RRR")
                        .pattern("RRR")
                        .pattern("RRR")
                        .define('R', VExItems.RAW_FLUORITE)
                        .unlockedBy(getHasName(VExItems.RAW_FLUORITE), has(VExItems.RAW_FLUORITE))
                        .group("fluorite")
                        .save(output);

                shapeless(RecipeCategory.MISC, VExItems.RAW_FLUORITE, 9)
                        .requires(VExBlocks.RAW_FLUORITE_BLOCK)
                        .unlockedBy(getHasName(VExBlocks.RAW_FLUORITE_BLOCK), has(VExBlocks.RAW_FLUORITE_BLOCK))
                        .group("fluorite")
                        .save(output);

                shaped(RecipeCategory.MISC, VExItems.CHIMERIC_EYE)
                        .pattern(" A ")
                        .pattern("TEH")
                        .pattern(" R ")
                        .define('A', Items.ARMADILLO_SCUTE)
                        .define('T', Items.TURTLE_SCUTE)
                        .define('E', Items.ENDER_EYE)
                        .define('H', Items.GOAT_HORN)
                        .define('R', Items.RABBIT_HIDE)
                        .unlockedBy(getHasName(Items.ARMADILLO_SCUTE), has(Items.ARMADILLO_SCUTE))
                        .unlockedBy(getHasName(Items.TURTLE_SCUTE), has(Items.TURTLE_SCUTE))
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.GOAT_HORN), has(Items.GOAT_HORN))
                        .unlockedBy(getHasName(Items.RABBIT_HIDE), has(Items.RABBIT_HIDE))
                        .group("eye")
                        .save(output);
                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.ANDESITE_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.ANDESITE)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.COPPER_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.COPPER_BLOCK)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.DEEPSLATE_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.COBBLED_DEEPSLATE)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.MOSSY_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.MOSSY_STONE_BRICKS)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.NETHER_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.NETHER_BRICKS)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.PRISMARINE_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.PRISMARINE_BRICKS)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.QUARTZ_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.QUARTZ_BLOCK)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.RED_SAND_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.RED_SANDSTONE)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.SAND_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.SANDSTONE)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);

                shaped(RecipeCategory.TRANSPORTATION, VExBlocks.TUFF_WAYSTONE.asItem())
                        .pattern(" E ")
                        .pattern("ALA")
                        .pattern("SSS")
                        .define('S', Items.TUFF)
                        .define('E', Items.ENDER_EYE)
                        .define('A', Items.AMETHYST_SHARD)
                        .define('L', Items.LODESTONE)
                        .unlockedBy(getHasName(Items.ENDER_EYE), has(Items.ENDER_EYE))
                        .unlockedBy(getHasName(Items.LODESTONE), has(Items.LODESTONE))
                        .unlockedBy(getHasName(Items.ENDER_PEARL), has(Items.ENDER_PEARL))
                        .group("waystones")
                        .save(output);



                shaped(RecipeCategory.MISC, VExItems.WITHERED_EYE)
                        .pattern("SSS")
                        .pattern("SNS")
                        .pattern("SSS")
                        .define('S', Items.SNOWBALL)
                        .define('N', Items.NETHER_STAR)
                        .unlockedBy(getHasName(Items.SNOWBALL), has(Items.SNOWBALL))
                        .unlockedBy(getHasName(Items.NETHER_STAR), has(Items.NETHER_STAR))
                        .group("eye")
                        .save(output);

            }
        };
    }



    @Override
    public String getName() {
        return "VEx Recipes";
    }
}
