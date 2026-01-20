package org.suny.intimidationmod.mixin;

import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.suny.intimidationmod.IntimidationMod;
import org.suny.intimidationmod.intimidatinginterface.Intimidating;

import java.util.Optional;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin implements Intimidating {

    float intimidationFactor;

    @Override
    public float getIntimidationFactor() {
        return this.intimidationFactor;
    }

    @Override
    public void setIntimidationFactor(float newFactor) {
        this.intimidationFactor = newFactor;
    }

    @Override
    public void addToIntimidationFactor(float addedFactor) {
        this.intimidationFactor += addedFactor;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void onTick(CallbackInfo ci) {

        float intimidationFactor = 0;
        PlayerEntity playerEntity = ((PlayerEntity) (Object) this);

        //Get player equipment
        ItemStack headStack = playerEntity.getEquippedStack(EquipmentSlot.HEAD);
        ItemStack chestStack = playerEntity.getEquippedStack(EquipmentSlot.CHEST);
        ItemStack legsStack = playerEntity.getEquippedStack(EquipmentSlot.LEGS);
        ItemStack feetStack = playerEntity.getEquippedStack(EquipmentSlot.FEET);

        Item head = headStack.getItem();
        Item chest = chestStack.getItem();
        Item legs = legsStack.getItem();
        Item feet = feetStack.getItem();

        //Assign each possible armor piece its own respective intimidation value
        if (head.equals(Items.NETHERITE_HELMET)) intimidationFactor += 10.0 / 2;
        else if (head.equals(Items.DIAMOND_HELMET)) intimidationFactor += 8.0 / 2;
        else if (head.equals(Items.IRON_HELMET)) intimidationFactor += 5.0 / 2;
        else if (head.equals(Items.COPPER_HELMET)) intimidationFactor += 1;
        else if (head.equals(Items.LEATHER_HELMET)) intimidationFactor += 1;
        else if (head.equals(Items.GOLDEN_HELMET)) intimidationFactor += 8.0 / 2;
        else if (head.equals(Items.CHAINMAIL_HELMET)) intimidationFactor += 5.0 / 2;

        if (chest.equals(Items.NETHERITE_CHESTPLATE)) intimidationFactor += 10;
        else if (chest.equals(Items.DIAMOND_CHESTPLATE)) intimidationFactor += 8;
        else if (chest.equals(Items.IRON_CHESTPLATE)) intimidationFactor += 5;
        else if (chest.equals(Items.COPPER_CHESTPLATE)) intimidationFactor += 2;
        else if (chest.equals(Items.LEATHER_CHESTPLATE)) intimidationFactor += 1;
        else if (chest.equals(Items.GOLDEN_CHESTPLATE)) intimidationFactor += 8;
        else if (chest.equals(Items.CHAINMAIL_CHESTPLATE)) intimidationFactor += 5;

        if (legs.equals(Items.NETHERITE_LEGGINGS)) intimidationFactor += 10;
        else if (legs.equals(Items.DIAMOND_LEGGINGS)) intimidationFactor += 8;
        else if (legs.equals(Items.IRON_LEGGINGS)) intimidationFactor += 5;
        else if (legs.equals(Items.COPPER_LEGGINGS)) intimidationFactor += 2;
        else if (legs.equals(Items.LEATHER_LEGGINGS)) intimidationFactor += 1;
        else if (legs.equals(Items.GOLDEN_LEGGINGS)) intimidationFactor += 8;
        else if (legs.equals(Items.CHAINMAIL_LEGGINGS)) intimidationFactor += 5;

        if (feet.equals(Items.NETHERITE_BOOTS)) intimidationFactor += 10.0 / 2;
        else if (feet.equals(Items.DIAMOND_BOOTS)) intimidationFactor += 8.0 / 2;
        else if (feet.equals(Items.IRON_BOOTS)) intimidationFactor += 5.0 / 2;
        else if (feet.equals(Items.COPPER_BOOTS)) intimidationFactor += 1.0;
        else if (feet.equals(Items.LEATHER_BOOTS)) intimidationFactor += 1.0;
        else if (feet.equals(Items.GOLDEN_BOOTS)) intimidationFactor += 8.0 / 2;
        else if (feet.equals(Items.CHAINMAIL_BOOTS)) intimidationFactor += 5.0 / 2;

        //Create a playerHPCoeff and an enchantmentCoeff: players with less than full health are less intimidating
        //and players with protection on their armour are more intimidating
        float playerHPCoeff = (float) (playerEntity.getHealth() / 20.0);
        float enchantmentCoeff = (float) 1.0;

        ItemEnchantmentsComponent headEnchants = EnchantmentHelper.getEnchantments(headStack);

        for (RegistryEntry<Enchantment> entry : headEnchants.getEnchantments()) {
            if (entry.getKey().get().equals(Enchantments.PROTECTION)) enchantmentCoeff += (float) ((float) EnchantmentHelper.getLevel(entry, headStack) / 16.0);
        }

        ItemEnchantmentsComponent chestEnchants = EnchantmentHelper.getEnchantments(chestStack);

        for (RegistryEntry<Enchantment> entry : chestEnchants.getEnchantments()) {
            if (entry.getKey().get().equals(Enchantments.PROTECTION)) enchantmentCoeff += (float) ((float) EnchantmentHelper.getLevel(entry, chestStack) / 16.0);
        }

        ItemEnchantmentsComponent legsEnchants = EnchantmentHelper.getEnchantments(legsStack);

        for (RegistryEntry<Enchantment> entry : legsEnchants.getEnchantments()) {
            if (entry.getKey().get().equals(Enchantments.PROTECTION)) enchantmentCoeff += (float) ((float) EnchantmentHelper.getLevel(entry, legsStack) / 16.0);
        }

        ItemEnchantmentsComponent feetEnchants = EnchantmentHelper.getEnchantments(feetStack);

        for (RegistryEntry<Enchantment> entry : feetEnchants.getEnchantments()) {
            if (entry.getKey().get().equals(Enchantments.PROTECTION)) enchantmentCoeff += (float) ((float) EnchantmentHelper.getLevel(entry, feetStack) / 16.0);
        }

        this.intimidationFactor = intimidationFactor * playerHPCoeff * enchantmentCoeff;

        if (playerEntity.getEntityWorld().getTime() % 20 == 0) IntimidationMod.LOGGER.info("Player intimidation level is " + this.intimidationFactor);
    }
}