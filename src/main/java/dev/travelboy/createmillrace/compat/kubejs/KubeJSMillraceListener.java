package dev.travelboy.createmillrace.compat.kubejs;

import org.jetbrains.annotations.Nullable;

import dev.latvian.mods.kubejs.script.ScriptType;
import dev.travelboy.createmillrace.api.MillraceHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Turns Millrace's Java hooks into KubeJS events, posting only when a script listens. */
final class KubeJSMillraceListener implements MillraceHooks.Listener {
	@Override
	public void wheelOutput(MillraceHooks.WheelOutput output) {
		if (MillraceJSEvents.WHEEL_OUTPUT.hasListeners())
			MillraceJSEvents.WHEEL_OUTPUT.post(ScriptType.SERVER, new WheelOutputKubeEvent(output));
	}

	@Override
	public boolean materialApplying(Level level, BlockPos pos, @Nullable Player player, ResourceLocation material,
		boolean bearing) {
		if (!MillraceJSEvents.MATERIAL_APPLIED.hasListeners())
			return true;
		return !MillraceJSEvents.MATERIAL_APPLIED.post(ScriptType.SERVER,
			new MaterialAppliedKubeEvent(level, pos, player, material, bearing)).interruptFalse();
	}

	@Nullable
	@Override
	public Boolean wheelShape(Level level, BlockPos bearing, int reach, int layers, float rimFill, int spokes,
		int spokesNeeded, boolean passes) {
		if (!MillraceJSEvents.WHEEL_SHAPE.hasListeners())
			return null;
		WheelShapeKubeEvent e = new WheelShapeKubeEvent(level, bearing, reach, layers, rimFill, spokes, spokesNeeded, passes);
		MillraceJSEvents.WHEEL_SHAPE.post(ScriptType.SERVER, e);
		return e.getAllowed();
	}
}
