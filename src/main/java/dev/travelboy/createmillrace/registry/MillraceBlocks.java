package dev.travelboy.createmillrace.registry;

import java.util.EnumMap;
import java.util.Map;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.bearing.WaterWheelBearingBlock;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlock;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlockItem;
import dev.travelboy.createmillrace.wheel.BigWheelStructuralBlock;
import dev.travelboy.createmillrace.wheel.WheelSize;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
/**
 * Blocks and their items: the 7x7, 9x9 and 11x11 water wheels (the centre block), the invisible structure block that
 * fills the rest of a big wheel's square, and the Water Wheel Bearing. The structure block has no item or drops.
 */

public final class MillraceBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CreateMillrace.MOD_ID);
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CreateMillrace.MOD_ID);

	public static final Map<WheelSize, DeferredBlock<BigWaterWheelBlock>> WHEELS = new EnumMap<>(WheelSize.class);
	public static final Map<WheelSize, DeferredItem<BigWaterWheelBlockItem>> WHEEL_ITEMS = new EnumMap<>(WheelSize.class);

	static {
		for (WheelSize size : WheelSize.values()) {
			DeferredBlock<BigWaterWheelBlock> block = BLOCKS.register(size.id(), () -> new BigWaterWheelBlock(
				BlockBehaviour.Properties.of()
					.mapColor(MapColor.PODZOL)
					.strength(2.5f)
					.sound(SoundType.WOOD)
					.noOcclusion()
					.pushReaction(PushReaction.BLOCK), size));
			WHEELS.put(size, block);
			WHEEL_ITEMS.put(size, ITEMS.register(size.id(), () -> new BigWaterWheelBlockItem(block.get(), new Item.Properties())));
		}
	}

	public static final DeferredBlock<BigWheelStructuralBlock> STRUCTURE = BLOCKS.register("water_wheel_structure",
		() -> new BigWheelStructuralBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.PODZOL)
			.strength(2.5f)
			.sound(SoundType.WOOD)
			.noOcclusion()
			.noLootTable()
			.pushReaction(PushReaction.BLOCK)));

	public static final DeferredBlock<WaterWheelBearingBlock> WATER_WHEEL_BEARING = BLOCKS.register("water_wheel_bearing",
		() -> new WaterWheelBearingBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.PODZOL)
			.strength(2f, 6f)
			.sound(SoundType.WOOD)
			.noOcclusion()));

	public static final DeferredItem<BlockItem> WATER_WHEEL_BEARING_ITEM = ITEMS.registerSimpleBlockItem(WATER_WHEEL_BEARING);

	private MillraceBlocks() {}
}
