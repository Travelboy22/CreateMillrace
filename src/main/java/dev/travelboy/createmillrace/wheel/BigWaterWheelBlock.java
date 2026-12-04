package dev.travelboy.createmillrace.wheel;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import dev.travelboy.createmillrace.registry.MillraceBlockEntities;
import dev.travelboy.createmillrace.registry.MillraceBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The centre block of a 7x7, 9x9 or 11x11 water wheel. It fills the rest of the wheel with invisible
 * {@link BigWheelStructuralBlock}s. Only horizontal axes: the spin rule needs a "bottom" and "sides".
 */
public class BigWaterWheelBlock extends RotatedPillarKineticBlock implements IBE<BigWaterWheelBlockEntity> {
	private final WheelSize size;

	public BigWaterWheelBlock(Properties properties, WheelSize size) {
		super(properties);
		this.size = size;
	}

	public WheelSize size() {
		return size;
	}

	/** Axis this wheel would get if placed now (horizontal only). */
	public Axis axisForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		Axis axis = state == null ? Axis.Y : state.getValue(AXIS);
		if (axis == Axis.Y)
			axis = context.getHorizontalDirection().getAxis();
		return axis;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Axis axis = axisForPlacement(context);
		BlockPos pos = context.getClickedPos();
		for (BlockPos p : structurePositions(pos, axis, size))
			if (!context.getLevel().getBlockState(p).canBeReplaced())
				return null;
		return defaultBlockState().setValue(AXIS, axis);
	}

	/** Every structural block position around a wheel at {@code centre} (the centre itself excluded). */
	public static List<BlockPos> structurePositions(BlockPos centre, Axis axis, WheelSize size) {
		List<BlockPos> list = new ArrayList<>();
		Direction across = SpinRule.across(axis);
		int hw = size.halfWidth();
		for (int u = -hw; u <= hw; u++)
			for (int v = -hw; v <= hw; v++)
				if (u != 0 || v != 0)
					list.add(centre.relative(across, u).above(v));
		return list;
	}

	/** Direction a structural block at plane offset (u, v) points: one step toward the centre. */
	public static Direction towardsCentre(Axis axis, int u, int v) {
		Direction across = SpinRule.across(axis);
		if (Math.abs(u) >= Math.abs(v))
			return u > 0 ? across.getOpposite() : across;
		return v > 0 ? Direction.DOWN : Direction.UP;
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @org.jetbrains.annotations.Nullable net.minecraft.world.entity.LivingEntity placer, ItemStack stack) {
		super.setPlacedBy(level, pos, state, placer, stack);
		if (placer instanceof Player player)
			dev.travelboy.createmillrace.book.MillraceTrigger.fire(player, "wheel_built");
	}

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean isMoving) {
		super.onPlace(state, level, pos, oldState, isMoving);
		if (!level.getBlockTicks().hasScheduledTick(pos, this))
			level.scheduleTick(pos, this, 1);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Axis axis = state.getValue(AXIS);
		Direction across = SpinRule.across(axis);
		int hw = size.halfWidth();
		for (int u = -hw; u <= hw; u++) {
			for (int v = -hw; v <= hw; v++) {
				if (u == 0 && v == 0)
					continue;
				BlockPos p = pos.relative(across, u).above(v);
				BlockState required = MillraceBlocks.STRUCTURE.get().defaultBlockState()
					.setValue(BigWheelStructuralBlock.FACING, towardsCentre(axis, u, v));
				BlockState occupied = level.getBlockState(p);
				if (occupied == required)
					continue;
				if (!occupied.canBeReplaced()) {
					level.destroyBlock(pos, true);
					return;
				}
				level.setBlockAndUpdate(p, required);
			}
		}
		withBlockEntityDo(level, pos, BigWaterWheelBlockEntity::updateWater);
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
		Player player, InteractionHand hand, BlockHitResult hit) {
		return onBlockEntityUseItemOn(level, pos, be -> be.applyMaterial(player, hand, stack));
	}

	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		return InteractionResult.PASS;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.ENTITYBLOCK_ANIMATED;
	}

	@Override
	public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
		return face.getAxis() == state.getValue(AXIS);
	}

	@Override
	public Axis getRotationAxis(BlockState state) {
		return state.getValue(AXIS);
	}

	@Override
	public float getParticleTargetRadius() {
		return size.ring + 0.5f;
	}

	@Override
	public float getParticleInitialRadius() {
		return size.ring + 0.25f;
	}

	@Override
	public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return false;
	}

	@Override
	public Class<BigWaterWheelBlockEntity> getBlockEntityClass() {
		return BigWaterWheelBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends BigWaterWheelBlockEntity> getBlockEntityType() {
		return MillraceBlockEntities.BIG_WATER_WHEEL.get();
	}
}
