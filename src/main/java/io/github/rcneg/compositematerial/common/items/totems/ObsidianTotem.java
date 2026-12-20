package io.github.rcneg.compositematerial.common.items.totems;

import io.github.rcneg.compositematerial.common.config.Config;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class ObsidianTotem extends Item implements TotemItems {

    public ObsidianTotem(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (level.isClientSide) return;

        CompoundTag tag = stack.getOrCreateTag();
        int stored = tag.getInt("CMTotemStored");
        if(entity instanceof Player player){
            if(!player.getCooldowns().isOnCooldown(this) && tag.contains("CMTotemCost")){
                tag.putInt("CMTotemCost", 1);
            }
            if(!tag.getBoolean("CMTotemAbsorbing")) return;
            if(player.getInventory().hasAnyMatching(stack1 -> stack1.is(Items.TOTEM_OF_UNDYING))){
                for(int i = 0; i < player.getInventory().getContainerSize(); i++){
                    if(player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)){
                        stored += player.getInventory().getItem(i).getCount();
                        player.getInventory().setItem(i, ItemStack.EMPTY);
                        break;
                    }
                }
                tag.putInt("CMTotemStored", stored);
            }
        }

    }

    public boolean overrideStackedOnOther(ItemStack itemStack, Slot p_150734_, ClickAction p_150735_, Player p_150736_) {
        if (itemStack.getCount() == 1 && p_150735_ == ClickAction.SECONDARY) {
            ItemStack appliedItem = p_150734_.getItem();
            CompoundTag tag = itemStack.getOrCreateTag();
            int stored = tag.getInt("CMTotemStored");
            if (appliedItem.is(Items.TOTEM_OF_UNDYING)) {
                int count = appliedItem.getCount();
                p_150734_.safeTake(count, 64, p_150736_);
                p_150736_.level().playSound(p_150736_, p_150736_.getOnPos(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS);
                tag.putInt("CMTotemStored", stored + count);
            } else if(appliedItem.isEmpty() && stored > 0){
                p_150734_.safeInsert(new ItemStack(Items.TOTEM_OF_UNDYING, 1));
                p_150736_.level().playSound(p_150736_, p_150736_.getOnPos(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS);
                tag.putInt("CMTotemStored", stored - 1);
            }
            return true;
        } else {
            return false;
        }
    }

    public ItemStack getConsumedTotemItem(ItemStack originalStack, LivingEntity livingEntity){
        ItemStack stack = originalStack.copy();
        CompoundTag tag = stack.getOrCreateTag();
        int count = tag.getInt("CMTotemStored");
        int cost = tag.getInt("CMTotemCost");
        if(livingEntity instanceof Player player){
            int cooldown = Config.TOTEM_COOLDOWN_2.get();
            if (player.getCooldowns().isOnCooldown(this)) {
                cost *= 2;
            }
            player.getCooldowns().addCooldown(this, cooldown);
        }

        if(count < cost){
            return ItemStack.EMPTY;
        }else{
            tag.putInt("CMTotemStored", count - cost);
            tag.putInt("CMTotemCost", cost);
        }
        return stack;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        CompoundTag tag = itemstack.getOrCreateTag();
        boolean absorbing = tag.getBoolean("CMTotemAbsorbing");

        if(player.isCrouching()){
            tag.putBoolean("CMTotemAbsorbing", !absorbing);

            level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
        }
        return InteractionResultHolder.pass(itemstack);
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        String string = "tooltip.composite_material." + stack.getItem();
        CompoundTag tag = stack.getOrCreateTag();
        int stored = tag.getInt("CMTotemStored");
        boolean mode = tag.getBoolean("CMTotemAbsorbing");
        MutableComponent storeMode = (mode ? Component.translatable("tooltip.composite_material.obsidian_totem_mode_1") : Component.translatable("tooltip.composite_material.obsidian_totem_mode_0"));
        tooltip.add(Component.translatable(string).withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable(string + "_1").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable(string + "_2").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable(string + "_3").withStyle(ChatFormatting.DARK_GREEN).append(storeMode.withStyle(ChatFormatting.GREEN)));
        tooltip.add(Component.translatable(string + "_4").withStyle(ChatFormatting.DARK_GREEN).append(Component.literal("" + stored).withStyle(ChatFormatting.GOLD)));
    }
}
