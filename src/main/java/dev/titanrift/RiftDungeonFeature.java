package dev.titanrift;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Underground "Rift Vault": a sealed 11x5x11 room of rift bricks with crystal pillars,
 * a monster spawner on a pedestal and two loot chests.
 */
public class RiftDungeonFeature extends Feature<NoneFeatureConfiguration> {
    private static final ResourceKey<LootTable> LOOT =
            ResourceKey.create(Registries.LOOT_TABLE, TitanRiftMod.id("chests/rift_dungeon"));

    public RiftDungeonFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        BlockPos o = ctx.origin();
        RandomSource random = ctx.random();

        // only generate inside solid rock
        int solid = 0, total = 0;
        for (int dx = -6; dx <= 6; dx += 2)
            for (int dy = -1; dy <= 5; dy += 2)
                for (int dz = -6; dz <= 6; dz += 2) {
                    total++;
                    BlockState s = level.getBlockState(o.offset(dx, dy, dz));
                    if (!s.isAir() && s.getFluidState().isEmpty()) solid++;
                }
        if (solid * 100 < total * 70) return false;

        BlockState bricks = ModRegistry.RIFT_BRICKS.get().defaultBlockState();
        BlockState crystal = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int dx = -6; dx <= 6; dx++)
            for (int dz = -6; dz <= 6; dz++)
                for (int dy = -1; dy <= 5; dy++) {
                    boolean shell = Math.abs(dx) == 6 || Math.abs(dz) == 6 || dy == -1 || dy == 5;
                    BlockState state = shell ? ((dy == -1 && random.nextInt(8) == 0) ? crystal : bricks) : air;
                    level.setBlock(o.offset(dx, dy, dz), state, 2);
                }

        for (int sx : new int[]{-3, 3})
            for (int sz : new int[]{-3, 3}) {
                for (int dy = 0; dy <= 3; dy++) level.setBlock(o.offset(sx, dy, sz), bricks, 2);
                level.setBlock(o.offset(sx, 4, sz), crystal, 2);
            }

        level.setBlock(o, bricks, 2);
        BlockPos spawnerPos = o.above();
        level.setBlock(spawnerPos, Blocks.SPAWNER.defaultBlockState(), 2);
        if (level.getBlockEntity(spawnerPos) instanceof SpawnerBlockEntity spawner) {
            spawner.setEntityId(random.nextInt(3) == 0 ? ModRegistry.CRYSTAL_GOLEM.get() : ModRegistry.RIFT_STALKER.get(), random);
        }

        placeChest(level, o.offset(-5, 0, 0), Direction.EAST, random);
        placeChest(level, o.offset(5, 0, 0), Direction.WEST, random);
        return true;
    }

    private static void placeChest(WorldGenLevel level, BlockPos pos, Direction facing, RandomSource random) {
        level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing), 2);
        RandomizableContainer.setBlockEntityLootTable(level, random, pos, LOOT);
    }
}
