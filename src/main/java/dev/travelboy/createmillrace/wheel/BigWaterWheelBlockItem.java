package dev.travelboy.createmillrace.wheel;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;

/** Places the wheel centre; if the clicked spot is too cramped it tries one block further out, like Create's. */
public class BigWaterWheelBlockItem extends BlockItem {
	public BigWaterWheelBlockItem(BigWaterWheelBlock block, Properties properties) {
		super(block, properties);
	}

	public WheelSize size() {
		return ((BigWaterWheelBlock) getBlock()).size();
	}

	@Override
	public InteractionResult place(BlockPlaceContext ctx) {
		InteractionResult result = super.place(ctx);
		if (result != InteractionResult.FAIL)
			return result;
		Direction face = ctx.getClickedFace();
		if (face.getAxis() != ((BigWaterWheelBlock) getBlock()).axisForPlacement(ctx))
			result = super.place(BlockPlaceContext.at(ctx, ctx.getClickedPos().relative(face, size().ring - 1), face));
		if (result == InteractionResult.FAIL && ctx.getPlayer() != null && ctx.getLevel().isClientSide)
			ctx.getPlayer().displayClientMessage(Component.translatable("createmillrace.wheel.not_enough_space",
				size().span() - 2, size().span() - 2).withStyle(ChatFormatting.RED), true);
		return result;
	}

	@Override
	public void appendHoverText(ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.Level level,
		List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.translatable("createmillrace.wheel.tooltip", size().span() - 2, size().span() - 2)
			.withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.translatable("createmillrace.wheel.tooltip_rule").withStyle(ChatFormatting.DARK_GRAY));
	}
}
