package io.github.rcneg.compositematerial.common.items.magicitems;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResolvePotion extends MagicItems {
    public ResolvePotion(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack resultItem(ItemStack item){
        if(item.getItem() instanceof PotionItem) {
            ItemStack newPotion = item.copy();
            List<MobEffectInstance> meis = PotionUtils.getMobEffects(newPotion);

            if(meis.size() < 2) return ItemStack.EMPTY;

            int color = PotionUtils.getColor(item);
            if (!meis.isEmpty()) {
                meis.remove(0);
                PotionUtils.setPotion(newPotion, Potions.EMPTY);
                PotionUtils.setCustomEffects(newPotion, meis);
                CompoundTag tag = newPotion.getOrCreateTag();
                tag.putInt("CustomPotionColor", color);
                return !meis.isEmpty() ? newPotion : ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extraResultItem(ItemStack item){
        if(item.getItem() instanceof PotionItem) {
            ItemStack newPotion = item.copy();
            List<MobEffectInstance> meis = PotionUtils.getMobEffects(newPotion);

            if(meis.size() < 2) return ItemStack.EMPTY;

            List<MobEffectInstance> newEffects = new ArrayList<>();
            newEffects.add(meis.get(0));
            PotionUtils.setPotion(newPotion, Potions.EMPTY);
            PotionUtils.setCustomEffects(newPotion, newEffects);
            CompoundTag tag = newPotion.getOrCreateTag();
            tag.putInt("CustomPotionColor", meis.get(0).getEffect().getColor());
            return !newEffects.isEmpty() ? newPotion : ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }
}
