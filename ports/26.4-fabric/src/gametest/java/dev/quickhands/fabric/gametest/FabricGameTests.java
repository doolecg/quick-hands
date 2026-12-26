package dev.quickhands.fabric.gametest;

import dev.quickhands.gametest.QuickHandsGameTests;
import java.util.Set;
import java.util.TreeSet;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

/** Fabric finds tests by annotated method, so each shared test has a method of the same name here. */
public final class FabricGameTests {
    private static final String EMPTY = "quickhands_test:empty";

    @GameTest
    public void every_shared_test_is_listed(GameTestHelper helper) {
        Set<String> missing = new TreeSet<>(QuickHandsGameTests.ALL.keySet());
        for (var method : FabricGameTests.class.getDeclaredMethods()) {
            missing.remove(method.getName());
        }
        helper.assertTrue(missing.isEmpty(), "Not listed in FabricGameTests: " + missing);
        helper.succeed();
    }

    private static void run(String name, GameTestHelper helper) {
        QuickHandsGameTests.ALL.get(name).accept(helper);
    }

    // Shared tests
    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void harness_runs(GameTestHelper helper) {
        run("harness_runs", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_coal_goes_to_fuel(GameTestHelper helper) {
        run("furnace_coal_goes_to_fuel", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_iron_goes_to_input(GameTestHelper helper) {
        run("furnace_iron_goes_to_input", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_logs_to_fuel_unless_forced(GameTestHelper helper) {
        run("furnace_logs_to_fuel_unless_forced", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_takes_only_what_it_can_smelt(GameTestHelper helper) {
        run("furnace_takes_only_what_it_can_smelt", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void blast_furnace_and_smoker_have_their_own_recipes(GameTestHelper helper) {
        run("blast_furnace_and_smoker_have_their_own_recipes", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_other_ore_refused(GameTestHelper helper) {
        run("furnace_other_ore_refused", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_nearly_full(GameTestHelper helper) {
        run("furnace_nearly_full", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_named_item_kept_apart(GameTestHelper helper) {
        run("furnace_named_item_kept_apart", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void furnace_collect_gives_output_and_xp(GameTestHelper helper) {
        run("furnace_collect_gives_output_and_xp", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void chest_tops_up_first(GameTestHelper helper) {
        run("chest_tops_up_first", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void chest_never_collected(GameTestHelper helper) {
        run("chest_never_collected", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void shulker_refuses_shulker(GameTestHelper helper) {
        run("shulker_refuses_shulker", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_coal_goes_to_fuel_slot(GameTestHelper helper) {
        run("machine_coal_goes_to_fuel_slot", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void food_slot_is_not_a_fuel_slot(GameTestHelper helper) {
        run("food_slot_is_not_a_fuel_slot", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_logs_prefer_fuel_slot(GameTestHelper helper) {
        run("machine_logs_prefer_fuel_slot", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_forced_logs_go_to_input(GameTestHelper helper) {
        run("machine_forced_logs_go_to_input", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_iron_goes_to_input(GameTestHelper helper) {
        run("machine_iron_goes_to_input", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_collects_only_output(GameTestHelper helper) {
        run("machine_collects_only_output", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_sided_only(GameTestHelper helper) {
        run("machine_sided_only", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_full_storage_is_not_output(GameTestHelper helper) {
        run("machine_full_storage_is_not_output", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void storage_with_an_output_side_is_not_output(GameTestHelper helper) {
        run("storage_with_an_output_side_is_not_output", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_output_that_is_also_an_ingredient(GameTestHelper helper) {
        run("machine_output_that_is_also_an_ingredient", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void menu_decides_what_goes_in(GameTestHelper helper) {
        run("menu_decides_what_goes_in", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void menu_decides_what_comes_out(GameTestHelper helper) {
        run("menu_decides_what_comes_out", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void closed_machine_is_filled_by_hand(GameTestHelper helper) {
        run("closed_machine_is_filled_by_hand", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void closed_machine_is_emptied_by_hand(GameTestHelper helper) {
        run("closed_machine_is_emptied_by_hand", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void upgrade_is_not_taken_by_hand(GameTestHelper helper) {
        run("upgrade_is_not_taken_by_hand", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void silo_with_a_window_is_storage(GameTestHelper helper) {
        run("silo_with_a_window_is_storage", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void container_machine_follows_its_menu(GameTestHelper helper) {
        run("container_machine_follows_its_menu", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void broken_menu_is_ignored(GameTestHelper helper) {
        run("broken_menu_is_ignored", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void block_without_items_is_no_machine(GameTestHelper helper) {
        run("block_without_items_is_no_machine", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_ten_over_four(GameTestHelper helper) {
        run("split_ten_over_four", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_follows_touch_order(GameTestHelper helper) {
        run("split_follows_touch_order", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_three_over_five(GameTestHelper helper) {
        run("split_three_over_five", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_overflow_returns(GameTestHelper helper) {
        run("split_overflow_returns", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_other_ore_passes_share_on(GameTestHelper helper) {
        run("split_other_ore_passes_share_on", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_skips_what_cannot_smelt_it(GameTestHelper helper) {
        run("split_skips_what_cannot_smelt_it", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_leftover_stays_in_hand(GameTestHelper helper) {
        run("split_leftover_stays_in_hand", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_uses_every_stack_of_the_item(GameTestHelper helper) {
        run("split_uses_every_stack_of_the_item", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_empties_the_hand_last(GameTestHelper helper) {
        run("split_empties_the_hand_last", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void chest_takes_every_stack_of_the_item(GameTestHelper helper) {
        run("chest_takes_every_stack_of_the_item", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void forced_logs_go_to_input(GameTestHelper helper) {
        run("forced_logs_go_to_input", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void double_chest_counts_once(GameTestHelper helper) {
        run("double_chest_counts_once", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void machine_and_furnace_share(GameTestHelper helper) {
        run("machine_and_furnace_share", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void split_survives_a_broken_machine(GameTestHelper helper) {
        run("split_survives_a_broken_machine", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void collect_survives_a_broken_machine(GameTestHelper helper) {
        run("collect_survives_a_broken_machine", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void block_changed_by_a_click_listener(GameTestHelper helper) {
        run("block_changed_by_a_click_listener", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void replaced_by_another_usable_block(GameTestHelper helper) {
        run("replaced_by_another_usable_block", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void burst_after_a_stall(GameTestHelper helper) {
        run("burst_after_a_stall", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void brewing_stand_takes_one_bottle_a_slot(GameTestHelper helper) {
        run("brewing_stand_takes_one_bottle_a_slot", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void brewing_stand_blaze_powder_is_fuel_first(GameTestHelper helper) {
        run("brewing_stand_blaze_powder_is_fuel_first", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void brewing_stand_forced_powder_is_ingredient(GameTestHelper helper) {
        run("brewing_stand_forced_powder_is_ingredient", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void collect_eight(GameTestHelper helper) {
        run("collect_eight", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void collect_full_inventory_drops_survival(GameTestHelper helper) {
        run("collect_full_inventory_drops_survival", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void collect_full_inventory_drops_creative(GameTestHelper helper) {
        run("collect_full_inventory_drops_creative", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void collect_leaves_storage_alone(GameTestHelper helper) {
        run("collect_leaves_storage_alone", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void out_of_reach_touch_ignored(GameTestHelper helper) {
        run("out_of_reach_touch_ignored", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void walked_away_still_fills(GameTestHelper helper) {
        run("walked_away_still_fills", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void walked_too_far_does_not_fill(GameTestHelper helper) {
        run("walked_too_far_does_not_fill", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void broken_block_skipped(GameTestHelper helper) {
        run("broken_block_skipped", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void replaced_block_checked_again(GameTestHelper helper) {
        run("replaced_block_checked_again", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void locked_chest_skipped(GameTestHelper helper) {
        run("locked_chest_skipped", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void blocked_chest_skipped(GameTestHelper helper) {
        run("blocked_chest_skipped", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void ignored_tag_skipped(GameTestHelper helper) {
        run("ignored_tag_skipped", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void loot_chest_makes_its_loot_first(GameTestHelper helper) {
        run("loot_chest_makes_its_loot_first", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void dimension_change_forgets(GameTestHelper helper) {
        run("dimension_change_forgets", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void sweep_expires(GameTestHelper helper) {
        run("sweep_expires", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void cancel_forgets(GameTestHelper helper) {
        run("cancel_forgets", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void wrong_slot_refused(GameTestHelper helper) {
        run("wrong_slot_refused", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void creative_uses_items(GameTestHelper helper) {
        run("creative_uses_items", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void spectator_refused(GameTestHelper helper) {
        run("spectator_refused", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void refused_click_skipped(GameTestHelper helper) {
        run("refused_click_skipped", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void two_players_one_furnace(GameTestHelper helper) {
        run("two_players_one_furnace", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void take_all_empties_furnaces(GameTestHelper helper) {
        run("take_all_empties_furnaces", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void take_output_leaves_the_rest(GameTestHelper helper) {
        run("take_output_leaves_the_rest", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void take_input_leaves_the_rest(GameTestHelper helper) {
        run("take_input_leaves_the_rest", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_all_loads_furnaces(GameTestHelper helper) {
        run("put_all_loads_furnaces", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_input_uses_the_hand_first(GameTestHelper helper) {
        run("put_input_uses_the_hand_first", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_input_goes_on_with_the_next_ore(GameTestHelper helper) {
        run("put_input_goes_on_with_the_next_ore", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_fuel_spares_wood(GameTestHelper helper) {
        run("put_fuel_spares_wood", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void buttons_need_reach_and_the_right_slot(GameTestHelper helper) {
        run("buttons_need_reach_and_the_right_slot", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void take_all_from_a_chest_stops_when_full(GameTestHelper helper) {
        run("take_all_from_a_chest_stops_when_full", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_all_keeps_the_hotbar(GameTestHelper helper) {
        run("put_all_keeps_the_hotbar", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_all_keeps_the_tool_in_the_hand(GameTestHelper helper) {
        run("put_all_keeps_the_tool_in_the_hand", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_all_fills_the_next_chest(GameTestHelper helper) {
        run("put_all_fills_the_next_chest", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void take_all_only_from_what_opens(GameTestHelper helper) {
        run("take_all_only_from_what_opens", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void buttons_respect_a_refused_click(GameTestHelper helper) {
        run("buttons_respect_a_refused_click", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void take_all_from_a_brewing_stand(GameTestHelper helper) {
        run("take_all_from_a_brewing_stand", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void take_all_from_a_machine_takes_its_output(GameTestHelper helper) {
        run("take_all_from_a_machine_takes_its_output", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void put_all_into_a_machine_uses_the_hand(GameTestHelper helper) {
        run("put_all_into_a_machine_uses_the_hand", helper);
    }

    @GameTest(structure = EMPTY, maxTicks = QuickHandsGameTests.MAX_TICKS)
    public void lootr_gives_each_player_their_own_loot(GameTestHelper helper) {
        run("lootr_gives_each_player_their_own_loot", helper);
    }
}
