package moremekasuitmodules.common.network;

import io.netty.buffer.ByteBuf;
import moremekasuitmodules.common.MoreMekaModulesReopen;
import moremekasuitmodules.common.content.gear.mekanism.mekasuit.ProjectCitadelHandler;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ProjectCitadelTogglePayload() implements CustomPacketPayload {
    public static final Type<ProjectCitadelTogglePayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(MoreMekaModulesReopen.MODID, "project_citadel_toggle"));
    public static final StreamCodec<ByteBuf, ProjectCitadelTogglePayload> STREAM_CODEC = StreamCodec.unit(
            new ProjectCitadelTogglePayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ProjectCitadelTogglePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                ProjectCitadelHandler.toggle(player);
            }
        });
    }
}
