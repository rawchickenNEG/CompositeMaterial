package io.github.rcneg.compositematerial.common.items.magicitems;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Map;

public class SepachantedBook extends MagicItems {
    public SepachantedBook(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack resultItem(ItemStack item) {
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(item);
        if (enchantments.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Enchantment enchantment = enchantments.keySet().iterator().next();
        enchantments.remove(enchantment);
        ItemStack result = item.copy();
        if (item.is(Items.ENCHANTED_BOOK)) {
            result.removeTagKey("StoredEnchantments");
            if (enchantments.isEmpty()) {
                result = new ItemStack(Items.BOOK);
            }
        }
        EnchantmentHelper.setEnchantments(enchantments, result);
        return result;
    }

    @Override
    public ItemStack extraResultItem(ItemStack item) {
        Map<Enchantment, Integer> enchantments = EnchantmentHelper.getEnchantments(item);
        if (enchantments.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Map.Entry<Enchantment, Integer> entry = enchantments.entrySet().iterator().next();
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.setEnchantments(Map.of(entry.getKey(), entry.getValue()), book);
        return book;
    }
}
