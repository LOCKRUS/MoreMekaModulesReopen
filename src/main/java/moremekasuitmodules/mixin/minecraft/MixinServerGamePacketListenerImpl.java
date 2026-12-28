package moremekasuitmodules.mixin.minecraft;

import moremekasuitmodules.common.content.gear.mekanism.mekasuit.ProjectCitadelHandler;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Rejects client movement packets while the player is anchored by Project Citadel. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class MixinServerGamePacketListenerImpl {
    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
    private void moreMekaModules$rejectCitadelMovement(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        if (ProjectCitadelHandler.isCitadelActive(player)) {
            ci.cancel();
        }
    }

    @Inject(method = "handleMoveVehicle", at = @At("HEAD"), cancellable = true)
    private void moreMekaModules$rejectCitadelVehicleMovement(ServerboundMoveVehiclePacket packet, CallbackInfo ci) {
        if (ProjectCitadelHandler.isCitadelActive(player)) {
            ci.cancel();
        }
    }

    @Inject(method = "handlePlayerInput", at = @At("HEAD"), cancellable = true)
    private void moreMekaModules$rejectCitadelInput(ServerboundPlayerInputPacket packet, CallbackInfo ci) {
        if (ProjectCitadelHandler.isCitadelActive(player)) {
            ci.cancel();
        }
    }
}
