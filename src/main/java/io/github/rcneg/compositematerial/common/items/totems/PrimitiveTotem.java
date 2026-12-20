package io.github.rcneg.compositematerial.common.items.totems;

import io.github.rcneg.compositematerial.common.config.Config;
import io.github.rcneg.compositematerial.common.helper.EffectHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class PrimitiveTotem extends Item {
    public PrimitiveTotem(Properties p_41383_) {
        super(p_41383_);
    }

    public ItemStack finishUsingItem(ItemStack itemstack, Level level, LivingEntity entity) {
        if(entity instanceof Player player){
            CompoundTag tag = itemstack.getOrCreateTag();
            ListTag listE = tag.getList("PrimitiveEffects", Tag.TAG_COMPOUND);
            HashMap<MobEffect, Integer> effectMap = new HashMap<>();
            HashSet<MobEffect> res = new HashSet<>();
            for (int i = 0; i < listE.size(); i++) {
                MobEffectInstance mei0 = MobEffectInstance.load(listE.getCompound(i));
                if (mei0 != null) {
                    effectMap.merge(mei0.getEffect(), mei0.getAmplifier(), Math::max);
                }
            }
            for(MobEffectInstance mei : player.getActiveEffects()) {
                if (mei.getDuration() == -1 && !Config.blacklistEffects.contains(mei.getEffect()) && !EffectHelper.isInvincibleEffect(mei)) {
                    effectMap.merge(mei.getEffect(), mei.getAmplifier(), Math::max);
                    res.add(mei.getEffect());
                }
            }
            for(MobEffect re : res){
                player.removeEffect(re);
            }
            listE.clear();
            for(MobEffect effect: effectMap.keySet()){
                MobEffectInstance mei0 = new MobEffectInstance(effect, 210, effectMap.get(effect), true, true);
                listE.add(mei0.save(new CompoundTag()));
            }
            tag.put("PrimitiveEffects", listE);
            player.awardStat(Stats.ITEM_USED.get(this));
            player.getCooldowns().addCooldown(this, 20);
        }
        return itemstack;
    }

//    //旧版效果存储
//    public ItemStack finishUsingItem(ItemStack itemstack, Level level, LivingEntity entity) {
//        if(entity instanceof Player player){
//            CompoundTag tag = itemstack.getOrCreateTag();
//            ListTag listE = tag.getList("PrimitiveAddition", Tag.TAG_STRING);
//            ListTag listA = tag.getList("PrimitiveAmplifier", Tag.TAG_INT);
//            ArrayList<MobEffect> res = new ArrayList<>();
//            for(MobEffectInstance mobeffect : player.getActiveEffects()){
//                if(mobeffect.getDuration() == -1){
//                    if(!Config.blacklistEffects.contains(mobeffect.getEffect())){
//                        String effectName = ForgeRegistries.MOB_EFFECTS.getKey(mobeffect.getEffect()).toString();
//                        listE.add(StringTag.valueOf(effectName));
//                        listA.add(IntTag.valueOf(mobeffect.getAmplifier()));
//                        res.add(mobeffect.getEffect());
//                    }
//                }
//            }
//            for(MobEffect re : res){
//                player.removeEffect(re);
//            }
//            itemstack.getOrCreateTag().put("PrimitiveAddition", listE);
//            itemstack.getOrCreateTag().put("PrimitiveAmplifier", listA);
//
//            player.awardStat(Stats.ITEM_USED.get(this));
//            player.getCooldowns().addCooldown(this, 20);
//        }
//        return itemstack;
//    }

    @Override
    public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(itemstack, world, entity, slot, selected);
        CompoundTag tag = itemstack.getOrCreateTag();
        ListTag listE = tag.getList("PrimitiveEffects", Tag.TAG_COMPOUND);

        if (tag.contains("PrimitiveAddition") || tag.contains("PrimitiveAmplifier")) {
            convertPrimitiveEffects(itemstack);
        }
        if(world.getGameTime() % 80L == 0L){
            for(int i = 0; i < listE.size(); i++){
                if(entity instanceof LivingEntity living){
                    MobEffectInstance mei = MobEffectInstance.load(listE.getCompound(i));
                    if(mei != null){
                        living.addEffect(mei);
                    }
                }
            }
        }
    }

    //旧版存储方式转化
    public static void convertPrimitiveEffects(ItemStack itemstack) {
        CompoundTag tag = itemstack.getOrCreateTag();

        ListTag listE = tag.getList("PrimitiveEffects", Tag.TAG_COMPOUND);
        ListTag listE0 = tag.getList("PrimitiveAddition", Tag.TAG_STRING);
        ListTag listA0 = tag.getList("PrimitiveAmplifier", Tag.TAG_INT);

        HashMap<MobEffect, Integer> effectMap = new HashMap<>();
        for (int i = 0; i < listE.size(); i++) {
            MobEffectInstance mei = MobEffectInstance.load(listE.getCompound(i));
            if (mei != null) {
                effectMap.merge(mei.getEffect(), mei.getAmplifier(), Math::max);
            }
        }
        for (int i = 0; i < Math.min(listE0.size(), listA0.size()); i++) {
            ResourceLocation effectId = ResourceLocation.tryParse(listE0.getString(i));
            if (effectId == null) continue;
            MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(effectId);
            if (effect != null) {
                effectMap.merge(effect, listA0.getInt(i), Math::max);
            }
        }
        listE.clear();
        for (MobEffect effect : effectMap.keySet()) {
            MobEffectInstance mei = new MobEffectInstance(effect, 210, effectMap.get(effect), true, true);
            listE.add(mei.save(new CompoundTag()));
        }
        tag.put("PrimitiveEffects", listE);
        tag.remove("PrimitiveAddition");
        tag.remove("PrimitiveAmplifier");
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        boolean flag = false;
        for(MobEffectInstance mobEffects : player.getActiveEffects()){
            if(mobEffects.getDuration() == -1){
                flag = true;
            }
        }
        if (flag){
            return ItemUtils.startUsingInstantly(level, player, hand);
        }
        return InteractionResultHolder.pass(itemstack);
    }

    public int getUseDuration(ItemStack p_42933_) {
        return 32;
    }

    public UseAnim getUseAnimation(ItemStack p_42931_) {
        return UseAnim.BOW;
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        tooltip.add(Component.translatable("tooltip.composite_material.primitive_totem").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.composite_material.primitive_totem_1", Config.TOTEM_PROTECT.get(), "%").withStyle(ChatFormatting.DARK_PURPLE));
        CompoundTag tag = stack.getOrCreateTag();
        ListTag listE = tag.getList("PrimitiveEffects", Tag.TAG_COMPOUND);
        if(!listE.isEmpty()){
            tooltip.add(Component.translatable("tooltip.composite_material.primitive_totem_2").withStyle(ChatFormatting.DARK_PURPLE));
            for(int i = 0; i < listE.size(); i++){
                MobEffectInstance mei = MobEffectInstance.load(listE.getCompound(i));
                MobEffect effect = mei.getEffect();
                String effectLevel = Component.translatable("enchantment.level." + (mei.getAmplifier() + 1)).getString();
                String effectName = " " + effect.getDisplayName().getString() + " " + effectLevel;
                ChatFormatting format = effect.getCategory() == MobEffectCategory.BENEFICIAL ? ChatFormatting.BLUE : effect.getCategory() == MobEffectCategory.HARMFUL ? ChatFormatting.RED : ChatFormatting.GRAY;
                tooltip.add(Component.literal(effectName).withStyle(format));
            }
        }
    }
}
