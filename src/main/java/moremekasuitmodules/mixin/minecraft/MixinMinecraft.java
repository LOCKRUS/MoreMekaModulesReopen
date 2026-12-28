package moremekasuitmodules.mixin.minecraft;

import moremekasuitmodules.common.content.gear.mekanism.mekasuit.ProjectCitadelHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blocks only the player inventory screen; module configuration and other menus remain usable. */
@Mixin(Minecraft.class)
public abstract class MixinMinecraft {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void moreMekaModules$blockCitadelInventoryScreen(Screen screen, CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (screen instanceof InventoryScreen && minecraft.player != null
                && ProjectCitadelHandler.isCitadelActive(minecraft.player)) {
            ci.cancel();
        }
    }
}
