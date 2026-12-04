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
		boolean bearing) {
		new LangBuilder("createmillrace").translate("goggles.wheel", size).forGoggles(tooltip);
		new LangBuilder("createmillrace").translate("goggles.material")
			.space()
			.add(material.displayName().copy().withStyle(ChatFormatting.GOLD))
			.style(ChatFormatting.GRAY)
			.forGoggles(tooltip, 1);
		if (bearing && water.cells() <= 1 && water.direction() == 0)
			return;

		line(tooltip, "goggles.bottom", water.bottom(), water.cells(), water.bottomOk());
		line(tooltip, "goggles.side_a", water.negativeSide(), water.cells(), water.negativeOk());
		line(tooltip, "goggles.side_b", water.positiveSide(), water.cells(), water.positiveOk());

		String hint;
		if (water.direction() != 0)
			hint = "goggles.turning";
		else if (!water.bottomOk())
			hint = "goggles.need_bottom";
		else if (water.positiveOk() && water.negativeOk())
			hint = "goggles.both_sides";
		else
			hint = "goggles.need_side";
		new LangBuilder("createmillrace").translate(hint, water.needed())
			.style(water.direction() != 0 ? ChatFormatting.DARK_GREEN : ChatFormatting.RED)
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
