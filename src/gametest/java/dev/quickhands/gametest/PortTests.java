package dev.quickhands.gametest;

import static dev.quickhands.gametest.TestSupport.container;
import static dev.quickhands.gametest.TestSupport.done;
import static dev.quickhands.gametest.TestSupport.empty;
import static dev.quickhands.gametest.TestSupport.equal;
import static dev.quickhands.gametest.TestSupport.furnace;
import static dev.quickhands.gametest.TestSupport.named;
import static dev.quickhands.gametest.TestSupport.outputs;
import static dev.quickhands.gametest.TestSupport.player;
import static dev.quickhands.gametest.TestSupport.slot;

import dev.quickhands.item.ContainerPort;
import dev.quickhands.item.FurnacePort;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.AABB;

/** Putting items into, and taking them out of, one furnace or container. */
final class PortTests {
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private PortTests() {
    }

    static void addTo(Map<String, Consumer<GameTestHelper>> tests) {
        tests.put("furnace_coal_goes_to_fuel", helper -> {
            var furnace = furnace(helper, POS);
            ItemStack coal = new ItemStack(Items.COAL, 9);
            equal(helper, new FurnacePort(furnace).insert(coal, 5, false), 5, "moved");
            slot(helper, furnace, 1, Items.COAL, 5);
            empty(helper, furnace, 0);
            equal(helper, coal.getCount(), 9, "the stack passed in");
            helper.succeed();
        });
        tests.put("furnace_iron_goes_to_input", helper -> {
            var furnace = furnace(helper, POS);
            equal(helper, new FurnacePort(furnace).insert(new ItemStack(Items.RAW_IRON, 5), 5, false), 5, "moved");
            slot(helper, furnace, 0, Items.RAW_IRON, 5);
            empty(helper, furnace, 1);
            helper.succeed();
        });
        tests.put("furnace_logs_to_fuel_unless_forced", helper -> {
            var furnace = furnace(helper, POS);
            ItemStack logs = new ItemStack(Items.OAK_LOG, 8);
            equal(helper, new FurnacePort(furnace).insert(logs, 4, false), 4, "moved");
            slot(helper, furnace, 1, Items.OAK_LOG, 4);
            empty(helper, furnace, 0);
            equal(helper, new FurnacePort(furnace).insert(logs, 4, true), 4, "moved when forced");
            slot(helper, furnace, 0, Items.OAK_LOG, 4);
            slot(helper, furnace, 1, Items.OAK_LOG, 4);
            helper.succeed();
        });
        tests.put("furnace_takes_only_what_it_can_smelt", helper -> {
            var furnace = furnace(helper, POS);
            for (Item item : List.of(Items.IRON_INGOT, Items.DIRT, Items.IRON_BLOCK, Items.FURNACE)) {
                equal(helper, new FurnacePort(furnace).insert(new ItemStack(item, 5), 5, false), 0, "moved of " + item);
            }
            // Burns, but does not smelt into anything.
            equal(helper, new FurnacePort(furnace).insert(new ItemStack(Items.COAL, 5), 5, true), 0, "coal forced into the input");
            empty(helper, furnace, 0);
            empty(helper, furnace, 1);
            equal(helper, new FurnacePort(furnace).insert(new ItemStack(Items.SAND, 5), 5, false), 5, "sand moved");
            helper.succeed();
        });
        tests.put("blast_furnace_and_smoker_have_their_own_recipes", helper -> {
            var blast = new FurnacePort((AbstractFurnaceBlockEntity) container(helper, POS, Blocks.BLAST_FURNACE));
            var smoker = new FurnacePort((AbstractFurnaceBlockEntity) container(helper, POS.east(), Blocks.SMOKER));
            equal(helper, blast.insert(new ItemStack(Items.BEEF, 5), 5, false), 0, "beef into the blast furnace");
            equal(helper, blast.insert(new ItemStack(Items.SAND, 5), 5, false), 0, "sand into the blast furnace");
            equal(helper, blast.insert(new ItemStack(Items.RAW_IRON, 5), 5, false), 5, "iron into the blast furnace");
            equal(helper, smoker.insert(new ItemStack(Items.RAW_IRON, 5), 5, false), 0, "iron into the smoker");
            equal(helper, smoker.insert(new ItemStack(Items.BEEF, 5), 5, false), 5, "beef into the smoker");
            helper.succeed();
        });
        tests.put("furnace_other_ore_refused", helper -> {
            var furnace = furnace(helper, POS);
            furnace.setItem(0, new ItemStack(Items.RAW_GOLD, 3));
            equal(helper, new FurnacePort(furnace).insert(new ItemStack(Items.RAW_IRON, 5), 5, false), 0, "moved");
            slot(helper, furnace, 0, Items.RAW_GOLD, 3);
            helper.succeed();
        });
        tests.put("furnace_nearly_full", helper -> {
            var furnace = furnace(helper, POS);
            furnace.setItem(0, new ItemStack(Items.RAW_IRON, 62));
            equal(helper, new FurnacePort(furnace).insert(new ItemStack(Items.RAW_IRON, 5), 5, false), 2, "moved");
            slot(helper, furnace, 0, Items.RAW_IRON, 64);
            helper.succeed();
        });
        tests.put("furnace_named_item_kept_apart", helper -> {
            var furnace = furnace(helper, POS);
            furnace.setItem(0, new ItemStack(Items.RAW_IRON, 1));
            ItemStack special = named(Items.RAW_IRON, 5, "Special");
            equal(helper, new FurnacePort(furnace).insert(special, 5, false), 0, "moved onto plain iron");
            furnace.setItem(0, ItemStack.EMPTY);
            equal(helper, new FurnacePort(furnace).insert(special, 5, false), 5, "moved into an empty furnace");
            equal(helper, furnace.getItem(0).get(DataComponents.CUSTOM_NAME), special.get(DataComponents.CUSTOM_NAME), "name");
            helper.succeed();
        });
        tests.put("furnace_collect_gives_output_and_xp", helper -> {
            var furnace = furnace(helper, POS);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            furnace.setItem(0, new ItemStack(Items.RAW_IRON, 3));
            furnace.setItem(1, new ItemStack(Items.COAL, 2));
            furnace.setItem(2, new ItemStack(Items.IRON_INGOT, 8));
            var recipe = helper.getLevel().recipeAccess().byKey(ResourceKey.create(Registries.RECIPE,
                    Identifier.withDefaultNamespace("iron_ingot_from_smelting_raw_iron"))).orElseThrow();
            // 8 at 0.7 experience each is at least 5 points, so an orb always appears.
            for (int i = 0; i < 8; i++) {
                furnace.setRecipeUsed(recipe);
            }
            List<ItemStack> taken = outputs(new FurnacePort(furnace), player);
            equal(helper, taken.size(), 1, "stacks taken");
            helper.assertTrue(taken.getFirst().is(Items.IRON_INGOT) && taken.getFirst().getCount() == 8, "took " + taken);
            slot(helper, furnace, 0, Items.RAW_IRON, 3);
            slot(helper, furnace, 1, Items.COAL, 2);
            empty(helper, furnace, 2);
            var orbs = helper.getLevel().getEntitiesOfClass(ExperienceOrb.class, new AABB(player.blockPosition()).inflate(3));
            helper.assertTrue(!orbs.isEmpty() || player.totalExperience > 0, "no experience was given");
            helper.assertTrue(outputs(new FurnacePort(furnace), player).isEmpty(), "an empty output gave something");
            done(helper, player);
        });
        tests.put("chest_tops_up_first", helper -> {
            var chest = container(helper, POS, Blocks.CHEST);
            chest.setItem(5, new ItemStack(Items.COAL, 60));
            equal(helper, new ContainerPort(chest, true).insert(new ItemStack(Items.COAL, 10), 10, false), 10, "moved");
            slot(helper, chest, 5, Items.COAL, 64);
            slot(helper, chest, 0, Items.COAL, 6);
            helper.succeed();
        });
        tests.put("chest_never_collected", helper -> {
            var chest = container(helper, POS, Blocks.CHEST);
            ServerPlayer player = player(helper, new BlockPos(4, 1, 4), GameType.SURVIVAL);
            for (int i = 0; i < chest.getContainerSize(); i++) {
                chest.setItem(i, new ItemStack(Items.DIRT, 64));
            }
            helper.assertTrue(outputs(new ContainerPort(chest, true), player).isEmpty(), "a chest gave something");
            for (int i = 0; i < chest.getContainerSize(); i++) {
                slot(helper, chest, i, Items.DIRT, 64);
            }
            done(helper, player);
        });
        tests.put("shulker_refuses_shulker", helper -> {
            var box = container(helper, POS, Blocks.SHULKER_BOX);
            equal(helper, new ContainerPort(box, true).insert(new ItemStack(Items.SHULKER_BOX), 1, false), 0, "moved");
            equal(helper, new ContainerPort(box, true).insert(new ItemStack(Items.DIRT), 1, false), 1, "dirt moved");
            helper.succeed();
        });
    }
}
