package dev.travelboy.createmillrace.gametest;

import java.util.List;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;

import dev.travelboy.createmillrace.MillraceConfig;
import dev.travelboy.createmillrace.bearing.WaterWheelBearingBlock;
import dev.travelboy.createmillrace.bearing.WaterWheelBearingBlockEntity;
import dev.travelboy.createmillrace.material.AppliedMaterial;
import dev.travelboy.createmillrace.material.WheelMaterials;
import dev.travelboy.createmillrace.registry.MillraceBlocks;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlock;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlockEntity;
import dev.travelboy.createmillrace.wheel.BigWheelStructuralBlock;
import dev.travelboy.createmillrace.wheel.SpinRule;
import dev.travelboy.createmillrace.wheel.WheelSize;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Dev-only tests (not in the mod jar). Every wheel turns around the Z axis in the middle of a 20x18x9 empty
 * structure, inside a one-block-deep glass slot so the water stays in the wheel's plane.
 */
@GameTestHolder("createmillrace")
@PrefixGameTestTemplate(false)
public class WheelGameTests {
	private static final String T = "empty_wheel";
	private static final java.util.function.BooleanSupplier KUBEJS = () -> net.neoforged.fml.ModList.get().isLoaded("kubejs");
	private static final net.minecraft.resources.ResourceLocation KJS_GOLD = net.minecraft.resources.ResourceLocation.parse("kubejs:gold");
	private static final java.util.function.Function<net.minecraft.world.item.crafting.RecipeHolder<?>, Object> RECIPE_VALUE =
		net.minecraft.world.item.crafting.RecipeHolder::value;
	private static final int CX = 9, CZ = 4;

	// ------------------------------------------------------------------ rig

	/** A glass slot around a wheel of the given ring, with helpers to add water. */
	private record Rig(GameTestHelper h, int ring, int cy, boolean bearing) {
		static Rig of(GameTestHelper h, int ring, boolean bearing) {
			Rig rig = new Rig(h, ring, ring + 2, bearing);
			rig.build();
			return rig;
		}

		BlockPos centre() {
			return new BlockPos(CX, cy, CZ);
		}

		void build() {
			int r = ring;
			for (int x = CX - r - 1; x <= CX + r + 1; x++)
				for (int z = CZ - 1; z <= CZ + 1; z++)
					h.setBlock(new BlockPos(x, cy - r - 1, z), Blocks.STONE);
			for (int x = CX - r - 1; x <= CX + r + 1; x++)
				for (int y = cy - r; y <= cy + r + 1; y++) {
					if (!(bearing && x == CX && y == cy))
						h.setBlock(new BlockPos(x, y, CZ - 1), Blocks.GLASS);
					h.setBlock(new BlockPos(x, y, CZ + 1), Blocks.GLASS);
				}
			for (int y = cy - r; y <= cy + r + 1; y++) {
				h.setBlock(new BlockPos(CX - r - 1, y, CZ), Blocks.GLASS);
				h.setBlock(new BlockPos(CX + r + 1, y, CZ), Blocks.GLASS);
			}
		}

		/** Water sources under the wheel: {@code count} cells of the bottom edge, from the left. */
		Rig bottom(int count) {
			for (int i = 0; i < count; i++)
				h.setBlock(new BlockPos(CX - (ring - 1) + i, cy - ring, CZ), Blocks.WATER);
			return this;
		}

		Rig bottom() {
			return bottom(ring * 2 - 1);
		}

		/** A source above the top corner of one side, so water falls down that side of the ring. */
		Rig side(int s) {
			h.setBlock(new BlockPos(CX + s * (ring - 1), cy + ring + 1, CZ), Blocks.STONE);
			h.setBlock(new BlockPos(CX + s * ring, cy + ring + 1, CZ), Blocks.WATER);
			return this;
		}
	}

	private static BigWaterWheelBlockEntity placeWheel(GameTestHelper h, WheelSize size, BlockPos pos) {
		BlockState state = MillraceBlocks.WHEELS.get(size).get().defaultBlockState()
			.setValue(BigWaterWheelBlock.AXIS, Axis.Z);
		h.setBlock(pos, state);
		return (BigWaterWheelBlockEntity) h.getBlockEntity(pos);
	}

	private static void assertTrue(GameTestHelper h, boolean ok, String message) {
		if (!ok)
			h.fail(message);
	}

	// ------------------------------------------------------------------ placement

	private static void placement(GameTestHelper h, WheelSize size) {
		BlockPos centre = new BlockPos(CX, size.ring + 2, CZ);
		placeWheel(h, size, centre);
		h.succeedWhen(() -> {
			int hw = size.halfWidth();
			for (int u = -hw; u <= hw; u++)
				for (int v = -hw; v <= hw; v++) {
					if (u == 0 && v == 0)
						continue;
					BlockPos p = centre.offset(u, v, 0);
					BlockState s = h.getBlockState(p);
					if (!s.is(MillraceBlocks.STRUCTURE.get()))
						h.fail("no structure at " + u + "," + v);
					if (s.getValue(BigWheelStructuralBlock.FACING) != BigWaterWheelBlock.towardsCentre(Axis.Z, u, v))
						h.fail("structure at " + u + "," + v + " points the wrong way");
				}
			// nothing outside the square
			h.assertBlockNotPresent(MillraceBlocks.STRUCTURE.get(), centre.offset(hw + 1, 0, 0));
			h.assertBlockNotPresent(MillraceBlocks.STRUCTURE.get(), centre.offset(0, 0, 1));
		});
	}

	@GameTest(template = T)
	public static void placement7x7(GameTestHelper h) {
		placement(h, WheelSize.SEVEN);
	}

	@GameTest(template = T)
	public static void placement9x9(GameTestHelper h) {
		placement(h, WheelSize.NINE);
	}

	@GameTest(template = T)
	public static void placement11x11(GameTestHelper h) {
		placement(h, WheelSize.ELEVEN);
	}

	@GameTest(template = T)
	public static void placementBlockedBySolidBlock(GameTestHelper h) {
		BlockPos centre = new BlockPos(CX, 5, CZ);
		h.setBlock(centre.offset(2, 2, 0), Blocks.STONE);
		placeWheel(h, WheelSize.SEVEN, centre);
		// a forced placement next to an obstacle breaks itself on its first tick
		h.succeedWhen(() -> h.assertBlockNotPresent(MillraceBlocks.WHEELS.get(WheelSize.SEVEN).get(), centre));
	}

	@GameTest(template = T)
	public static void breakingStructureBreaksWheel(GameTestHelper h) {
		BlockPos centre = new BlockPos(CX, 5, CZ);
		placeWheel(h, WheelSize.SEVEN, centre);
		h.runAfterDelay(5, () -> {
			h.destroyBlock(centre.offset(-2, -2, 0));
			h.succeedWhen(() -> {
				h.assertBlockNotPresent(MillraceBlocks.WHEELS.get(WheelSize.SEVEN).get(), centre);
				h.assertBlockNotPresent(MillraceBlocks.STRUCTURE.get(), centre.offset(2, 2, 0));
			});
		});
	}

	// ------------------------------------------------------------------ water requirement

	private static void expectStill(GameTestHelper h, Rig rig, WheelSize size, String why) {
		BigWaterWheelBlockEntity be = placeWheel(h, size, rig.centre());
		h.runAfterDelay(80, () -> {
			be.updateWater();
			assertTrue(h, be.water().direction() == 0, why + ": wheel turns (" + be.water() + ")");
			assertTrue(h, be.getSpeed() == 0, why + ": speed " + be.getSpeed());
			h.succeed();
		});
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void noWaterNoSpin(GameTestHelper h) {
		expectStill(h, Rig.of(h, 3, false), WheelSize.SEVEN, "no water");
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void bottomOnlyNoSpin(GameTestHelper h) {
		expectStill(h, Rig.of(h, 3, false).bottom(), WheelSize.SEVEN, "water only under the wheel");
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void sideOnlyNoSpin(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, false).side(1);
		// stop the falling water from spreading under the wheel
		for (int x = CX - 2; x <= CX + 2; x++)
			h.setBlock(new BlockPos(x, rig.cy() - 3, CZ), Blocks.STONE);
		expectStill(h, rig, WheelSize.SEVEN, "water only down one side");
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void tooLittleBottomWaterNoSpin(GameTestHelper h) {
		// 2 of 5 bottom cells (needs 3), with a stone floor where the rest would be so the side water can't fill it
		Rig rig = Rig.of(h, 3, false).bottom(2).side(1);
		for (int x = CX; x <= CX + 2; x++)
			h.setBlock(new BlockPos(x, rig.cy() - 3, CZ), Blocks.STONE);
		expectStill(h, rig, WheelSize.SEVEN, "too little water under the wheel");
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void bothSidesCancel(GameTestHelper h) {
		expectStill(h, Rig.of(h, 3, false).bottom().side(1).side(-1), WheelSize.SEVEN, "water down both sides");
	}

	// ------------------------------------------------------------------ spin direction

	private static void spins(GameTestHelper h, WheelSize size, int side) {
		Rig rig = Rig.of(h, size.ring, false).bottom().side(side);
		BigWaterWheelBlockEntity be = placeWheel(h, size, rig.centre());
		int expected = SpinRule.sideDirection(Axis.Z, side);
		h.succeedWhen(() -> {
			be.updateWater();
			assertTrue(h, be.water().direction() == expected,
				"direction " + be.water().direction() + ", expected " + expected + " (" + be.water() + ")");
			float speed = expected * MillraceConfig.wheelSpeed(size) * be.picky().speed(); // x1 without Picky Wheels
			assertTrue(h, Math.abs(be.getSpeed() - speed) < 1e-3, "speed " + be.getSpeed() + ", expected " + speed);
		});
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void spin7x7Right(GameTestHelper h) {
		spins(h, WheelSize.SEVEN, 1);
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void spin7x7Left(GameTestHelper h) {
		spins(h, WheelSize.SEVEN, -1);
	}

	@GameTest(template = T, timeoutTicks = 240)
	public static void spin9x9Right(GameTestHelper h) {
		spins(h, WheelSize.NINE, 1);
	}

	@GameTest(template = T, timeoutTicks = 240)
	public static void spin9x9Left(GameTestHelper h) {
		spins(h, WheelSize.NINE, -1);
	}

	@GameTest(template = T, timeoutTicks = 260)
	public static void spin11x11Right(GameTestHelper h) {
		spins(h, WheelSize.ELEVEN, 1);
	}

	@GameTest(template = T, timeoutTicks = 260)
	public static void spin11x11Left(GameTestHelper h) {
		spins(h, WheelSize.ELEVEN, -1);
	}

	@GameTest(template = T)
	public static void sidesTurnOppositeWays(GameTestHelper h) {
		for (Axis axis : List.of(Axis.X, Axis.Z))
			assertTrue(h, SpinRule.sideDirection(axis, 1) == -SpinRule.sideDirection(axis, -1)
				&& SpinRule.sideDirection(axis, 1) != 0, "sides on axis " + axis + " don't turn opposite ways");
		h.succeed();
	}

	/** Water falling past the same side turns Create's own small wheel the same way as a big wheel. */
	@GameTest(template = T, timeoutTicks = 200)
	public static void directionMatchesCreateWheel(GameTestHelper h) {
		BlockPos small = new BlockPos(CX, 3, CZ);
		for (int x = CX - 2; x <= CX + 2; x++)
			for (int z = CZ - 1; z <= CZ + 1; z++)
				h.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
		for (int y = 3; y <= 6; y++) {
			h.setBlock(new BlockPos(CX + 1, y, CZ - 1), Blocks.GLASS);
			h.setBlock(new BlockPos(CX + 1, y, CZ + 1), Blocks.GLASS);
			h.setBlock(new BlockPos(CX + 2, y, CZ), Blocks.GLASS);
		}
		h.setBlock(new BlockPos(CX, 5, CZ), Blocks.STONE);
		h.setBlock(new BlockPos(CX + 1, 5, CZ), Blocks.WATER);
		h.setBlock(small, AllBlocks.WATER_WHEEL.getDefaultState().setValue(DirectionalKineticBlock.FACING, Direction.SOUTH));
		int ours = SpinRule.sideDirection(Axis.Z, 1);
		h.succeedWhen(() -> {
			WaterWheelBlockEntity be = (WaterWheelBlockEntity) h.getBlockEntity(small);
			be.determineAndApplyFlowScore();
			assertTrue(h, be.getSpeed() != 0, "Create's wheel does not turn");
			assertTrue(h, Math.signum(be.getSpeed()) == ours,
				"Create's wheel turns " + be.getSpeed() + ", big wheels would turn " + ours);
		});
	}

	// ------------------------------------------------------------------ materials

	@GameTest(template = T, timeoutTicks = 200)
	public static void brassUpgradeMultipliesStress(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, false).bottom().side(1);
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, rig.centre());
		Player player = h.makeMockPlayer(GameType.SURVIVAL);
		ItemStack sheets = new ItemStack(com.simibubi.create.AllItems.BRASS_SHEET.get(), 16);
		player.setItemInHand(InteractionHand.MAIN_HAND, sheets);
		h.runAfterDelay(2, () -> {
			ItemInteractionResult result = be.applyMaterial(player, InteractionHand.MAIN_HAND, sheets);
			assertTrue(h, result == ItemInteractionResult.SUCCESS, "brass not applied: " + result);
			assertTrue(h, sheets.getCount() == 16 - 4 * WheelSize.SEVEN.upgradeCostFactor(), "cost " + sheets.getCount());
			assertTrue(h, be.getMaterial().id().getPath().equals("brass"), "material " + be.getMaterial().id());
			float expected = MillraceConfig.wheelStress(WheelSize.SEVEN) * 3 * be.picky().stress();
			assertTrue(h, Math.abs(be.totalStress() - expected) < 1, "stress " + be.totalStress() + " != " + expected);
			// applying the same material again does nothing
			assertTrue(h, be.applyMaterial(player, InteractionHand.MAIN_HAND, sheets)
				== ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, "re-applied brass");
			h.succeedWhen(() -> {
				be.updateWater();
				assertTrue(h, be.getSpeed() != 0, "not turning");
				float perRpm = be.calculateAddedStressCapacity();
				float now = MillraceConfig.wheelStress(WheelSize.SEVEN) * 3 * be.picky().stress();
				assertTrue(h, Math.abs(perRpm * Math.abs(be.getSpeed()) - now) < 1,
					"capacity " + perRpm * Math.abs(be.getSpeed()));
			});
		});
	}

	@GameTest(template = T)
	public static void planksRetextureLikeCreate(GameTestHelper h) {
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, new BlockPos(CX, 5, CZ));
		Player player = h.makeMockPlayer(GameType.SURVIVAL);
		ItemStack birch = new ItemStack(Items.BIRCH_PLANKS, 8);
		h.runAfterDelay(2, () -> {
			be.applyMaterial(player, InteractionHand.MAIN_HAND, birch);
			assertTrue(h, be.getMaterial().id().equals(AppliedMaterial.WOOD), "not wood");
			assertTrue(h, be.getMaterial().planks().map(s -> s.is(Blocks.BIRCH_PLANKS)).orElse(false), "not birch");
			assertTrue(h, birch.getCount() == 8 - 2, "cost " + birch.getCount());
			h.succeed();
		});
	}

	@GameTest(template = T)
	public static void defaultMaterialsLoaded(GameTestHelper h) {
		for (String id : List.of("wood", "andesite", "copper", "brass", "industrial_iron"))
			assertTrue(h, WheelMaterials.get(dev.travelboy.createmillrace.CreateMillrace.id(id)).isPresent(),
				"material " + id + " missing");
		assertTrue(h, WheelMaterials.find(new ItemStack(com.simibubi.create.AllItems.ANDESITE_ALLOY.get()), true)
			.map(e -> e.getKey().getPath().equals("andesite")).orElse(false), "andesite alloy is not andesite");
		h.succeed();
	}

	// ------------------------------------------------------------------ bearing

	private static WaterWheelBearingBlockEntity bearingWheel(GameTestHelper h, Rig rig) {
		BlockPos c = rig.centre();
		// a round 5x5 wheel (corners left out: a full square measures as the bigger circle round its corners)
		for (int x = -2; x <= 2; x++)
			for (int y = -2; y <= 2; y++)
				if (!(Math.abs(x) == 2 && Math.abs(y) == 2))
					h.setBlock(c.offset(x, y, 0), Blocks.SPRUCE_PLANKS);
		BlockPos bearingPos = c.north();
		h.setBlock(bearingPos, MillraceBlocks.WATER_WHEEL_BEARING.get().defaultBlockState()
			.setValue(WaterWheelBearingBlock.FACING, Direction.SOUTH));
		WaterWheelBearingBlockEntity be = (WaterWheelBearingBlockEntity) h.getBlockEntity(bearingPos);
		// Assemble now rather than on the next tick: tests placed far out can land in chunks that don't tick
		be.assemble();
		return be;
	}

	private static void bearingSpins(GameTestHelper h, int side) {
		Rig rig = Rig.of(h, 3, true).bottom().side(side);
		WaterWheelBearingBlockEntity be = bearingWheel(h, rig);
		int expected = SpinRule.sideDirection(Axis.Z, side);
		h.succeedWhen(() -> {
			assertTrue(h, be.isRunning(), "not assembled");
			assertTrue(h, be.getMovedContraption() != null
				&& be.getMovedContraption().getContraption().getBlocks().size() == 21,
				"wheel should be 21 blocks without glue, walls not included");
			assertTrue(h, be.ring() == 3, "ring " + be.ring());
			// the centre block left the world: it turns with the contraption
			h.assertBlockNotPresent(Blocks.SPRUCE_PLANKS, rig.centre());
			be.updateWater();
			assertTrue(h, be.water().direction() == expected, "direction " + be.water());
			assertTrue(h, Math.signum(be.getSpeed()) == expected, "speed " + be.getSpeed());
		});
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void bearingSpinsRight(GameTestHelper h) {
		bearingSpins(h, 1);
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void bearingSpinsLeft(GameTestHelper h) {
		bearingSpins(h, -1);
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void bearingWithoutWaterStaysStill(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, true);
		WaterWheelBearingBlockEntity be = bearingWheel(h, rig);
		h.runAfterDelay(60, () -> {
			be.updateWater();
			assertTrue(h, be.isRunning(), "should stay assembled without water");
			assertTrue(h, be.getSpeed() == 0, "turns without water: " + be.getSpeed());
			h.succeed();
		});
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void bearingStressScalesWithSize(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, true).bottom().side(1);
		WaterWheelBearingBlockEntity be = bearingWheel(h, rig);
		h.succeedWhen(() -> {
			assertTrue(h, be.isRunning(), "not assembled");
			float expected = MillraceConfig.bearingStress(3, 1) * be.picky().stress();
			assertTrue(h, Math.abs(be.totalStress() - expected) < 1, "stress " + be.totalStress());
			assertTrue(h, expected < MillraceConfig.wheelStress(WheelSize.SEVEN), "bearing wheel should give less than a fixed 7x7");
		});
	}

	/** A wheel several layers deep needs its water across the depth, not one falling column. */
	@GameTest(template = T)
	public static void thickWheelNeedsWaterAcrossItsDepth(GameTestHelper h) {
		BlockPos c = new BlockPos(CX, 6, 2);
		int ring = 3, hw = 2, depth = 3;
		BlockState falling = Blocks.WATER.defaultBlockState().setValue(net.minecraft.world.level.block.LiquidBlock.LEVEL, 8);
		for (int d = 0; d < depth; d++)
			for (int u = -hw; u <= hw; u++)
				h.setBlock(c.offset(u, -ring, d), Blocks.WATER);
		java.util.function.IntConsumer sideLayer = d -> {
			for (int v = -hw; v <= hw; v++)
				h.setBlock(c.offset(ring, v, d), falling);
		};
		java.util.function.Supplier<SpinRule.Result> eval = () -> SpinRule.evaluate(h.getLevel(), h.absolutePos(c), Axis.Z,
			ring, hw, 0, depth - 1);

		sideLayer.accept(0);
		SpinRule.Result one = eval.get();
		assertTrue(h, one.cells() == 15 && one.needed() == 8, "cells " + one);
		assertTrue(h, one.bottom() == 15 && one.positiveSide() == 5, "counts " + one);
		assertTrue(h, one.direction() == 0, "one falling layer should not turn a 3 deep wheel: " + one);
		sideLayer.accept(1);
		SpinRule.Result two = eval.get();
		assertTrue(h, two.positiveSide() == 10 && two.direction() == SpinRule.sideDirection(Axis.Z, 1), "two layers: " + two);
		h.succeed();
	}

	// ------------------------------------------------------------------ wheel shape rules

	private static java.util.Set<Long> shape(int reach, java.util.function.BiPredicate<Integer, Integer> keep) {
		java.util.Set<Long> cells = new java.util.HashSet<>();
		for (int u = -reach; u <= reach; u++)
			for (int v = -reach; v <= reach; v++)
				if (keep.test(u, v))
					cells.add(dev.travelboy.createmillrace.bearing.WheelShape.key(u, v));
		return cells;
	}

	@GameTest(template = T)
	public static void wheelShapeRules(GameTestHelper h) {
		int reach = 6;
		// a round rim with 6 spokes: passes both
		var wheel = shape(reach, (u, v) -> Math.abs(Math.hypot(u, v) - reach) <= 0.72
			|| (u == 0 || v == 0 || Math.abs(Math.abs(u) - Math.abs(v)) == 0) && Math.hypot(u, v) <= reach);
		float fill = dev.travelboy.createmillrace.bearing.WheelShape.rimFill(wheel, reach);
		int spokes = dev.travelboy.createmillrace.bearing.WheelShape.spokes(java.util.List.of(wheel), reach);
		assertTrue(h, fill >= 0.7f, "round rim fill " + fill);
		assertTrue(h, spokes >= 4, "round rim spokes " + spokes);
		// a disc is solid
		var disc = shape(reach, (u, v) -> Math.hypot(u, v) <= reach + 0.5);
		assertTrue(h, dev.travelboy.createmillrace.bearing.WheelShape.spokes(java.util.List.of(disc), reach)
			== dev.travelboy.createmillrace.bearing.WheelShape.SOLID, "disc should be solid");
		// four sticks: the outer edge is mostly empty
		var cross = shape(reach, (u, v) -> u == 0 || v == 0);
		float crossFill = dev.travelboy.createmillrace.bearing.WheelShape.rimFill(cross, reach);
		assertTrue(h, crossFill < 0.7f, "a cross of sticks fills " + crossFill);
		// a full rim on one spoke: one spoke only
		var lollipop = shape(reach, (u, v) -> Math.abs(Math.hypot(u, v) - reach) <= 0.72 || v == 0 && u >= 0);
		assertTrue(h, dev.travelboy.createmillrace.bearing.WheelShape.rimFill(lollipop, reach) >= 0.7f, "lollipop rim");
		assertTrue(h, dev.travelboy.createmillrace.bearing.WheelShape.spokes(java.util.List.of(lollipop), reach) == 1,
			"lollipop spokes");
		// a hollow middle layer pulls the average down
		float avg = dev.travelboy.createmillrace.bearing.WheelShape.rimFill(java.util.List.of(disc, cross, cross), reach);
		assertTrue(h, avg < 0.7f, "average over layers " + avg);
		h.succeed();
	}

	@GameTest(template = T)
	public static void squareMeasuresAsItsCorners(GameTestHelper h) {
		var square = shape(5, (u, v) -> true);
		int reach = dev.travelboy.createmillrace.bearing.WheelShape.reach(java.util.List.of(square));
		assertTrue(h, reach == 7, "an 11x11 square reaches " + reach + ", corners included");
		float fill = dev.travelboy.createmillrace.bearing.WheelShape.rimFill(square, reach);
		assertTrue(h, fill < 0.7f, "only the corners reach the edge: " + fill);
		var circle = shape(5, (u, v) -> Math.hypot(u, v) <= 5.5);
		int r = dev.travelboy.createmillrace.bearing.WheelShape.reach(java.util.List.of(circle));
		assertTrue(h, r == 5 && dev.travelboy.createmillrace.bearing.WheelShape.rimFill(circle, r) >= 0.99f, "circle " + r);
		assertTrue(h, dev.travelboy.createmillrace.bearing.WheelShape.waterInset(7, 3, 6) == 2, "15x15 water inset");
		assertTrue(h, dev.travelboy.createmillrace.bearing.WheelShape.waterInset(15, 3, 6) == 3, "31x31 water inset");
		assertTrue(h, dev.travelboy.createmillrace.bearing.WheelShape.waterInset(1, 3, 6) == 0, "3x3 water inset");
		h.succeed();
	}

	/** The waterfall runs one cell inside the water ring, through the wheel's outer blocks, and still turns it. */
	@GameTest(template = T, timeoutTicks = 200)
	public static void waterThroughTheWheelTurnsIt(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, true).bottom();
		BlockPos c = rig.centre();
		int top = rig.cy() + 4;
		h.setBlock(new BlockPos(CX + 1, top, CZ), Blocks.STONE);
		h.setBlock(new BlockPos(CX + 3, top, CZ), Blocks.GLASS);
		WaterWheelBearingBlockEntity be = bearingWheel(h, rig);
		h.setBlock(new BlockPos(CX + 2, top, CZ), Blocks.WATER); // falls down x = ring - 1, inside the wheel's edge
		int expected = SpinRule.sideDirection(Axis.Z, 1);
		h.succeedWhen(() -> {
			be.updateWater();
			assertTrue(h, be.waterInset() == 1, "inset " + be.waterInset());
			assertTrue(h, be.water().direction() == expected, "water through the wheel: " + be.water());
			try {
				dev.travelboy.createmillrace.MillraceSettings.set(json("{\"bearing\":{\"water_inset_max\":0}}"));
				be.updateWater();
				assertTrue(h, be.water().direction() == 0, "with no inset the water inside the ring should not count");
			} finally {
				dev.travelboy.createmillrace.MillraceSettings.set(null);
				be.updateWater();
			}
		});
	}

	/** Four arms reaching into the water but no rim: the bearing assembles but the wheel doesn't count. */
	@GameTest(template = T, timeoutTicks = 200)
	public static void sparseWheelDoesNotTurn(GameTestHelper h) {
		Rig rig = Rig.of(h, 4, true).bottom().side(1);
		BlockPos c = rig.centre();
		for (int d = -3; d <= 3; d++) {
			h.setBlock(c.offset(d, 0, 0), Blocks.SPRUCE_PLANKS);
			h.setBlock(c.offset(0, d, 0), Blocks.SPRUCE_PLANKS);
		}
		BlockPos bearingPos = c.north();
		h.setBlock(bearingPos, MillraceBlocks.WATER_WHEEL_BEARING.get().defaultBlockState()
			.setValue(WaterWheelBearingBlock.FACING, Direction.SOUTH));
		WaterWheelBearingBlockEntity be = (WaterWheelBearingBlockEntity) h.getBlockEntity(bearingPos);
		be.assemble();
		h.runAfterDelay(60, () -> {
			be.updateWater();
			assertTrue(h, be.isRunning(), "should assemble");
			assertTrue(h, be.ring() == 4, "ring " + be.ring());
			assertTrue(h, be.rimFill() < 0.7f, "rim fill " + be.rimFill());
			assertTrue(h, be.water().direction() == 0 && be.getSpeed() == 0, "a sparse wheel turned: " + be.water());
			h.succeed();
		});
	}

	// ------------------------------------------------------------------ KubeJS (tools/kubejs-test/millrace_test.js)
	// These need KubeJS and the test script: copy the script to run/kubejs/server_scripts/ and run
	// ./gradlew runGameTestServer -PwithKubeJS. Without KubeJS they pass straight away.

	private static boolean kubejs(GameTestHelper h) {
		if (KUBEJS.getAsBoolean())
			return true;
		h.succeed();
		return false;
	}

	@GameTest(template = T)
	public static void kubejsBindingAndRecipe(GameTestHelper h) {
		if (!kubejs(h))
			return;
		assertTrue(h, dev.travelboy.createmillrace.MillraceSettings.number(0, "kubejs_test", "value") == 42,
			"Millrace.setting from the script");
		assertTrue(h, WheelMaterials.get(KJS_GOLD).isPresent(), "Millrace.addMaterial from the script");
		var recipe = h.getLevel().getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse("kubejs:handbook_from_stick"));
		assertTrue(h, recipe.isPresent() && RECIPE_VALUE.apply(recipe.get()) instanceof dev.travelboy.createmillrace.book.KeepCatalystRecipe,
			"recipe schema crafting_shapeless_keep_catalyst: " + recipe);
		h.succeed();
	}

	@GameTest(template = T)
	public static void kubejsWheelOutput(GameTestHelper h) {
		if (!kubejs(h))
			return;
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, new BlockPos(CX, 5, CZ));
		var gold = WheelMaterials.get(KJS_GOLD).orElseThrow();
		be.setMaterial(AppliedMaterial.of(KJS_GOLD, gold, java.util.Optional.empty()));
		float expected = MillraceConfig.wheelStress(WheelSize.SEVEN) * 2.5f * 10 * be.picky().stress();
		assertTrue(h, Math.abs(be.totalStress() - expected) < 1, "wheelOutput x10 on gold: " + be.totalStress() + " vs " + expected);
		h.succeed();
	}

	@GameTest(template = T)
	public static void kubejsMaterialCancelled(GameTestHelper h) {
		if (!kubejs(h))
			return;
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, new BlockPos(CX, 5, CZ));
		Player player = h.makeMockPlayer(GameType.SURVIVAL);
		ItemStack dirt = new ItemStack(Items.DIRT, 64);
		player.setItemInHand(InteractionHand.MAIN_HAND, dirt);
		var result = be.applyMaterial(player, InteractionHand.MAIN_HAND, dirt);
		assertTrue(h, result.consumesAction(), "a cancelled upgrade must end the click, or the dirt gets placed: " + result);
		assertTrue(h, be.getMaterial().id().equals(AppliedMaterial.WOOD), "materialApplied cancel: " + be.getMaterial().id());
		assertTrue(h, dirt.getCount() == 64, "a cancelled upgrade takes nothing");
		h.succeed();
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void kubejsWheelShapeAllowed(GameTestHelper h) {
		if (!kubejs(h))
			return;
		// the four bare arms of sparseWheelDoesNotTurn, but the bearing stands on gold: the script allows the shape
		Rig rig = Rig.of(h, 4, true).bottom().side(1);
		BlockPos c = rig.centre();
		for (int d = -3; d <= 3; d++) {
			h.setBlock(c.offset(d, 0, 0), Blocks.SPRUCE_PLANKS);
			h.setBlock(c.offset(0, d, 0), Blocks.SPRUCE_PLANKS);
		}
		BlockPos bearingPos = c.north();
		h.setBlock(bearingPos.below(), Blocks.GOLD_BLOCK);
		h.setBlock(bearingPos, MillraceBlocks.WATER_WHEEL_BEARING.get().defaultBlockState()
			.setValue(WaterWheelBearingBlock.FACING, Direction.SOUTH));
		WaterWheelBearingBlockEntity be = (WaterWheelBearingBlockEntity) h.getBlockEntity(bearingPos);
		be.assemble();
		h.succeedWhen(() -> {
			be.updateWater();
			assertTrue(h, be.rimFill() < 0.7f, "the shape breaks the rules: " + be.rimFill());
			assertTrue(h, be.water().direction() != 0, "wheelShape setAllowed(true) should let it turn: " + be.water());
		});
	}

	// ------------------------------------------------------------------ river mode (spin.bottom_flow_spins)

	/**
	 * Water flowing along the bottom edge only (a source at one end of the channel, no waterfall). River mode is a
	 * global setting and tests run side by side, so it is switched on, read and switched off within one call.
	 */
	private static void river(GameTestHelper h, int from) {
		Rig rig = Rig.of(h, 3, false);
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, rig.centre());
		h.setBlock(new BlockPos(CX + from * 3, rig.cy() - 3, CZ), Blocks.WATER); // flows away from this end
		int expected = SpinRule.bottomDirection(Axis.Z, -from);
		h.succeedWhen(() -> {
			be.updateWater();
			assertTrue(h, be.water().direction() == 0, "without river mode, bottom water alone must not turn it: " + be.water());
			SpinRule.Result r;
			try {
				dev.travelboy.createmillrace.MillraceSettings.set(json("{\"spin\":{\"bottom_flow_spins\":true}}"));
				be.updateWater();
				r = be.water();
			} finally {
				dev.travelboy.createmillrace.MillraceSettings.set(null);
				be.updateWater();
			}
			assertTrue(h, r.byFlow() && r.direction() == expected, "river mode should turn it " + expected + ": " + r);
			assertTrue(h, be.water().direction() == 0, "river mode off again");
		});
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void riverFlowTurnsWheelRight(GameTestHelper h) {
		river(h, -1);
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void riverFlowTurnsWheelLeft(GameTestHelper h) {
		river(h, 1);
	}

	// ------------------------------------------------------------------ river water (spin.river_ignores_waterfall_push)

	@GameTest(template = T)
	public static void riverWaterIgnoresWaterfallPush(GameTestHelper h) {
		boolean mixed = java.util.Arrays.stream(WaterWheelBlockEntity.class.getDeclaredMethods())
			.anyMatch(m -> m.getName().contains("createmillrace$riverFlow"));
		assertTrue(h, mixed, "the river mixin should be applied to Create's WaterWheelBlockEntity");

		BlockPos surface = new BlockPos(CX, 2, CZ), under = new BlockPos(CX + 3, 2, CZ);
		h.setBlock(surface, Blocks.WATER);
		h.setBlock(under, Blocks.WATER);
		h.setBlock(under.above(), Blocks.WATER);
		var level = h.getLevel();
		net.minecraft.world.phys.Vec3 push = new net.minecraft.world.phys.Vec3(0.164, -0.986, 0);
		var flat = dev.travelboy.createmillrace.wheel.RiverFlow.horizontalForTest(level, h.absolutePos(surface), push);
		assertTrue(h, Math.abs(flat.x - 1) < 1e-6 && flat.y == 0, "surface river water keeps its horizontal flow: " + flat);
		var fall = dev.travelboy.createmillrace.wheel.RiverFlow.horizontalForTest(level, h.absolutePos(under), push);
		assertTrue(h, fall == push, "water falling into the cell keeps its downward push: " + fall);
		try {
			dev.travelboy.createmillrace.MillraceSettings.set(json("{\"spin\":{\"river_ignores_waterfall_push\":true}}"));
			var plain = dev.travelboy.createmillrace.wheel.RiverFlow.adjust(level, h.absolutePos(surface), push);
			assertTrue(h, plain == push, "plain water is not in createmillrace:river_water and stays as it is");
		} finally {
			dev.travelboy.createmillrace.MillraceSettings.set(null);
		}
		h.succeed();
	}

	// ------------------------------------------------------------------ Create Picky Wheels (run with -PwithPickyWheels)

	@GameTest(template = T)
	public static void pickyWheelsRules(GameTestHelper h) {
		var level = h.getLevel();
		BlockPos centre = h.absolutePos(new BlockPos(CX, 9, CZ));
		java.util.List<BlockPos> pool = new java.util.ArrayList<>();
		for (int x = -2; x <= 2; x++) {
			BlockPos p = new BlockPos(CX + x, 2, CZ);
			h.setBlock(p, Blocks.WATER);
			pool.add(h.absolutePos(p));
		}
		var small = dev.travelboy.createmillrace.compat.PickyWheels.evaluate(level, centre, pool);
		if (!dev.travelboy.createmillrace.compat.PickyWheels.loaded()) {
			assertTrue(h, small.state() == 0 && small.speed() == 1 && small.stress() == 1, "without Picky Wheels nothing changes: " + small);
			h.succeed();
			return;
		}
		boolean boosted = level.getBiome(centre).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
			net.minecraft.resources.ResourceLocation.parse("createpickywheels:waterwheels_boosted")));
		float biomeSpeed = boosted ? 1.0f : 0.75f, biomeStress = boosted ? 1.25f : 0.5f;
		assertTrue(h, small.state() == 2 && Math.abs(small.speed() - biomeSpeed * 0.5f) < 1e-4
			&& Math.abs(small.stress() - biomeStress * 0.5f) < 1e-4, "a small pool gets the source penalty: " + small);

		// 512 water blocks (8x8x8) connected to the pool: the large body boost
		for (int x = 0; x < 8; x++)
			for (int y = 1; y <= 8; y++)
				for (int z = 0; z < 8; z++)
					h.setBlock(new BlockPos(1 + x, y, z), Blocks.WATER);
		java.util.List<BlockPos> lake = java.util.List.of(h.absolutePos(new BlockPos(4, 4, 4)));
		var large = dev.travelboy.createmillrace.compat.PickyWheels.evaluate(level, centre, lake);
		assertTrue(h, large.state() == 3 && Math.abs(large.speed() - biomeSpeed * 1.5f) < 1e-4
			&& Math.abs(large.stress() - biomeStress * 1.25f) < 1e-4, "a large body of water gets the boost: " + large);
		try {
			dev.travelboy.createmillrace.MillraceSettings.set(json("{\"compat\":{\"follow_picky_wheels\":false}}"));
			var off = dev.travelboy.createmillrace.compat.PickyWheels.evaluate(level, centre, lake);
			assertTrue(h, off.state() == 0, "follow_picky_wheels false turns it off: " + off);
		} finally {
			dev.travelboy.createmillrace.MillraceSettings.set(null);
		}
		h.succeed();
	}

	// ------------------------------------------------------------------ datapack settings (KubeJS)
	// These change global settings, so each one sets, checks and resets within one call (the server thread).

	private static com.google.gson.JsonObject json(String text) {
		return com.google.gson.JsonParser.parseString(text).getAsJsonObject();
	}

	@GameTest(template = T)
	public static void settingsOverrideConfig(GameTestHelper h) {
		float before = MillraceConfig.wheelStress(WheelSize.SEVEN);
		try {
			dev.travelboy.createmillrace.MillraceSettings.set(json(
				"{\"wheels\":{\"7x7\":{\"stress\":5000,\"speed\":3}},\"stress_multiplier\":2,"
					+ "\"bearing\":{\"base_stress\":1000,\"efficiency\":1,\"speed_factor\":12}}"));
			assertTrue(h, MillraceConfig.wheelStress(WheelSize.SEVEN) == 10000, "7x7 stress " + MillraceConfig.wheelStress(WheelSize.SEVEN));
			assertTrue(h, Math.abs(MillraceConfig.wheelSpeed(WheelSize.SEVEN) - 3) < 1e-4, "7x7 speed");
			// a key that is left out keeps the config value (times the overridden multiplier)
			assertTrue(h, MillraceConfig.wheelStress(WheelSize.NINE) == 2048 * 2, "9x9 stress " + MillraceConfig.wheelStress(WheelSize.NINE));
			assertTrue(h, Math.abs(MillraceConfig.bearingStress(2, 1) - 2000) < 1e-3, "bearing stress " + MillraceConfig.bearingStress(2, 1));
			assertTrue(h, Math.abs(MillraceConfig.bearingSpeed(3) - 4) < 1e-4, "bearing speed");
		} finally {
			dev.travelboy.createmillrace.MillraceSettings.set(null);
		}
		assertTrue(h, MillraceConfig.wheelStress(WheelSize.SEVEN) == before, "settings did not reset");
		h.succeed();
	}

	@GameTest(template = T, timeoutTicks = 200)
	public static void settingsMaxRadiusStopsBearing(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, true).bottom().side(1);
		WaterWheelBearingBlockEntity be = bearingWheel(h, rig);
		h.succeedWhen(() -> {
			// wait until the water has settled and the wheel turns, then try the limits within this one call
			be.updateWater();
			assertTrue(h, be.isRunning() && be.water().direction() != 0, "not turning yet");
			try {
				dev.travelboy.createmillrace.MillraceSettings.set(json("{\"bearing\":{\"max_radius\":1}}"));
				be.updateWater();
				assertTrue(h, be.water().direction() == 0, "a wheel past max_radius should not turn");
				dev.travelboy.createmillrace.MillraceSettings.set(json("{\"bearing\":{\"max_depth\":0}}"));
				be.updateWater();
				assertTrue(h, be.water().direction() == 0, "a wheel past max_depth should not turn");
			} finally {
				dev.travelboy.createmillrace.MillraceSettings.set(null);
				be.updateWater();
			}
			assertTrue(h, be.water().direction() != 0, "turns again within the limits");
		});
	}

	@GameTest(template = T)
	public static void materialCanBeSwitchedOff(GameTestHelper h) {
		var parsed = dev.travelboy.createmillrace.material.WheelMaterial.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,
			json("{\"ingredient\":{\"item\":\"minecraft:gold_ingot\"},\"enabled\":false}")).getOrThrow();
		assertTrue(h, !parsed.enabled(), "enabled should be false");
		var def = dev.travelboy.createmillrace.material.WheelMaterial.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,
			json("{\"ingredient\":{\"item\":\"minecraft:gold_ingot\"}}")).getOrThrow();
		assertTrue(h, def.enabled(), "enabled defaults to true");
		h.succeed();
	}

	// ------------------------------------------------------------------ recipes, drops, saving

	/** Every Millrace block has its crafting recipe, giving that block. */
	@GameTest(template = T)
	public static void craftingRecipesExist(GameTestHelper h) {
		var level = h.getLevel();
		for (String id : List.of("water_wheel_7x7", "water_wheel_9x9", "water_wheel_11x11", "water_wheel_bearing")) {
			var key = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("createmillrace", id);
			var recipe = level.getRecipeManager().byKey(key);
			assertTrue(h, recipe.isPresent(), "no recipe " + key);
			ItemStack out = recipe.get().value().getResultItem(level.registryAccess());
			assertTrue(h, net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(out.getItem()).equals(key) && out.getCount() == 1,
				key + " gives " + out);
		}
		h.succeed();
	}

	/** Breaking any block of a wheel drops exactly one wheel item, and nothing from the structure blocks. */
	@GameTest(template = T)
	public static void brokenWheelDropsOneWheel(GameTestHelper h) {
		BlockPos centre = new BlockPos(CX, 5, CZ);
		placeWheel(h, WheelSize.SEVEN, centre);
		h.runAfterDelay(5, () -> {
			h.getLevel().destroyBlock(h.absolutePos(centre.offset(2, -1, 0)), true);
			h.runAfterDelay(5, () -> {
				var box = new net.minecraft.world.phys.AABB(h.absolutePos(new BlockPos(0, 0, 0))).inflate(24);
				var items = h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box);
				int wheels = 0, other = 0;
				for (var e : items)
					if (e.getItem().is(MillraceBlocks.WHEEL_ITEMS.get(WheelSize.SEVEN).get()))
						wheels += e.getItem().getCount();
					else
						other += e.getItem().getCount();
				assertTrue(h, wheels == 1 && other == 0, "dropped " + wheels + " wheels and " + other + " other items");
				h.assertBlockNotPresent(MillraceBlocks.WHEELS.get(WheelSize.SEVEN).get(), centre);
				h.succeed();
			});
		});
	}

	/** A turning brass wheel keeps its material and water state through a save and load. */
	@GameTest(template = T, timeoutTicks = 200)
	public static void saveAndLoadKeepsWheel(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, false).bottom().side(1);
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, rig.centre());
		Player player = h.makeMockPlayer(GameType.SURVIVAL);
		ItemStack sheets = new ItemStack(com.simibubi.create.AllItems.BRASS_SHEET.get(), 16);
		h.runAfterDelay(2, () -> be.applyMaterial(player, InteractionHand.MAIN_HAND, sheets));
		h.succeedWhen(() -> {
			be.updateWater();
			assertTrue(h, be.water().direction() != 0, "not turning");
			var registries = h.getLevel().registryAccess();
			var tag = be.saveWithFullMetadata(registries);
			var loaded = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(be.getBlockPos(), be.getBlockState(), tag, registries);
			assertTrue(h, loaded instanceof BigWaterWheelBlockEntity, "loaded " + loaded);
			var copy = (BigWaterWheelBlockEntity) loaded;
			assertTrue(h, copy.getMaterial().id().equals(be.getMaterial().id()), "material " + copy.getMaterial().id());
			assertTrue(h, copy.water().direction() == be.water().direction() && copy.water().cells() == be.water().cells(),
				"water " + copy.water() + " vs " + be.water());
			assertTrue(h, copy.picky().equals(be.picky()), "picky " + copy.picky());
			assertTrue(h, Math.abs(copy.getSpeed() - be.getSpeed()) < 1e-4, "speed " + copy.getSpeed());
		});
	}

	/** Too few items for an upgrade: nothing is taken, and the click ends (so planks aren't placed instead). */
	@GameTest(template = T)
	public static void tooFewItemsEndsTheClick(GameTestHelper h) {
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, new BlockPos(CX, 5, CZ));
		Player player = h.makeMockPlayer(GameType.SURVIVAL);
		ItemStack sheets = new ItemStack(com.simibubi.create.AllItems.BRASS_SHEET.get(), 1);
		player.setItemInHand(InteractionHand.MAIN_HAND, sheets);
		h.runAfterDelay(2, () -> {
			var result = be.applyMaterial(player, InteractionHand.MAIN_HAND, sheets);
			assertTrue(h, result.consumesAction(), "result " + result + " lets the held item be used on the wheel");
			assertTrue(h, sheets.getCount() == 1, "took " + (1 - sheets.getCount()));
			assertTrue(h, be.getMaterial().id().equals(AppliedMaterial.WOOD), "material " + be.getMaterial().id());
			h.succeed();
		});
	}

	// ------------------------------------------------------------------ spin settings

	/** Two wet bottom cells of five are too few by default; spin.water_fraction 0.4 makes them enough. */
	@GameTest(template = T, timeoutTicks = 200)
	public static void waterFractionSetting(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, false).bottom(2).side(1);
		for (int x = CX; x <= CX + 2; x++) // a stone floor where the rest would be, as in tooLittleBottomWaterNoSpin
			h.setBlock(new BlockPos(x, rig.cy() - 3, CZ), Blocks.STONE);
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, rig.centre());
		h.runAfterDelay(80, () -> {
			be.updateWater();
			assertTrue(h, be.water().direction() == 0, "turns with the default fraction: " + be.water());
			try {
				dev.travelboy.createmillrace.MillraceSettings.set(json("{\"spin\":{\"water_fraction\":0.4}}"));
				be.updateWater();
				assertTrue(h, be.water().direction() != 0, "still with water_fraction 0.4: " + be.water());
			} finally {
				dev.travelboy.createmillrace.MillraceSettings.set(null);
			}
			h.succeed();
		});
	}

	/** Water down both sides stops a wheel by default; spin.both_sides_cancel false lets the wetter side win. */
	@GameTest(template = T, timeoutTicks = 200)
	public static void bothSidesCancelSetting(GameTestHelper h) {
		Rig rig = Rig.of(h, 3, false).bottom().side(1).side(-1);
		h.setBlock(new BlockPos(CX - 3, rig.cy() - 2, CZ), Blocks.STONE); // the left fall stops one cell short
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.SEVEN, rig.centre());
		h.runAfterDelay(80, () -> {
			be.updateWater();
			var w = be.water();
			assertTrue(h, w.positiveOk() && w.negativeOk() && w.positiveSide() != w.negativeSide(), "rig: " + w);
			assertTrue(h, w.direction() == 0, "turns by default: " + w);
			try {
				dev.travelboy.createmillrace.MillraceSettings.set(json("{\"spin\":{\"both_sides_cancel\":false}}"));
				be.updateWater();
				int wetter = be.water().positiveSide() > be.water().negativeSide() ? 1 : -1;
				assertTrue(h, be.water().direction() == SpinRule.sideDirection(Axis.Z, wetter),
					"with both_sides_cancel false the wetter side should win: " + be.water());
			} finally {
				dev.travelboy.createmillrace.MillraceSettings.set(null);
			}
			h.succeed();
		});
	}

	/** wheels.<size>.upgrade_cost sets how many items an upgrade takes, and speed_multiplier scales speed. */
	@GameTest(template = T)
	public static void upgradeCostAndSpeedSettings(GameTestHelper h) {
		BigWaterWheelBlockEntity be = placeWheel(h, WheelSize.NINE, new BlockPos(CX, 6, CZ));
		Player player = h.makeMockPlayer(GameType.SURVIVAL);
		ItemStack sheets = new ItemStack(com.simibubi.create.AllItems.BRASS_SHEET.get(), 64);
		h.runAfterDelay(2, () -> {
			float speed = MillraceConfig.wheelSpeed(WheelSize.NINE);
			try {
				dev.travelboy.createmillrace.MillraceSettings.set(json(
					"{\"wheels\":{\"9x9\":{\"upgrade_cost\":1}},\"speed_multiplier\":2}"));
				int cost = MillraceConfig.upgradeCost(WheelSize.NINE);
				assertTrue(h, cost == 1, "upgrade cost " + cost);
				be.applyMaterial(player, InteractionHand.MAIN_HAND, sheets);
				assertTrue(h, be.getMaterial().id().getPath().equals("brass"), "material " + be.getMaterial().id());
				int used = 64 - sheets.getCount();
				assertTrue(h, used > 0 && used < 4 * WheelSize.NINE.upgradeCostFactor(), "used " + used + " sheets with cost 1");
				assertTrue(h, Math.abs(MillraceConfig.wheelSpeed(WheelSize.NINE) - 2 * speed) < 1e-4,
					"speed " + MillraceConfig.wheelSpeed(WheelSize.NINE) + " with multiplier 2, base " + speed);
			} finally {
				dev.travelboy.createmillrace.MillraceSettings.set(null);
			}
			h.succeed();
		});
	}

	// ------------------------------------------------------------------ handbook

	/** A book plus any Millrace wheel makes the handbook, and the wheel stays in the crafting grid. */
	@GameTest(template = T)
	public static void handbookRecipeKeepsWheel(GameTestHelper h) {
		for (WheelSize size : WheelSize.values()) {
			ItemStack wheel = new ItemStack(MillraceBlocks.WHEEL_ITEMS.get(size).get());
			net.minecraft.world.item.crafting.CraftingInput input = net.minecraft.world.item.crafting.CraftingInput.of(2, 1,
				List.of(new ItemStack(Items.BOOK), wheel));
			var recipe = h.getLevel().getRecipeManager()
				.getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, h.getLevel());
			assertTrue(h, recipe.isPresent(), "no handbook recipe with " + size);
			ItemStack result = recipe.get().value().assemble(input, h.getLevel().registryAccess());
			ItemStack book = vazkii.patchouli.api.PatchouliAPI.get().getBookStack(
				net.minecraft.resources.ResourceLocation.parse(dev.travelboy.createmillrace.book.BookRegistry.BOOK_ID));
			assertTrue(h, !book.isEmpty() && ItemStack.isSameItemSameComponents(result, book), "result " + result + ", expected " + book);
			var remaining = recipe.get().value().getRemainingItems(input);
			assertTrue(h, remaining.get(1).is(wheel.getItem()) && remaining.get(1).getCount() == 1, "wheel not kept: " + remaining);
			assertTrue(h, remaining.get(0).isEmpty(), "book left over: " + remaining.get(0));
		}
		h.succeed();
	}
}
