package io.github.rcneg.compositematerial.common.items.totems;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface TotemItems {
    default ItemStack getConsumedTotemItem(ItemStack stack, LivingEntity livingEntity){
        return ItemStack.EMPTY;
    }
}
