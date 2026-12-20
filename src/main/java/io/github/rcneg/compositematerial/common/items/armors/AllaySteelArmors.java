package io.github.rcneg.compositematerial.common.items.armors;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import io.github.rcneg.compositematerial.common.config.Config;
import io.github.rcneg.compositematerial.common.init.AttributeRegistry;
import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class AllaySteelArmors extends CMArmorItems{
    public AllaySteelArmors(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack)
    {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(this.getDefaultAttributeModifiers(slot));
        if (slot == EquipmentSlot.HEAD && stack.is(ItemRegistry.ALLAY_STEEL_HELMET.get())) {
            builder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(UUID.fromString("12345678-8975-1244-7120-125252286730"), "allay_armor_add_speed", 0.1D, AttributeModifier.Operation.MULTIPLY_BASE));
            builder.put(AttributeRegistry.NATURAL_RECOVER.get(), new AttributeModifier(UUID.fromString("48d3e309-f3e2-459e-8b60-c66e495679f2"), "allay_armor_add", 1D, AttributeModifier.Operation.ADDITION));

        } else if (slot == EquipmentSlot.CHEST && stack.is(ItemRegistry.ALLAY_STEEL_CHESTPLATE.get())) {
            builder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(UUID.fromString("12345678-4143-6188-5454-613809318135"), "allay_armor_add_speed", 0.1D, AttributeModifier.Operation.MULTIPLY_BASE));
            builder.put(AttributeRegistry.NATURAL_RECOVER.get(), new AttributeModifier(UUID.fromString("89d68427-a793-4a95-81a8-a1d82998dfdf"), "allay_armor_add", 1D, AttributeModifier.Operation.ADDITION));

        } else if (slot == EquipmentSlot.LEGS && stack.is(ItemRegistry.ALLAY_STEEL_LEGGINGS.get())) {
            builder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(UUID.fromString("12345678-8717-1264-0999-788930249910"), "allay_armor_add_speed", 0.1D, AttributeModifier.Operation.MULTIPLY_BASE));
            builder.put(AttributeRegistry.NATURAL_RECOVER.get(), new AttributeModifier(UUID.fromString("ee39f87e-7093-4149-9286-c0cceaa90381"), "allay_armor_add", 1D, AttributeModifier.Operation.ADDITION));

        } else if (slot == EquipmentSlot.FEET && stack.is(ItemRegistry.ALLAY_STEEL_BOOTS.get())) {
            builder.put(Attributes.MOVEMENT_SPEED, new AttributeModifier(UUID.fromString("12345678-2358-1274-2343-114562177918"), "allay_armor_add_speed", 0.1D, AttributeModifier.Operation.MULTIPLY_BASE));
            builder.put(AttributeRegistry.NATURAL_RECOVER.get(), new AttributeModifier(UUID.fromString("5e3e755c-8e31-4f60-bdf1-cc3e3ded088e"), "allay_armor_add", 1D, AttributeModifier.Operation.ADDITION));

        }
        return builder.build();
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if(!level.isClientSide() && entity instanceof LivingEntity living) {
            if(living.getItemBySlot(this.getEquipmentSlot())==stack) {
                living.removeEffect(MobEffects.POISON);
                living.removeEffect(MobEffects.WITHER);
                living.removeEffect(MobEffects.HUNGER);
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        tooltip.add(Component.translatable("tooltip.composite_material.allay_steel_armor").withStyle(ChatFormatting.DARK_AQUA));
        tooltip.add(Component.translatable("tooltip.composite_material.allay_steel_armor_1").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
