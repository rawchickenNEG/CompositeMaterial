package io.github.rcneg.compositematerial.common.items.totems;

import io.github.rcneg.compositematerial.common.config.Config;
import io.github.rcneg.compositematerial.common.helper.PlayerHelper;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class EchoiumTotem extends Item implements TotemItems {
    public EchoiumTotem(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!(entity instanceof Player player) || level.isClientSide) return;

        CompoundTag tag = stack.getOrCreateTag();
        int xp = tag.getInt("CMTotemXp");
        boolean absorbing = tag.getBoolean("CMTotemAbsorbing");
        boolean releasing = tag.getBoolean("CMTotemReleasing");

        int playerXp = PlayerHelper.getPlayerXP(player);
        int change = Math.max(playerXp / ((player.experienceLevel + 1) * 3), 1);

        if (absorbing && playerXp > 0 && xp + change < Integer.MAX_VALUE) {
            player.giveExperiencePoints(-change);
            tag.putInt("CMTotemXp", xp + change);
        }

        if (releasing && xp > 0) {
            int give = Math.min(change, xp);
            player.giveExperiencePoints(give);
            tag.putInt("CMTotemXp", xp - give);
        }
    }

    public ItemStack getConsumedTotemItem(ItemStack originalStack, LivingEntity livingEntity){
        ItemStack stack = originalStack.copy();
        CompoundTag tag = stack.getOrCreateTag();
        int xp = tag.getInt("CMTotemXp");
        int level = PlayerHelper.getLevelForExperience(xp);
        int levelCost = Config.TOTEM_XP_COST.get();
        if (level < levelCost){
            return ItemStack.EMPTY;
        }
        int xpCost = PlayerHelper.getExperienceCost(level, Config.TOTEM_XP_COST.get());
        int modifiedXp = xp - xpCost;
        tag.putInt("CMTotemXp", modifiedXp);
        return stack;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        CompoundTag tag = itemstack.getOrCreateTag();
        boolean absorbing = tag.getBoolean("CMTotemAbsorbing");
        boolean releasing = tag.getBoolean("CMTotemReleasing");

        if(player.isCrouching()){
            if(!absorbing && !releasing){
                tag.putBoolean("CMTotemAbsorbing", true);
            } else if (absorbing && !releasing){
                tag.putBoolean("CMTotemAbsorbing", false);
                tag.putBoolean("CMTotemReleasing", true);
            } else {
                tag.putBoolean("CMTotemReleasing", false);
            }
            level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1.0F, 1.0F);
            return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
        }
        return InteractionResultHolder.pass(itemstack);
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        CompoundTag tag = stack.getOrCreateTag();
        int xp = tag.getInt("CMTotemXp");
        int xpLevel = PlayerHelper.getLevelForExperience(xp);
        boolean absorbing = tag.getBoolean("CMTotemAbsorbing");
        boolean releasing = tag.getBoolean("CMTotemReleasing");
        MutableComponent XpMode = (!absorbing && !releasing ? Component.translatable("tooltip.composite_material.echoium_totem_mode_0") : (absorbing ? Component.translatable("tooltip.composite_material.echoium_totem_mode_1") : Component.translatable("tooltip.composite_material.echoium_totem_mode_2")));
        tooltip.add(Component.translatable("tooltip.composite_material.echoium_totem").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.composite_material.echoium_totem_1", Config.TOTEM_XP_COST.get()).withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.composite_material.echoium_totem_2").withStyle(ChatFormatting.DARK_GREEN).append(XpMode.withStyle(ChatFormatting.GREEN)));
        tooltip.add(Component.translatable("tooltip.composite_material.echoium_totem_3", xp, xpLevel).withStyle(ChatFormatting.GREEN));
    }
}
