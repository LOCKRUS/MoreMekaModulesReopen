package moremekasuitmodules.mixin.minecraft;

import moremekasuitmodules.common.content.gear.mekanism.mekasuit.ProjectCitadelHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the vanilla /kill path at one health while Citadel is active. */
@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
    @Inject(method = "kill", at = @At("HEAD"), cancellable = true)
    private void moreMekaModules$protectCitadel(CallbackInfo callbackInfo) {
        LivingEntity entity = (LivingEntity) (Object) this;
        if (entity instanceof Player player && ProjectCitadelHandler.isCitadelActive(player)) {
            entity.setHealth(1.0F);
            callbackInfo.cancel();
        }
    }
}
