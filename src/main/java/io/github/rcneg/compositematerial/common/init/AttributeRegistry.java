package io.github.rcneg.compositematerial.common.init;

import io.github.rcneg.compositematerial.CompositeMaterial;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.awt.*;

public class AttributeRegistry {
    public static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, CompositeMaterial.MODID);

    public static final RegistryObject<Attribute> MAGIC_RESISTANCE =
            ATTRIBUTES.register("magic_resistance", () ->
                    new RangedAttribute(
                            "attribute.composite_material.magic_resistance",
                            1.0D, -1024.0D, 1.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> EXPLOSION_RESISTANCE =
            ATTRIBUTES.register("explosion_resistance", () ->
                    new RangedAttribute(
                            "attribute.composite_material.explosion_resistance",
                            1.0D, -1024.0D, 1.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> PROJECTILE_RESISTANCE =
            ATTRIBUTES.register("projectile_resistance", () ->
                    new RangedAttribute(
                            "attribute.composite_material.projectile_resistance",
                            1.0D, -1024.0D, 1.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> MELEE_RESISTANCE =
            ATTRIBUTES.register("melee_resistance", () ->
                    new RangedAttribute(
                            "attribute.composite_material.melee_resistance",
                            1.0D, -1024.0D, 1.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> RECOVER_STRENGTH =
            ATTRIBUTES.register("recover_strength", () ->
                    new RangedAttribute(
                            "attribute.composite_material.recover_strength",
                            1.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> EXPERIENCE_DRAIN =
            ATTRIBUTES.register("experience_drain", () ->
                    new RangedAttribute(
                            "attribute.composite_material.experience_drain",
                            1.0D, 1.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> EFFECT_VOLATILIZE =
            ATTRIBUTES.register("effect_volatilize", () ->
                    new RangedAttribute(
                            "attribute.composite_material.effect_volatilize",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> NATURAL_RECOVER =
            ATTRIBUTES.register("natural_recover", () ->
                    new RangedAttribute(
                            "attribute.composite_material.natural_recover",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> UNDEGENERATABLE_RECOVER =
            ATTRIBUTES.register("undegeneratable_recover", () ->
                    new RangedAttribute(
                            "attribute.composite_material.undegeneratable_recover",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> UNDYING_CHANCE =
            ATTRIBUTES.register("undying_chance", () ->
                    new RangedAttribute(
                            "attribute.composite_material.undying_chance",
                            0.0D, 0.0D, 100.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> EVADE_CHANCE =
            ATTRIBUTES.register("evade_chance", () ->
                    new RangedAttribute(
                            "attribute.composite_material.evade_chance",
                            0.0D, 0.0D, 100.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> ARMOR_COUNTER =
            ATTRIBUTES.register("armor_counter", () ->
                    new RangedAttribute(
                            "attribute.composite_material.armor_counter",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> DYING_SMITE =
            ATTRIBUTES.register("dying_smite", () ->
                    new RangedAttribute(
                            "attribute.composite_material.dying_smite",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> VITAL_STRIKE =
            ATTRIBUTES.register("vital_strike", () ->
                    new RangedAttribute(
                            "attribute.composite_material.vital_strike",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> LIFE_DRAIN =
            ATTRIBUTES.register("life_drain", () ->
                    new RangedAttribute(
                            "attribute.composite_material.life_drain",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
    public static final RegistryObject<Attribute> ENCHANT_COUNTER =
            ATTRIBUTES.register("enchant_counter", () ->
                    new RangedAttribute(
                            "attribute.composite_material.enchant_counter",
                            0.0D, 0.0D, 1024.0D
                    ).setSyncable(true));
}