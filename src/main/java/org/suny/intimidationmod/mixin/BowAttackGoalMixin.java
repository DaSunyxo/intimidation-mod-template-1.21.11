package org.suny.intimidationmod.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.entity.ai.goal.BowAttackGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.suny.intimidationmod.intimidatinginterface.Intimidating;

@Mixin(BowAttackGoal.class)
public class BowAttackGoalMixin {

    @Shadow
    @Final
    private HostileEntity actor;

    @ModifyReturnValue(method = "canStart", at = @At("RETURN"))
    private boolean ignoreIntimidatingPlayer(boolean original) {

        boolean playerIsIntimidating = false;

        //All mobs that use a bow have an intimidation tolerance of 20
        if (actor.getTarget() instanceof PlayerEntity player) playerIsIntimidating = ((Intimidating) player).getIntimidationFactor() > 20;

        return original && !playerIsIntimidating;
    }
}
