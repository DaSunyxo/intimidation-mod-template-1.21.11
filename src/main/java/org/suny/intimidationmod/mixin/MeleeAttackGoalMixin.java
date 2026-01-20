package org.suny.intimidationmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.suny.intimidationmod.intimidatinginterface.Intimidating;

import java.nio.file.Path;

@Mixin(MeleeAttackGoal.class)
public class MeleeAttackGoalMixin {

    @Shadow
    @Final
    protected PathAwareEntity mob;

    @ModifyReturnValue(method = "canStart", at = @At("RETURN"))
    private boolean isPlayerIntimidating(boolean original) {

        if (!(mob.getTarget() instanceof PlayerEntity player)) return original;

        boolean isPlayerIntimidating;

        //Bosses, creepers, ravagers, and wardens are never intimidated
        if (mob instanceof WitherEntity
                || mob instanceof ElderGuardianEntity
                || mob instanceof CreeperEntity
                || mob instanceof RavagerEntity
                || mob instanceof WardenEntity) return original;

        //Piglin brutes and endermen have a higher intimidation tolerance
        if (mob instanceof PiglinBruteEntity
                || mob instanceof EndermanEntity) isPlayerIntimidating = ((Intimidating) player).getIntimidationFactor() >= 24;

        //All other mobs with melee attacks have an intimidation tolerance of 20, equivalent to a diamond chestplate,
        //diamond leggings, and diamond boots/helmet
        else isPlayerIntimidating = ((Intimidating) player).getIntimidationFactor() > 20;

        return original && !isPlayerIntimidating;
    }

}
