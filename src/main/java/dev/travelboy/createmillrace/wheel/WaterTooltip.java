package dev.travelboy.createmillrace.wheel;

import java.util.List;

import net.createmod.catnip.lang.LangBuilder;

import dev.travelboy.createmillrace.material.AppliedMaterial;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Goggle lines shared by big wheels and the bearing. */
public final class WaterTooltip {
	private WaterTooltip() {}

	public static void add(List<Component> tooltip, AppliedMaterial material, SpinRule.Result water, String size,
		boolean bearing, net.minecraft.core.Direction.Axis axis, dev.travelboy.createmillrace.compat.PickyWheels.Factors picky) {
		net.minecraft.core.Direction plus = SpinRule.across(axis == null ? net.minecraft.core.Direction.Axis.Z : axis);
		new LangBuilder("createmillrace").translate("goggles.wheel", size).forGoggles(tooltip);
		new LangBuilder("createmillrace").translate("goggles.material")
			.space()
			.add(material.displayName().copy().withStyle(ChatFormatting.GOLD))
			.style(ChatFormatting.GRAY)
			.forGoggles(tooltip, 1);
		if (bearing && water.cells() <= 1 && water.direction() == 0)
			return;

		if (water.byFlow()) {
			// turned by the river under it: only that matters
			line(tooltip, "goggles.bottom_flow", water.bottomFlow(), water.cells(), true);
			if (!picky.stops())
				new LangBuilder("createmillrace").translate("goggles.turning")
					.style(ChatFormatting.DARK_GREEN)
					.forGoggles(tooltip, 1);
			picky(tooltip, picky);
			return;
		}
		line(tooltip, "goggles.bottom", water.bottom(), water.cells(), water.bottomOk());
		if (water.flowMode())
			line(tooltip, "goggles.bottom_flow", water.bottomFlow(), water.cells(), water.bottomFlowOk());
		// Only the side that matters: the driving side while it turns, and a side that holds no water only when
		// neither does (so a turning wheel never shows "0/9" on its other side, which reads like missing power).
		boolean showNeg, showPos;
		if (water.direction() != 0) {
			showNeg = water.negativeOk();
			showPos = water.positiveOk();
		} else {
			boolean none = water.negativeSide() == 0 && water.positiveSide() == 0;
			showNeg = none || water.negativeSide() > 0;
			showPos = none || water.positiveSide() > 0;
		}
		if (showNeg)
			side(tooltip, plus.getOpposite(), water.negativeSide(), water.cells(), water.negativeOk());
		if (showPos)
			side(tooltip, plus, water.positiveSide(), water.cells(), water.positiveOk());

		String hint;
		if (water.direction() != 0)
			hint = "goggles.turning";
		else if (water.flowMode())
			hint = "goggles.need_flow";
		else if (!water.bottomOk())
			hint = "goggles.need_bottom";
		else if (water.positiveOk() && water.negativeOk())
			hint = "goggles.both_sides";
		else
			hint = "goggles.need_side";
		// when Picky Wheels' rules stop a wheel the water would turn, its red line below says why instead
		if (!(water.direction() != 0 && picky.stops()))
			new LangBuilder("createmillrace").translate(hint, water.needed())
				.style(water.direction() != 0 ? ChatFormatting.DARK_GREEN : ChatFormatting.RED)
				.forGoggles(tooltip, 1);
		picky(tooltip, picky);
	}

	/** The Create Picky Wheels line, when its rules apply to the wheel. */
	private static void picky(List<Component> tooltip, dev.travelboy.createmillrace.compat.PickyWheels.Factors picky) {
		if (picky.state() == 0)
			return;
		String key = switch (picky.state()) {
			case 1 -> "goggles.picky.outside";
			case 4 -> "goggles.picky.needs_large";
			case 3 -> "goggles.picky.large";
			default -> "goggles.picky.small";
		};
		new LangBuilder("createmillrace").translate(key, String.format(java.util.Locale.ROOT, "%.2f", picky.speed()),
				String.format(java.util.Locale.ROOT, "%.2f", picky.stress()))
			.style(picky.stops() ? ChatFormatting.RED : ChatFormatting.GRAY)
			.forGoggles(tooltip, 1);
	}

	private static void side(List<Component> tooltip, net.minecraft.core.Direction dir, int count, int cells, boolean ok) {
		new LangBuilder("createmillrace").translate("goggles.side", Component.translatable("createmillrace.direction." + dir.getName()))
			.space()
			.add(Component.literal(count + "/" + cells).withStyle(ok ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY))
			.style(ChatFormatting.GRAY)
			.forGoggles(tooltip, 1);
	}

	private static void line(List<Component> tooltip, String key, int count, int cells, boolean ok) {
		new LangBuilder("createmillrace").translate(key)
			.space()
			.add(Component.literal(count + "/" + cells).withStyle(ok ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY))
			.style(ChatFormatting.GRAY)
			.forGoggles(tooltip, 1);
	}
}
