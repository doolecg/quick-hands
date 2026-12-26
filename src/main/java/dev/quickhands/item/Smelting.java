package dev.quickhands.item;

import dev.quickhands.mixin.FurnaceRecipesAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** Whether a furnace has a recipe for an item. Its slot does not ask: by the game's own rules anything may lie in it. */
final class Smelting {
    private Smelting() {
    }

    static boolean accepts(AbstractFurnaceBlockEntity furnace, ItemStack stack) {
        return ((FurnaceRecipesAccessor) furnace).quickhands$recipes()
                .getRecipeFor(new SingleRecipeInput(stack), furnace.getLevel()).isPresent();
    }
}
