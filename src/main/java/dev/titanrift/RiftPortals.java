package dev.titanrift;

import dev.titanrift.RiftBlocks.RiftPortalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Portal frame detection and Nether <-> Titan Rift travel. */
public final class RiftPortals {
    private RiftPortals() {}

    /**
     * Detects a rectangular frame of Titan Blocks (like a nether portal: interior 2..21 wide, 3..21 tall,
     * corners optional) around a given empty position.
     */
    public static final class RiftPortalShape {
        private static final int MAX = 21;

        private final BlockPos bottomLeft;
        private final Direction.Axis axis;
        private final int width;
        private final int height;

        private RiftPortalShape(BlockPos bottomLeft, Direction.Axis axis, int width, int height) {
            this.bottomLeft = bottomLeft;
            this.axis = axis;
            this.width = width;
            this.height = height;
        }

        @Nullable
        public static RiftPortalShape find(LevelReader level, BlockPos pos) {
            RiftPortalShape s = detect(level, pos, Direction.Axis.X);
            return s != null ? s : detect(level, pos, Direction.Axis.Z);
        }

        @Nullable
        private static RiftPortalShape detect(LevelReader level, BlockPos start, Direction.Axis axis) {
            Direction pos = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
            Direction neg = pos.getOpposite();
            BlockPos p = start;

            int n = 0;
            while (empty(level, p.below()) && n++ < MAX) p = p.below();
            if (!frame(level, p.below())) return null;

            n = 0;
            while (empty(level, p.relative(neg)) && frame(level, p.relative(neg).below()) && n++ < MAX) p = p.relative(neg);
            if (!frame(level, p.relative(neg))) return null;

            int w = 0;
            while (w <= MAX && empty(level, p.relative(pos, w)) && frame(level, p.relative(pos, w).below())) w++;
            if (w < 2 || w > MAX || !frame(level, p.relative(pos, w))) return null;

            for (int h = 0; h <= MAX; h++) {
                boolean allEmpty = true, allFrame = true;
                for (int i = 0; i < w; i++) {
                    BlockPos b = p.relative(pos, i).above(h);
                    if (!empty(level, b)) allEmpty = false;
                    if (!frame(level, b)) allFrame = false;
                }
                if (allFrame) {
                    return (h >= 3) ? new RiftPortalShape(p, axis, w, h) : null;
                }
                if (!allEmpty) return null;
                if (!frame(level, p.relative(neg).above(h)) || !frame(level, p.relative(pos, w).above(h))) return null;
            }
            return null;
        }

        public void createPortalBlocks(LevelAccessor level) {
            Direction pos = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
            BlockState state = ModRegistry.RIFT_PORTAL.get().defaultBlockState().setValue(RiftPortalBlock.AXIS, axis);
            for (int i = 0; i < width; i++) {
                for (int j = 0; j < height; j++) {
                    level.setBlock(bottomLeft.relative(pos, i).above(j), state, 18);
                }
            }
        }

        private static boolean empty(LevelReader level, BlockPos p) {
            return level.getBlockState(p).isAir();
        }

        private static boolean frame(LevelReader level, BlockPos p) {
            return level.getBlockState(p).is(ModRegistry.TITAN_BLOCK.get());
        }
    }

    /** Nether <-> Titan Rift travel (1:1 coordinates). Finds an existing portal or builds one. */
    public static final class RiftTeleporter {
        private static final int SEARCH_RADIUS = 16;

        private RiftTeleporter() {}

        @Nullable
        public static DimensionTransition getTransition(ServerLevel from, Entity entity, BlockPos portalPos) {
            boolean toRift = from.dimension() == Level.NETHER;
            ServerLevel dest = from.getServer().getLevel(toRift ? ModRegistry.TITAN_RIFT_LEVEL : Level.NETHER);
            if (dest == null) return null;

            int y = toRift ? 90 : Mth.clamp(portalPos.getY(), 40, 110);
            BlockPos target = new BlockPos(portalPos.getX(), y, portalPos.getZ());

            BlockPos portal = findPortal(dest, target);
            if (portal == null) {
                portal = createPortal(dest, target, toRift);
            }
            while (dest.getBlockState(portal.below()).is(ModRegistry.RIFT_PORTAL.get())) portal = portal.below();

            Direction.Axis axis = dest.getBlockState(portal).getValue(RiftPortalBlock.AXIS);
            Direction perp = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
            BlockPos stand = portal.relative(perp);
            Direction side = perp;
            for (Direction d : new Direction[]{perp, perp.getOpposite()}) {
                BlockPos s = portal.relative(d);
                if (free(dest, s) && free(dest, s.above())) {
                    stand = s;
                    side = d;
                    break;
                }
            }
            Vec3 pos = Vec3.atBottomCenterOf(stand);
            float yaw = side.getOpposite().toYRot();
            return new DimensionTransition(dest, pos, Vec3.ZERO, yaw, entity.getXRot(),
                    DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET));
        }

        private static boolean free(ServerLevel level, BlockPos p) {
            return level.getBlockState(p).getCollisionShape(level, p).isEmpty();
        }

        @Nullable
        private static BlockPos findPortal(ServerLevel level, BlockPos center) {
            BlockPos best = null;
            double bestDist = Double.MAX_VALUE;
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
                for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
                    for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++) {
                        m.set(center.getX() + dx, y, center.getZ() + dz);
                        if (level.getBlockState(m).is(ModRegistry.RIFT_PORTAL.get())) {
                            double d = m.distSqr(center);
                            if (d < bestDist) {
                                bestDist = d;
                                best = m.immutable();
                            }
                        }
                    }
                }
            }
            return best;
        }

        /** Builds a platform + 4x5 titan frame + portal (axis X). Returns the lowest portal block. */
        private static BlockPos createPortal(ServerLevel level, BlockPos base, boolean toRift) {
            BlockState floor = (toRift ? ModRegistry.RIFT_BRICKS.get() : Blocks.OBSIDIAN).defaultBlockState();
            BlockState air = Blocks.AIR.defaultBlockState();
            BlockState titan = ModRegistry.TITAN_BLOCK.get().defaultBlockState();
            BlockState portal = ModRegistry.RIFT_PORTAL.get().defaultBlockState().setValue(RiftPortalBlock.AXIS, Direction.Axis.X);

            for (int dx = -3; dx <= 4; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    level.setBlock(base.offset(dx, -1, dz), floor, 3);
                    for (int dy = 0; dy <= 4; dy++) level.setBlock(base.offset(dx, dy, dz), air, 3);
                }
            }
            for (int i = -1; i <= 2; i++) {
                for (int j = -1; j <= 3; j++) {
                    boolean edge = i == -1 || i == 2 || j == -1 || j == 3;
                    level.setBlock(base.offset(i, j, 0), edge ? titan : portal, 18);
                }
            }
            return base;
        }
    }
}
