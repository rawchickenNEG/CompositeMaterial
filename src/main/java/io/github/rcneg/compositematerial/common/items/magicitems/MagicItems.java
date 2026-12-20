package io.github.rcneg.compositematerial.common.items.magicitems;

import io.github.rcneg.compositematerial.common.config.Config;
import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import io.github.rcneg.compositematerial.common.items.TippedItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.items.ItemHandlerHelper;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class MagicItems extends TippedItems {
    public MagicItems(Properties p_41383_) {
        super(p_41383_);
    }

    public ItemStack resultItem(ItemStack item){
        return ItemStack.EMPTY;
    }

    public ItemStack resultItemNeedStack(ItemStack item, ItemStack self){
        return ItemStack.EMPTY;
    }

    public ItemStack extraResultItem(ItemStack item){
        return ItemStack.EMPTY;
    }

    public SoundEvent applyingSound(){
        return SoundEvents.EVOKER_CAST_SPELL;
    }

    public boolean shouldApplyByStack(){
        return true;
    }

    public boolean overrideStackedOnOther(ItemStack magicItem, Slot slot, ClickAction p_150735_, Player player) {
        if (p_150735_ == ClickAction.SECONDARY) {
            ItemStack appliedItem = slot.getItem();
            if(appliedItem.getCount() == 1 && this.extraResultItem(appliedItem).isEmpty() && this.shouldApplyByStack()){
                ItemStack resultItem = this.resultItem(appliedItem);
                if(!resultItem.isEmpty() && !resultItem.is(ItemRegistry.MAGIC_ITEM_RESULT_DUMMY.get()) ){
                    slot.set(resultItem);
                    player.level().playSound(player, player.getOnPos(), applyingSound(), SoundSource.PLAYERS);
                    if (!player.getAbilities().instabuild) {
                        magicItem.shrink(1);
                    }
                    return true;
                }
            }
        }
        return false;
    }
}
