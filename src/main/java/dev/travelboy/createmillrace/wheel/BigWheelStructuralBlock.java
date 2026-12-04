package dev.travelboy.createmillrace.wheel;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.equipment.goggles.IProxyHoveringInformation;
import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Invisible filler for big wheels. {@link #FACING} points one step toward the centre; following it leads to the
 * {@link BigWaterWheelBlock}. Works like Create's water wheel structure block, for chains of any length.
 */
public class BigWheelStructuralBlock extends DirectionalBlock implements IWrenchable, IProxyHoveringInformation {
	public static final MapCodec<BigWheelStructuralBlock> CODEC = simpleCodec(BigWheelStructuralBlock::new);
	private static final int MAX_CHAIN = 16;

	public BigWheelStructuralBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends DirectionalBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
		super.createBlockStateDefinition(builder.add(FACING));
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public PushReaction getPistonPushReaction(BlockState state) {
		return PushReaction.BLOCK;
	}

	/** The wheel centre this block belongs to (or the end of its chain if broken). */
	public static BlockPos getMaster(BlockGetter level, BlockPos pos, BlockState state) {
		BlockPos current = pos;
		BlockState currentState = state;
		for (int i = 0; i < MAX_CHAIN; i++) {
			BlockPos next = current.relative(currentState.getValue(FACING));
			BlockState nextState = level.getBlockState(next);
			if (!(nextState.getBlock() instanceof BigWheelStructuralBlock))
				return next;
			current = next;
			currentState = nextState;
		}
		return current;
	}

	public static boolean stillValid(BlockGetter level, BlockPos pos, BlockState state) {
		if (!(state.getBlock() instanceof BigWheelStructuralBlock))
			return false;
		BlockPos master = getMaster(level, pos, state);
		BlockState masterState = level.getBlockState(master);
		if (!(masterState.getBlock() instanceof BigWaterWheelBlock wheel))
			return false;
		var axis = masterState.getValue(BigWaterWheelBlock.AXIS);
		if (state.getValue(FACING).getAxis() == axis)
			return false;
		// must lie in the wheel's plane and within its square
		BlockPos d = pos.subtract(master);
		if (axis.choose(d.getX(), d.getY(), d.getZ()) != 0)
			return false;
		int hw = wheel.size().halfWidth();
		return Math.abs(d.getX()) <= hw && Math.abs(d.getY()) <= hw && Math.abs(d.getZ()) <= hw;
	}

	@Override
	public InteractionResult onWrenched(BlockState state, UseOnContext context) {
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult onSneakWrenched(BlockState state, UseOnContext context) {
		BlockPos clicked = context.getClickedPos();
		Level level = context.getLevel();
		if (stillValid(level, clicked, state)) {
			BlockPos master = getMaster(level, clicked, state);
			context = new UseOnContext(level, context.getPlayer(), context.getHand(), context.getItemInHand(),
				new BlockHitResult(context.getClickLocation(), context.getClickedFace(), master, context.isInside()));
			state = level.getBlockState(master);
		}
		return IWrenchable.super.onSneakWrenched(state, context);
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
		Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stillValid(level, pos, state))
			return ItemInteractionResult.FAIL;
		if (!(level.getBlockEntity(getMaster(level, pos, state)) instanceof BigWaterWheelBlockEntity be))
			return ItemInteractionResult.FAIL;
		return be.applyMaterial(player, hand, stack);
	}

	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos,
		Player player) {
		BlockState master = level.getBlockState(getMaster(level, pos, state));
		if (master.getBlock() instanceof BigWaterWheelBlock)
			return new ItemStack(master.getBlock());
		return ItemStack.EMPTY;
	}

	@Override
	protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
		if (stillValid(level, pos, state))
			level.destroyBlock(getMaster(level, pos, state), true);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (stillValid(level, pos, state)) {
			BlockPos master = getMaster(level, pos, state);
			level.destroyBlockProgress(master.hashCode(), master, -1);
			if (!level.isClientSide() && player.isCreative())
				level.destroyBlock(master, false);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level,
		BlockPos pos, BlockPos facingPos) {
		if (stillValid(level, pos, state)) {
			BlockPos master = getMaster(level, pos, state);
			BlockState masterState = level.getBlockState(master);
			if (!level.getBlockTicks().hasScheduledTick(master, masterState.getBlock()))
				level.scheduleTick(master, masterState.getBlock(), 1);
			return state;
		}
		if (level instanceof Level l && !l.isClientSide() && !l.getBlockTicks().hasScheduledTick(pos, this))
			l.scheduleTick(pos, this, 1);
		return state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!stillValid(level, pos, state))
			level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
	}

	@Override
	public boolean addLandingEffects(BlockState state1, ServerLevel level, BlockPos pos, BlockState state2,
		LivingEntity entity, int numberOfParticles) {
		return true;
	}

	@Override
	public BlockPos getInformationSource(Level level, BlockPos pos, BlockState state) {
		return stillValid(level, pos, state) ? getMaster(level, pos, state) : pos;
	}

	@Override
	public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return false;
	}
}
