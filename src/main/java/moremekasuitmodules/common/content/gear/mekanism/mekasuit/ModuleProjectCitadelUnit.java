package moremekasuitmodules.common.content.gear.mekanism.mekasuit;

import mekanism.api.annotations.ParametersAreNotNullByDefault;
import mekanism.api.gear.ICustomModule;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import moremekasuitmodules.common.MoreMekaModulesReopen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@ParametersAreNotNullByDefault
public record ModuleProjectCitadelUnit() implements ICustomModule<ModuleProjectCitadelUnit> {
    public static final ResourceLocation MODULE_NAME = MoreMekaModulesReopen.rl("project_citadel_unit");

    public ModuleProjectCitadelUnit(IModule<ModuleProjectCitadelUnit> module) {
        this();
    }

    @Override
    public boolean canChangeModeWhenDisabled(IModule<ModuleProjectCitadelUnit> module) {
        return true;
    }

    @Override
    public void changeMode(IModule<ModuleProjectCitadelUnit> module, Player player,
                           IModuleContainer container, ItemStack stack, int shift,
                           boolean displayChangeMessage) {
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            ProjectCitadelHandler.toggle(serverPlayer);
        } else {
            module.toggleEnabled(container, stack, player,
                    Component.translatable("module.moremekasuitmodules.project_citadel_unit"));
        }
    }
}
