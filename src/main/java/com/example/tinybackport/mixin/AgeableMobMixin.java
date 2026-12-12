package com.example.tinybackport.mixin;

import com.example.tinybackport.TinyBackport;
import net.minecraft.world.entity.AgeableMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AgeableMob.class)
public class AgeableMobMixin {
    @Inject(method = "aiStep", at = @At("TAIL"))
    private void tinybackport$keepBaby(CallbackInfo ci) {
        AgeableMob mob = (AgeableMob) (Object) this;
        if (!mob.level().isClientSide() && mob.isBaby() && mob.getTags().contains(TinyBackport.AGE_LOCK_TAG)) {
            mob.setAge(-24000);
        }
    }
}
