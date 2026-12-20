package io.github.rcneg.compositematerial.common.items.magicitems;

import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;

public class OblivionBottle extends MagicItems {
    public OblivionBottle(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack resultItem(ItemStack item){
        return new ItemStack(ItemRegistry.MAGIC_ITEM_RESULT_DUMMY.get());
    }

    @Override
    public ItemStack resultItemNeedStack(ItemStack item, ItemStack self){
        if(item.getItem() instanceof PotionItem) {
            ItemStack result = new ItemStack(ItemRegistry.OBLIVION_BOTTLE.get());
            CompoundTag tag = result.getOrCreateTag();
            ListTag listTag = new ListTag();
            List<MobEffectInstance> meis = PotionUtils.getMobEffects(item);
            if (!meis.isEmpty()) {
                for (MobEffectInstance mei : meis) {
                    String effectName = ForgeRegistries.MOB_EFFECTS.getKey(mei.getEffect()).toString();
                    listTag.add(StringTag.valueOf(effectName));
                }
                tag.put("CMOblivionBottleEffect", listTag);
                return result;
            }
        }
        if(item.is(ItemRegistry.PRIMITIVE_TOTEM.get())){
            ItemStack result = item.copy();
            CompoundTag tag = result.getOrCreateTag();
            CompoundTag tagSelf = self.getOrCreateTag();
            ListTag listE = tag.getList("PrimitiveEffects", Tag.TAG_COMPOUND);
            ListTag listS = tagSelf.getList("CMOblivionBottleEffect", Tag.TAG_STRING);

            if(listS.isEmpty() || listE.isEmpty()) return ItemStack.EMPTY;

            boolean changed = false;
            for (int i = listE.size() - 1; i >= 0; i--) {
                MobEffectInstance effectInstance = MobEffectInstance.load(listE.getCompound(i));
                if(effectInstance != null){
                    MobEffect effect = effectInstance.getEffect();
                    Tag effectTag = StringTag.valueOf(ForgeRegistries.MOB_EFFECTS.getKey(effect).toString());
                    if (listS.contains(effectTag)) {
                        listE.remove(i);
                        changed = true;
                    }
                }
            }
            if (!changed) {
                return ItemStack.EMPTY;
            }
            tag.put("PrimitiveEffects", listE);
            return result;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extraResultItem(ItemStack item){
        if(item.is(ItemRegistry.PRIMITIVE_TOTEM.get())){
            return new ItemStack(ItemRegistry.OBLIVION_BOTTLE.get());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(itemstack, world, entity, slot, selected);
        CompoundTag tag = itemstack.getOrCreateTag();
        ListTag listE = tag.getList("CMOblivionBottleEffect", Tag.TAG_STRING);
        if(entity instanceof LivingEntity living){
            for (Tag value : listE) {
                MobEffect mobeffect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(value.getAsString()));
                living.removeEffect(mobeffect);
                if (living.hasEffect(mobeffect)) {
                    living.getActiveEffectsMap().remove(mobeffect);
                }
            }
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        CompoundTag tag = stack.getOrCreateTag();
        ListTag listE = tag.getList("CMOblivionBottleEffect", Tag.TAG_STRING);
        tooltip.add(Component.translatable("tooltip.composite_material.oblivion_bottle").withStyle(ChatFormatting.DARK_PURPLE));
        if(!listE.isEmpty()){
            tooltip.add(Component.translatable("tooltip.composite_material.oblivion_bottle_2").withStyle(ChatFormatting.DARK_PURPLE));
            for (Tag value : listE) {
                MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation(value.getAsString()));
                String effectName = " " + effect.getDisplayName().getString();
                ChatFormatting format = effect.getCategory() == MobEffectCategory.BENEFICIAL ? ChatFormatting.BLUE : effect.getCategory() == MobEffectCategory.HARMFUL ? ChatFormatting.RED : ChatFormatting.GRAY;
                tooltip.add(Component.literal(effectName).withStyle(format));
            }
        }
    }
}
