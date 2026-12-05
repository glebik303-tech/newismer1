package dev.titanrift;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import org.slf4j.Logger;

/**
 * Titan Rift: mine titanium in the Nether, craft a Block of Titan, build a portal arch and light it
 * to enter the Titan Rift dimension (new mobs, ores, vaults, weapons and armor).
 */
@Mod(TitanRiftMod.MODID)
public class TitanRiftMod {
    public static final String MODID = "titanrift";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TitanRiftMod(IEventBus modBus) {
        ModRegistry.BLOCKS.register(modBus);
        ModRegistry.ITEMS.register(modBus);
        ModRegistry.ENTITIES.register(modBus);
        ModRegistry.FEATURES.register(modBus);
        ModRegistry.ARMOR_MATERIALS.register(modBus);
        ModRegistry.TABS.register(modBus);
        modBus.addListener(TitanRiftMod::onAttributes);
        modBus.addListener(TitanRiftMod::onSpawnPlacements);
    }

    private static void onAttributes(EntityAttributeCreationEvent e) {
        e.put(ModRegistry.RIFT_STALKER.get(), RiftMobs.RiftStalker.createAttributes().build());
        e.put(ModRegistry.CRYSTAL_GOLEM.get(), RiftMobs.CrystalGolem.createAttributes().build());
        e.put(ModRegistry.VOID_WISP.get(), RiftMobs.VoidWisp.createAttributes().build());
    }

    private static void onSpawnPlacements(RegisterSpawnPlacementsEvent e) {
        e.register(ModRegistry.RIFT_STALKER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
        e.register(ModRegistry.CRYSTAL_GOLEM.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
        e.register(ModRegistry.VOID_WISP.get(), SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
                Monster::checkAnyLightMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.OR);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
