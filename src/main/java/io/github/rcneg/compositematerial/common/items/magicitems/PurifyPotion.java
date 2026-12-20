package io.github.rcneg.compositematerial.common.items.magicitems;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;

import java.util.ArrayList;
import java.util.List;

public class PurifyPotion extends MagicItems {
    public PurifyPotion(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack resultItem(ItemStack item){
        if(item.getItem() instanceof PotionItem) {
            ItemStack newPotion = item.copy();
            List<MobEffectInstance> meis = PotionUtils.getMobEffects(newPotion);
            int color = PotionUtils.getColor(item);
            if (!meis.isEmpty()) {
                List<MobEffectInstance> newEffects = new ArrayList<>();
                for (MobEffectInstance mei : meis) {
                    if (mei.getEffect().getCategory()== MobEffectCategory.BENEFICIAL){
                        newEffects.add(mei);
                    }
                }
                PotionUtils.setPotion(newPotion, Potions.EMPTY);
                PotionUtils.setCustomEffects(newPotion, newEffects);
                CompoundTag tag = newPotion.getOrCreateTag();
                tag.putInt("CustomPotionColor", color);
                return !newEffects.isEmpty() ? newPotion : ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }
}
