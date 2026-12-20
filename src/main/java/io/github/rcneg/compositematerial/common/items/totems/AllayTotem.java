package io.github.rcneg.compositematerial.common.items.totems;

import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import io.github.rcneg.compositematerial.common.items.TippedItems;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class AllayTotem extends TippedItems {
    public AllayTotem(Properties p_41383_) {
        super(p_41383_);
    }

    public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
        if (entity instanceof Player player && (player.getMainHandItem().is(ItemRegistry.ALLAY_TOTEM.get()) || player.getOffhandItem().is(ItemRegistry.ALLAY_TOTEM.get()))){
            if(!player.isCreative() && !player.isSpectator()){
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        }
    }
}
