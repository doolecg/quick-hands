package dev.quickhands.item;

import dev.quickhands.mixin.FurnaceRecipesAccessor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;

/** Whether a furnace has a recipe for an item. Its slot does not ask: by the game's own rules anything may lie in it. */
final class Smelting {
    private Smelting() {
    }

    static boolean accepts(AbstractFurnaceBlockEntity furnace, ItemStack stack) {
        if (furnace.getLevel() instanceof ServerLevel level) {
            return ((FurnaceRecipesAccessor) furnace).quickhands$recipes().getRecipeFor(new SingleRecipeInput(stack), level).isPresent();
        }
        // A client only knows the inputs of the game's own three. For any other furnace the server decides.
        ResourceKey<RecipePropertySet> inputs = switch (furnace) {
            case BlastFurnaceBlockEntity blast -> RecipePropertySet.BLAST_FURNACE_INPUT;
            case SmokerBlockEntity smoker -> RecipePropertySet.SMOKER_INPUT;
            case FurnaceBlockEntity plain -> RecipePropertySet.FURNACE_INPUT;
            default -> null;
        };
        return inputs == null || furnace.getLevel().recipeAccess().propertySet(inputs).test(stack);
    }
}
