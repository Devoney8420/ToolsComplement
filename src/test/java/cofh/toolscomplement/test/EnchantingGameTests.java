package cofh.toolscomplement.test;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("tools_complement_tests")
@PrefixGameTestTemplate(false)
public final class EnchantingGameTests {

    @GameTest(template = "enchanting")
    public static void everyToolAndArmorPieceGetsTableOffers(GameTestHelper test) {

        var enchantments = test.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var table = enchantments.getTag(EnchantmentTags.IN_ENCHANTING_TABLE).orElseThrow();
        var random = RandomSource.create(42);
        int itemsChecked = 0;

        for (var entry : BuiltInRegistries.ITEM.entrySet()) {
            var id = entry.getKey().location();
            if (!id.getNamespace().equals("tools_complement")) {
                continue;
            }
            var stack = new ItemStack(entry.getValue());
            test.assertTrue(stack.isEnchantable(), id + " should be enchantable");
            test.assertTrue(stack.getEnchantmentValue() > 0, id + " should have positive enchantability");
            var category = id.getPath().substring(id.getPath().lastIndexOf('_') + 1);
            var representative = switch (category) {
                case "helmet" -> Enchantments.RESPIRATION;
                case "chestplate", "leggings" -> Enchantments.PROTECTION;
                case "boots" -> Enchantments.FEATHER_FALLING;
                case "sword", "knife" -> Enchantments.SHARPNESS;
                case "axe", "hoe", "hammer", "pickaxe", "excavator", "shovel", "sickle" -> Enchantments.EFFICIENCY;
                default -> throw new IllegalStateException("Unexpected Tool's Complement item " + id);
            };
            test.assertTrue(enchantments.getHolderOrThrow(representative).value().isPrimaryItem(stack),
                    id + " should be eligible for " + representative.location() + " at a table");
            test.assertTrue(enchantments.getHolderOrThrow(Enchantments.MENDING).value().isSupportedItem(stack),
                    id + " should support a Mending book");
            int cost = EnchantmentHelper.getEnchantmentCost(random, 2, 15, stack);
            var offers = EnchantmentHelper.selectEnchantment(random, stack, cost, table.stream());
            test.assertTrue(!offers.isEmpty(), id + " should get a level-30 table offer");
            itemsChecked++;
        }

        test.assertTrue(itemsChecked == 133, "Expected 133 Tool's Complement items, found " + itemsChecked);
        test.succeed();
    }

}
