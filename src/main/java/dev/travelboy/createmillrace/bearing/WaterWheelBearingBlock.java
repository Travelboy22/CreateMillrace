package dev.travelboy.createmillrace.bearing;

import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.foundation.block.IBE;

import dev.travelboy.createmillrace.registry.MillraceBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Water Wheel Bearing: build a wheel of any blocks in front of it, right-click with an empty hand to assemble.
 * The whole build, including the block on the bearing's face, turns as a Create contraption. Faces sideways only.
 */
public class WaterWheelBearingBlock extends BearingBlock implements IBE<WaterWheelBearingBlockEntity> {

	public WaterWheelBearingBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		if (state == null)
			return null;
		Direction facing = state.getValue(FACING);
		if (facing.getAxis().isVertical()) {
			Direction h = context.getHorizontalDirection().getOpposite();
			if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown())
				h = h.getOpposite();
			state = state.setValue(FACING, h);
		}
		return state;
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
		Player player, InteractionHand hand, BlockHitResult hit) {
		if (!player.mayBuild())
			return ItemInteractionResult.FAIL;
		if (player.isShiftKeyDown())
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		if (stack.isEmpty()) {
			if (level.isClientSide)
				return ItemInteractionResult.SUCCESS;
			withBlockEntityDo(level, pos, WaterWheelBearingBlockEntity::toggleAssembly);
			return ItemInteractionResult.SUCCESS;
		}
		return onBlockEntityUseItemOn(level, pos, be -> be.applyMaterial(player, hand, stack));
	}

	@Override
	public Class<WaterWheelBearingBlockEntity> getBlockEntityClass() {
		return WaterWheelBearingBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends WaterWheelBearingBlockEntity> getBlockEntityType() {
		return MillraceBlockEntities.WATER_WHEEL_BEARING.get();
	}
}
