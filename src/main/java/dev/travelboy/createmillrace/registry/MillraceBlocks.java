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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
/**
 * Blocks and their items: the 7x7, 9x9 and 11x11 water wheels (the centre block), the invisible structure block that
 * fills the rest of a big wheel's square, and the Water Wheel Bearing. The structure block has no item or drops.
 */

public final class MillraceBlocks {
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreateMillrace.MOD_ID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreateMillrace.MOD_ID);

	public static final Map<WheelSize, RegistryObject<BigWaterWheelBlock>> WHEELS = new EnumMap<>(WheelSize.class);
	public static final Map<WheelSize, RegistryObject<BigWaterWheelBlockItem>> WHEEL_ITEMS = new EnumMap<>(WheelSize.class);

	static {
		for (WheelSize size : WheelSize.values()) {
			RegistryObject<BigWaterWheelBlock> block = BLOCKS.register(size.id(), () -> new BigWaterWheelBlock(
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

	public static final RegistryObject<BigWheelStructuralBlock> STRUCTURE = BLOCKS.register("water_wheel_structure",
		() -> new BigWheelStructuralBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.PODZOL)
			.strength(2.5f)
			.sound(SoundType.WOOD)
			.noOcclusion()
			.noLootTable()
			.pushReaction(PushReaction.BLOCK)));

	public static final RegistryObject<WaterWheelBearingBlock> WATER_WHEEL_BEARING = BLOCKS.register("water_wheel_bearing",
		() -> new WaterWheelBearingBlock(BlockBehaviour.Properties.of()
			.mapColor(MapColor.PODZOL)
			.strength(2f, 6f)
			.sound(SoundType.WOOD)
			.noOcclusion()));

	public static final RegistryObject<BlockItem> WATER_WHEEL_BEARING_ITEM = ITEMS.register("water_wheel_bearing",
		() -> new BlockItem(WATER_WHEEL_BEARING.get(), new Item.Properties()));

	private MillraceBlocks() {}
}
