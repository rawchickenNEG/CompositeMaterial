package io.github.rcneg.compositematerial.common.items.armors;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.github.rcneg.compositematerial.common.init.AttributeRegistry;
import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class AmethystArmors extends CMArmorItems{
    public AmethystArmors(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack)
    {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(this.getDefaultAttributeModifiers(slot));
        if (slot == EquipmentSlot.HEAD && stack.is(ItemRegistry.AMETHYST_HELMET.get())) {
            builder.put(AttributeRegistry.MAGIC_RESISTANCE.get(), new AttributeModifier(UUID.fromString("48d3e309-f3e2-459e-8b60-c66e495679f2"), "amethyst_armor_add", 0.15D, AttributeModifier.Operation.MULTIPLY_BASE));
        } else if (slot == EquipmentSlot.CHEST && stack.is(ItemRegistry.AMETHYST_CHESTPLATE.get())) {
            builder.put(AttributeRegistry.MAGIC_RESISTANCE.get(), new AttributeModifier(UUID.fromString("89d68427-a793-4a95-81a8-a1d82998dfdf"), "amethyst_armor_add", 0.15D, AttributeModifier.Operation.MULTIPLY_BASE));
        } else if (slot == EquipmentSlot.LEGS && stack.is(ItemRegistry.AMETHYST_LEGGINGS.get())) {
            builder.put(AttributeRegistry.MAGIC_RESISTANCE.get(), new AttributeModifier(UUID.fromString("ee39f87e-7093-4149-9286-c0cceaa90381"), "amethyst_armor_add", 0.15D, AttributeModifier.Operation.MULTIPLY_BASE));
        } else if (slot == EquipmentSlot.FEET && stack.is(ItemRegistry.AMETHYST_BOOTS.get())) {
            builder.put(AttributeRegistry.MAGIC_RESISTANCE.get(), new AttributeModifier(UUID.fromString("5e3e755c-8e31-4f60-bdf1-cc3e3ded088e"), "amethyst_armor_add", 0.15D, AttributeModifier.Operation.MULTIPLY_BASE));
        }
        return builder.build();
    }

    int t = 0;

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if(entity.isInWaterOrRain()){
            t++;
        } else {
            t = 0;
        }
        if(t > 200 && entity.getItem().getDamageValue() != 0) {
            entity.setExtendedLifetime();
            entity.getItem().setDamageValue(entity.getItem().getDamageValue() - 1);
            entity.playSound(SoundEvents.AMETHYST_BLOCK_CHIME);
            t = 0;
        }
        return false;
    }

    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        tooltip.add(Component.translatable("tooltip.composite_material.amethyst_armor").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.composite_material.amethyst_tool").withStyle(ChatFormatting.DARK_AQUA));
    }
}
