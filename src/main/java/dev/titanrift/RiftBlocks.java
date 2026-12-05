package dev.titanrift;

import dev.titanrift.RiftPortals.RiftTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Custom blocks: the Titan Rift portal surface and the Rift Launch Pad. */
public final class RiftBlocks {
    private RiftBlocks() {}

    /** The swirling portal surface inside a titan-block frame. Links the Nether and the Titan Rift. */
    public static class RiftPortalBlock extends Block implements Portal {
        public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
        protected static final VoxelShape X_AXIS_AABB = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
        protected static final VoxelShape Z_AXIS_AABB = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);

        public RiftPortalBlock(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return state.getValue(AXIS) == Direction.Axis.Z ? Z_AXIS_AABB : X_AXIS_AABB;
        }

        @Override
        protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                         LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
            Direction.Axis dirAxis = direction.getAxis();
            boolean inPlane = dirAxis == Direction.Axis.Y || dirAxis == state.getValue(AXIS);
            if (inPlane && !neighbor.is(this) && !neighbor.is(ModRegistry.TITAN_BLOCK.get())) {
                return Blocks.AIR.defaultBlockState();   // frame broken -> portal collapses
            }
            return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
        }

        @Override
        protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            if (entity.canUsePortal(false)) {
                entity.setAsInsidePortal(this, pos);
            }
        }

        @Override
        public int getPortalTransitionTime(ServerLevel level, Entity entity) {
            if (entity instanceof Player player) {
                return Math.max(0, level.getGameRules().getInt(player.getAbilities().invulnerable
                        ? GameRules.RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY
                        : GameRules.RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY));
            }
            return 0;
        }

        @Nullable
        @Override
        public DimensionTransition getPortalDestination(ServerLevel level, Entity entity, BlockPos pos) {
            return RiftTeleporter.getTransition(level, entity, pos);
        }

        @Override
        public Transition getLocalTransition() {
            return Transition.CONFUSION;
        }

        @Override
        public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
            if (random.nextInt(100) == 0) {
                level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5f, random.nextFloat() * 0.4f + 0.8f, false);
            }
            for (int i = 0; i < 4; i++) {
                double x = pos.getX() + random.nextDouble();
                double y = pos.getY() + random.nextDouble();
                double z = pos.getZ() + random.nextDouble();
                level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, x, y, z,
                        (random.nextFloat() - 0.5) * 0.3, (random.nextFloat() - 0.5) * 0.3, (random.nextFloat() - 0.5) * 0.3);
            }
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(AXIS);
        }
    }

    /** Mechanic: stepping on the pad launches living entities high into the air (no fall damage). */
    public static class LaunchPadBlock extends Block {
        protected static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);

        public LaunchPadBlock(Properties properties) {
            super(properties);
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return SHAPE;
        }

        @Override
        public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
            if (entity instanceof LivingEntity && !entity.isSteppingCarefully()) {
                Vec3 m = entity.getDeltaMovement();
                entity.setDeltaMovement(m.x, 1.6, m.z);
                entity.hasImpulse = true;
                entity.fallDistance = 0;
                if (!level.isClientSide) {
                    level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1.0f, 1.4f);
                }
            }
            super.stepOn(level, pos, state, entity);
        }
    }
}
