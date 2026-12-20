package io.github.rcneg.compositematerial.common.items.magicitems;

import io.github.rcneg.compositematerial.common.items.TippedItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AncientBottle extends TippedItems {
    public AncientBottle(Properties p_41383_) {
        super(p_41383_);
    }

    public boolean overrideStackedOnOther(ItemStack magicItem, Slot slot, ClickAction p_150735_, Player player) {
        if (super.overrideStackedOnOther(magicItem, slot, p_150735_, player)) {
            return true;
        }
        if (p_150735_ == ClickAction.SECONDARY) {
            ItemStack appliedItem = slot.getItem();
            List<MobEffectInstance> meis = PotionUtils.getMobEffects(appliedItem);
            if (!meis.isEmpty() && appliedItem.getCount() == 1) {
                CompoundTag tag = magicItem.getOrCreateTag();
                if(!tag.contains("CustomPotionEffects")){
                    ListTag listTag = new ListTag();
                    for(MobEffectInstance mei : meis){
                        listTag.add(mei.save(new CompoundTag()));
                    }
                    tag.put("CustomPotionEffects", listTag);
                    player.level().playSound(player, player.getOnPos(), SoundEvents.BOTTLE_FILL_DRAGONBREATH, SoundSource.PLAYERS);
                    slot.set(ItemStack.EMPTY);
                }else{
                    ItemStack result = appliedItem.copy();
                    ListTag listTag = tag.getList("CustomPotionEffects", Tag.TAG_COMPOUND);

                    Map<MobEffect, MobEffectInstance> effectMap = new HashMap<>();
                    for (MobEffectInstance mei : meis) {
                        effectMap.merge(mei.getEffect(), mei, (a, b) -> {
                            if (a.getAmplifier() == b.getAmplifier()) {
                                return a.getDuration() >= b.getDuration() ? a : b;
                            }
                            return a.getAmplifier() > b.getAmplifier() ? a : b;
                        });
                    }
                    for (int i = 0; i < listTag.size(); i++) {
                        MobEffectInstance mei = MobEffectInstance.load(listTag.getCompound(i));
                        if (mei == null) continue;
                        effectMap.merge(mei.getEffect(), mei, (a, b) -> {
                            if (a.getAmplifier() == b.getAmplifier()) {
                                return a.getDuration() >= b.getDuration() ? a : b;
                            }
                            return a.getAmplifier() > b.getAmplifier() ? a : b;
                        });
                    }
                    List<MobEffectInstance> newMeis = new ArrayList<>(effectMap.values());
                    PotionUtils.setPotion(result, Potions.EMPTY);
                    PotionUtils.setCustomEffects(result, newMeis);
                    result.getOrCreateTag().putInt("CustomPotionColor", PotionUtils.getColor(newMeis));
                    slot.set(result);
                    tag.remove("CustomPotionEffects");
                    magicItem.hurtAndBreak(300, player, (p_40665_) -> {
                        p_40665_.broadcastBreakEvent(player.getUsedItemHand());
                    });

                    player.level().playSound(player, player.getOnPos(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS);
                }
                return true;
            }
        }
        return false;
    }

    public boolean isFoil(ItemStack p_41453_) {
        CompoundTag tag = p_41453_.getTag();
        return tag != null && tag.contains("CustomPotionEffects");
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        String string = "tooltip.composite_material." + stack.getItem();
        tooltip.add(Component.translatable(string).withStyle(ChatFormatting.DARK_AQUA));
        PotionUtils.addPotionTooltip(stack, tooltip, 1.0F);

    }
}
