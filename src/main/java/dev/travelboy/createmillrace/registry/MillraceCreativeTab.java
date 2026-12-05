package dev.travelboy.createmillrace.registry;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.wheel.WheelSize;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
/** The mod's creative tab: the three big wheels and the bearing. */

public final class MillraceCreativeTab {
	public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateMillrace.MOD_ID);

	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
		.title(Component.translatable("itemGroup.createmillrace"))
		.icon(() -> new ItemStack(MillraceBlocks.WHEEL_ITEMS.get(WheelSize.SEVEN).get()))
		.displayItems((params, out) -> {
			for (WheelSize size : WheelSize.values())
				out.accept(MillraceBlocks.WHEEL_ITEMS.get(size).get());
			out.accept(MillraceBlocks.WATER_WHEEL_BEARING_ITEM.get());
		})
		.build());

	private MillraceCreativeTab() {}
}
