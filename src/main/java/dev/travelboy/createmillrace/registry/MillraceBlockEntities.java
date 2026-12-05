package dev.travelboy.createmillrace.registry;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.bearing.WaterWheelBearingBlockEntity;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
/** Block entity types: one shared by the three big wheel sizes, and the Water Wheel Bearing's. */

public final class MillraceBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> TYPES =
		DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CreateMillrace.MOD_ID);

	public static final RegistryObject<BlockEntityType<BigWaterWheelBlockEntity>> BIG_WATER_WHEEL =
		TYPES.register("big_water_wheel", () -> BlockEntityType.Builder.of(
			(pos, state) -> new BigWaterWheelBlockEntity(MillraceBlockEntities.BIG_WATER_WHEEL.get(), pos, state),
			MillraceBlocks.WHEELS.values().stream().map(b -> (Block) b.get()).toArray(Block[]::new)).build(null));

	public static final RegistryObject<BlockEntityType<WaterWheelBearingBlockEntity>> WATER_WHEEL_BEARING =
		TYPES.register("water_wheel_bearing", () -> BlockEntityType.Builder.of(
			(pos, state) -> new WaterWheelBearingBlockEntity(MillraceBlockEntities.WATER_WHEEL_BEARING.get(), pos, state),
			MillraceBlocks.WATER_WHEEL_BEARING.get()).build(null));

	private MillraceBlockEntities() {}
}
