package moremekasuitmodules.client;

import com.mojang.blaze3d.platform.InputConstants;
import moremekasuitmodules.common.network.ProjectCitadelTogglePayload;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class ProjectCitadelKeyHandler {
    public static final KeyMapping TOGGLE_KEY = new KeyMapping(
            "key.moremekasuitmodules.toggle_project_citadel",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.moremekasuitmodules");

    private ProjectCitadelKeyHandler() {
    }

    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_KEY);
    }

    public static void tick(ClientTickEvent.Post event) {
        while (TOGGLE_KEY.consumeClick()) {
            PacketDistributor.sendToServer(new ProjectCitadelTogglePayload());
        }
    }
}
