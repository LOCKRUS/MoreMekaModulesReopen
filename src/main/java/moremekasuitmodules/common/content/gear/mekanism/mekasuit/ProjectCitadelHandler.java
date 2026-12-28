package moremekasuitmodules.common.content.gear.mekanism.mekasuit;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import mekanism.api.energy.IEnergyContainer;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import mekanism.common.content.gear.IModuleContainerItem;
import mekanism.common.content.gear.mekasuit.ModuleChargeDistributionUnit;
import mekanism.common.registries.MekanismModules;
import mekanism.common.util.StorageUtils;
import moremekasuitmodules.common.registries.MekaSuitMoreModules;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.server.level.ServerPlayer;

public final class ProjectCitadelHandler {
    public static final long ENERGY_PER_TICK = 10_000_000L;
    public static final int COOLDOWN_TICKS = 200;

    private static final Map<UUID, Integer> COOLDOWNS = new HashMap<>();
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        UUID uuid = player.getUUID();
        int cooldown = COOLDOWNS.getOrDefault(uuid, 0);
        if (cooldown > 0) {
            COOLDOWNS.put(uuid, cooldown - 1);
        }

        if (!isCitadelActive(player)) {
            return;
        }
        if (!consumeEnergy(player, ENERGY_PER_TICK)) {
            deactivate(player, true);
            return;
        }

        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 4, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 40, 2, true, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 2, true, false, false));
    }

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isCitadelActive(player)) {
            return;
        }
        if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            event.setNewDamage(0);
            return;
        }
        if (event.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) {
            event.setNewDamage(event.getNewDamage() * 0.01F);
        }
        event.setNewDamage(Math.min(event.getNewDamage(), Math.max(0, player.getHealth() - 1.0F)));
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (isCitadelActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isCitadelActive(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (isCitadelActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (isCitadelActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (isCitadelActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (isCitadelActive(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        COOLDOWNS.remove(event.getEntity().getUUID());
    }

    public static void toggle(ServerPlayer player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof IModuleContainerItem container)) {
            return;
        }
        IModuleContainer moduleContainer = container.moduleContainer(chest);
        if (moduleContainer == null) {
            return;
        }
        IModule<ModuleProjectCitadelUnit> module = IModuleHelper.INSTANCE.getModule(
                chest, MekaSuitMoreModules.PROJECT_CITADEL_UNIT);
        if (module == null) {
            return;
        }
        if (module.isEnabled()) {
            deactivate(player, true);
        } else if (COOLDOWNS.getOrDefault(player.getUUID(), 0) <= 0
                && hasEnergyForActivation(player)) {
            module.toggleEnabled(moduleContainer, chest, player,
                    net.minecraft.network.chat.Component.translatable(
                            "module.moremekasuitmodules.project_citadel_unit"));
        }
    }

    public static boolean isCitadelActive(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return chest.getItem() instanceof IModuleContainerItem
                && IModuleHelper.INSTANCE.getIfEnabled(chest, MekaSuitMoreModules.PROJECT_CITADEL_UNIT) != null;
    }

    private static void deactivate(ServerPlayer player, boolean startCooldown) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.getItem() instanceof IModuleContainerItem container) {
            IModuleContainer moduleContainer = container.moduleContainer(chest);
            IModule<ModuleProjectCitadelUnit> module = IModuleHelper.INSTANCE.getModule(
                    chest, MekaSuitMoreModules.PROJECT_CITADEL_UNIT);
            if (moduleContainer != null && module != null && module.isEnabled()) {
                module.toggleEnabled(moduleContainer, chest, player,
                        net.minecraft.network.chat.Component.translatable(
                                "module.moremekasuitmodules.project_citadel_unit"));
            }
        }
        if (startCooldown) {
            COOLDOWNS.put(player.getUUID(), COOLDOWN_TICKS);
        }
    }

    private static boolean hasEnergyForActivation(ServerPlayer player) {
        return collectEnergyContainers(player).stream()
                .mapToLong(IEnergyContainer::getEnergy)
                .sum() >= ENERGY_PER_TICK;
    }

    private static boolean consumeEnergy(ServerPlayer player, long amount) {
        List<IEnergyContainer> containers = collectEnergyContainers(player);
        long total = containers.stream().mapToLong(IEnergyContainer::getEnergy).sum();
        if (total < amount) {
            return false;
        }
        containers.sort(Comparator.comparingLong(IEnergyContainer::getEnergy).reversed());
        long remaining = amount;
        for (IEnergyContainer container : containers) {
            if (remaining <= 0) {
                break;
            }
            long extracted = container.extract(Math.min(remaining, container.getEnergy()),
                    mekanism.api.Action.EXECUTE, mekanism.api.AutomationType.MANUAL);
            remaining -= extracted;
        }
        return remaining == 0;
    }

    private static List<IEnergyContainer> collectEnergyContainers(ServerPlayer player) {
        List<IEnergyContainer> all = new ArrayList<>();
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!hasChargeDistributionUnit(player)) {
            IEnergyContainer container = energyContainer(chest);
            if (container != null) {
                all.add(container);
            }
            return all;
        }
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            IEnergyContainer container = energyContainer(player.getItemBySlot(slot));
            if (container != null) {
                all.add(container);
            }
        }
        return all;
    }

    private static boolean hasChargeDistributionUnit(ServerPlayer player) {
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            IModule<ModuleChargeDistributionUnit> module = IModuleHelper.INSTANCE.getIfEnabled(
                    stack, MekanismModules.CHARGE_DISTRIBUTION_UNIT);
            if (module != null && module.getCustomInstance().chargeSuit()) {
                return true;
            }
        }
        return false;
    }

    private static IEnergyContainer energyContainer(ItemStack stack) {
        return stack.isEmpty() ? null : StorageUtils.getEnergyContainer(stack, 0);
    }
}
