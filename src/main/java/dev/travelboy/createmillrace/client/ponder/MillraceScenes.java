package dev.travelboy.createmillrace.client.ponder;

import java.util.Optional;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;

import dev.travelboy.createmillrace.CreateMillrace;
import dev.travelboy.createmillrace.material.AppliedMaterial;
import dev.travelboy.createmillrace.material.WheelMaterial;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlockEntity;
import dev.travelboy.createmillrace.wheel.SpinRule;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * The Ponder scenes. Both structures (tools/gen_ponder.py) share one layout: a wheel turning around the Z axis at
 * (4, 4, 4), a channel along the bottom edge of its water ring, a waterfall on each side and an output shaft south
 * (behind the wheel as the camera sees it) to a speedometer at (4, 4, 7).
 */
public final class MillraceScenes {
	private static final float SPEED = 8f / 3f;

	private MillraceScenes() {}

	/** Selections shared by the scenes. */
	private record Layout(Selection plate, Selection channel, Selection bottomCells, Selection east, Selection eastCells,
		Selection west, Selection output, Selection wheel, Selection kinetics, BlockPos centre, BlockPos gauge) {

		static Layout of(SceneBuildingUtil util) {
			var s = util.select();
			return new Layout(
				s.layer(0),
				s.fromTo(0, 1, 3, 8, 1, 5),
				s.fromTo(2, 1, 4, 6, 1, 4),
				s.fromTo(7, 2, 4, 7, 9, 4).add(s.position(7, 8, 5)).add(s.position(8, 8, 4)),
				s.fromTo(7, 2, 4, 7, 6, 4),
				s.fromTo(1, 2, 4, 1, 9, 4).add(s.position(1, 8, 5)).add(s.position(0, 8, 4)),
				s.fromTo(4, 1, 7, 4, 4, 7).add(s.fromTo(4, 4, 5, 4, 4, 6)),
				s.fromTo(2, 2, 4, 6, 6, 4),
				s.fromTo(4, 4, 4, 4, 4, 7),
				util.grid().at(4, 4, 4),
				util.grid().at(4, 4, 7));
		}
	}

	/** Rotation speed with the waterfall on the east (+1) or west (-1) side. */
	private static float speed(int side) {
		return SpinRule.sideDirection(Axis.Z, side) * SPEED;
	}

	private static void setup(CreateSceneBuilder scene) {
		scene.configureBasePlate(0, 0, 9);
		scene.scaleSceneView(0.55f);
		scene.setSceneOffsetY(-1);
	}

	public static void bigWheel(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		Layout l = Layout.of(util);
		scene.title("big_water_wheel", "Generating Rotational Force using Big Water Wheels");
		setup(scene);
		scene.world().showSection(l.plate, Direction.UP);
		scene.world().setKineticSpeed(l.kinetics, 0);
		scene.idle(10);
		scene.world().showSection(l.output, Direction.DOWN);
		scene.idle(5);
		scene.world().showSection(l.wheel, Direction.DOWN);
		scene.idle(15);

		scene.overlay().showText(70)
			.text("The 7x7, 9x9 and 11x11 Water Wheels are the next steps up from Create's Large Water Wheel")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.centre.above(2), Direction.NORTH));
		scene.idle(80);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Water can't flow over the top of a wheel this big. It needs water along two edges of the ring around it instead")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.centre.above(3), Direction.UP));
		scene.idle(90);

		scene.world().showSection(l.channel, Direction.UP);
		scene.idle(15);
		scene.overlay().showOutlineWithText(l.bottomCells, 80)
			.attachKeyFrame()
			.colored(PonderPalette.BLUE)
			.text("At least half of the cells along the bottom edge must hold water, still or flowing")
			.placeNearTarget()
			.pointAt(util.vector().topOf(util.grid().at(5, 1, 4)));
		scene.idle(90);

		scene.world().showSection(l.east, Direction.DOWN);
		scene.idle(15);
		scene.overlay().showOutlineWithText(l.eastCells, 80)
			.colored(PonderPalette.BLUE)
			.text("And at least half of the cells down one side must hold moving water, such as a waterfall")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(util.grid().at(7, 5, 4), Direction.EAST));
		scene.idle(30);
		scene.world().setKineticSpeed(l.kinetics, speed(1));
		scene.effects().rotationDirectionIndicator(l.centre.south());
		scene.effects().indicateSuccess(l.gauge);
		scene.idle(60);

		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("The side with the falling water sets the direction, just as falling water turns one of Create's wheels")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(util.grid().at(7, 6, 4), Direction.NORTH));
		scene.idle(90);

		scene.world().hideSection(l.east, Direction.UP);
		scene.world().setKineticSpeed(l.kinetics, 0);
		scene.idle(15);
		scene.world().showSection(l.west, Direction.DOWN);
		scene.idle(15);
		scene.world().setKineticSpeed(l.kinetics, speed(-1));
		scene.effects().rotationDirectionIndicator(l.centre.south());
		scene.overlay().showText(70)
			.attachKeyFrame()
			.text("Move the waterfall to the other side and the wheel turns the other way")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(util.grid().at(1, 6, 4), Direction.NORTH));
		scene.idle(80);

		scene.world().showSection(l.east, Direction.DOWN);
		scene.idle(15);
		scene.world().setKineticSpeed(l.kinetics, 0);
		scene.overlay().showText(70)
			.attachKeyFrame()
			.colored(PonderPalette.RED)
			.text("Moving water down both sides cancels out, and the wheel stops")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.centre.above(3), Direction.UP));
		scene.idle(80);

		scene.world().hideSection(l.west, Direction.UP);
		scene.idle(15);
		scene.world().setKineticSpeed(l.kinetics, speed(1));
		scene.effects().indicateSuccess(l.gauge);
		scene.idle(10);

		scene.overlay().showText(90)
			.attachKeyFrame()
			.text("The 9x9 and 11x11 wheels check a ring one and two blocks further out. Bigger wheels turn slower, but give far more stress capacity")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.gauge, Direction.UP));
		scene.idle(100);

		scene.overlay().showControls(util.vector().blockSurface(l.centre.above(2), Direction.NORTH), Pointing.DOWN, 60)
			.withItem(AllItems.GOGGLES.asStack());
		scene.overlay().showText(70)
			.text("Look at a wheel with Engineer's Goggles to see how many cells on each edge are wet")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.centre.above(2), Direction.NORTH));
		scene.idle(80);
	}

	public static void materials(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		Layout l = Layout.of(util);
		scene.title("big_water_wheel_materials", "Upgrading Big Water Wheels");
		setup(scene);
		scene.world().showSection(l.plate, Direction.UP);
		scene.world().setKineticSpeed(l.kinetics, 0);
		scene.idle(10);
		scene.world().showSection(l.channel.add(l.output), Direction.DOWN);
		scene.idle(5);
		scene.world().showSection(l.wheel, Direction.DOWN);
		scene.idle(5);
		scene.world().showSection(l.east, Direction.DOWN);
		scene.idle(10);
		scene.world().setKineticSpeed(l.kinetics, speed(1));
		scene.idle(20);

		BlockPos click = l.centre.above(2);
		ItemStack birch = new ItemStack(Items.BIRCH_PLANKS);
		scene.overlay().showControls(util.vector().blockSurface(click, Direction.NORTH), Pointing.DOWN, 30)
			.rightClick().withItem(birch);
		scene.idle(7);
		apply(scene, l, new AppliedMaterial(AppliedMaterial.WOOD, Optional.of(Blocks.BIRCH_PLANKS.defaultBlockState()),
			Optional.empty(), 1, 1));
		scene.overlay().showText(70)
			.attachKeyFrame()
			.text("Right-click any part of a wheel with planks to change its wood, the same as on Create's wheels")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(click, Direction.NORTH));
		scene.idle(80);

		upgrade(scene, util, l, click, AllItems.ANDESITE_ALLOY.asStack(), "andesite", "create:block/andesite_casing",
			"create:block/andesite_block", "create:block/andesite_block");
		scene.overlay().showText(80)
			.attachKeyFrame()
			.colored(PonderPalette.GREEN)
			.text("Other materials raise the wheel's stress capacity. Andesite Alloy gives 1.5 times as much")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(click, Direction.NORTH));
		scene.idle(90);

		upgrade(scene, util, l, click, AllItems.COPPER_SHEET.asStack(), "copper", "create:block/copper_casing",
			"minecraft:block/cut_copper", "minecraft:block/cut_copper");
		scene.idle(25);
		upgrade(scene, util, l, click, AllItems.BRASS_SHEET.asStack(), "brass", "create:block/brass_casing",
			"create:block/brass_block", "create:block/brass_block");
		scene.idle(25);
		upgrade(scene, util, l, click, AllBlocks.INDUSTRIAL_IRON_BLOCK.asStack(), "industrial_iron",
			"create:block/industrial_iron_block", "create:block/weathered_iron_block",
			"create:block/industrial_iron_block_top");
		scene.overlay().showText(80)
			.colored(PonderPalette.GREEN)
			.text("Copper Sheets give twice as much, Brass Sheets three times and Industrial Iron four times")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(click, Direction.NORTH));
		scene.idle(90);

		scene.overlay().showText(90)
			.attachKeyFrame()
			.text("Bigger wheels need more material for each upgrade. Modpacks can change every material with a datapack")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.gauge, Direction.UP));
		scene.idle(100);
	}

	private static void upgrade(CreateSceneBuilder scene, SceneBuildingUtil util, Layout l, BlockPos click,
		ItemStack item, String id, String planks, String log, String logTop) {
		scene.overlay().showControls(util.vector().blockSurface(click, Direction.NORTH), Pointing.DOWN, 30)
			.rightClick().withItem(item);
		scene.idle(7);
		apply(scene, l, new AppliedMaterial(CreateMillrace.id(id), Optional.empty(),
			Optional.of(new WheelMaterial.Textures(ResourceLocation.parse(planks), ResourceLocation.parse(log),
				ResourceLocation.parse(logTop))), 1, 1));
		scene.idle(5);
	}

	private static void apply(CreateSceneBuilder scene, Layout l, AppliedMaterial material) {
		scene.world().modifyBlockEntity(l.centre, BigWaterWheelBlockEntity.class, be -> be.setMaterialForDisplay(material));
	}

	public static void bearing(SceneBuilder builder, SceneBuildingUtil util) {
		CreateSceneBuilder scene = new CreateSceneBuilder(builder);
		Layout l = Layout.of(util);
		var s = util.select();
		BlockPos bearing = util.grid().at(4, 4, 5);
		scene.title("water_wheel_bearing", "Building a Water Wheel on a Water Wheel Bearing");
		setup(scene);
		scene.world().showSection(l.plate, Direction.UP);
		scene.world().setKineticSpeed(l.kinetics, 0);
		scene.idle(10);
		scene.world().showSection(l.output, Direction.DOWN);
		scene.idle(15);

		scene.overlay().showText(70)
			.text("The Water Wheel Bearing turns a water wheel that you build yourself, from almost any blocks")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(bearing, Direction.WEST));
		scene.idle(80);

		ElementLink<WorldSectionElement> wheel = scene.world().showIndependentSection(s.position(l.centre), Direction.SOUTH);
		scene.idle(10);
		for (Direction d : new Direction[] { Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST }) {
			scene.world().showSectionAndMerge(s.position(l.centre.relative(d)), d.getOpposite(), wheel);
			scene.idle(3);
		}
		scene.idle(5);
		scene.world().showSectionAndMerge(l.wheel.substract(s.fromTo(3, 3, 4, 5, 5, 4)), Direction.SOUTH, wheel);
		scene.idle(15);

		scene.overlay().showOutlineWithText(l.wheel, 90)
			.attachKeyFrame()
			.colored(PonderPalette.GREEN)
			.text("Build the wheel against the bearing's front face. Blocks in that layer that touch each other join it without Super Glue")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.centre.above(2), Direction.NORTH));
		scene.idle(100);

		scene.world().showSection(l.channel, Direction.UP);
		scene.idle(10);
		scene.world().showSection(l.east, Direction.DOWN);
		scene.idle(15);
		scene.overlay().showOutlineWithText(l.bottomCells.add(l.eastCells), 90)
			.attachKeyFrame()
			.colored(PonderPalette.BLUE)
			.text("It needs water by the same rule as the big wheels, in the ring one block outside the wheel")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(util.grid().at(7, 5, 4), Direction.EAST));
		scene.idle(100);

		scene.overlay().showControls(util.vector().blockSurface(bearing, Direction.UP), Pointing.DOWN, 40).rightClick();
		scene.idle(7);
		// three quarter turns while the texts play, then the last quarter snaps on stop, as Create's bearings do
		float angle = 270 * Math.signum(speed(1));
		scene.world().rotateBearing(bearing, angle, 267);
		scene.world().rotateSection(wheel, 0, 0, angle, 267);
		scene.world().setKineticSpeed(l.kinetics, speed(1));
		scene.effects().rotationDirectionIndicator(bearing.south());
		scene.effects().indicateSuccess(l.gauge);
		scene.overlay().showText(80)
			.attachKeyFrame()
			.text("Right-click the bearing with an empty hand to assemble the wheel. The whole build turns, centre block included")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(bearing, Direction.UP));
		scene.idle(90);

		scene.overlay().showText(90)
			.colored(PonderPalette.GREEN)
			.text("A wider wheel turns slower and gives more stress. Extra layers of depth, held on with Super Glue or chassis, add more")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(l.gauge, Direction.UP));
		scene.idle(100);

		scene.overlay().showText(70)
			.text("Right-click the bearing with a material to raise its stress capacity, as on the big wheels. The wheel's own blocks stay as you built them")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(bearing, Direction.WEST));
		scene.idle(70);

		scene.overlay().showControls(util.vector().blockSurface(bearing, Direction.UP), Pointing.DOWN, 40).rightClick();
		scene.idle(7);
		scene.world().rotateBearing(bearing, angle / 3, 0);
		scene.world().rotateSection(wheel, 0, 0, angle / 3, 0);
		scene.world().setKineticSpeed(l.kinetics, 0);
		scene.overlay().showText(70)
			.attachKeyFrame()
			.text("Right-click it again to stop the wheel and change it")
			.placeNearTarget()
			.pointAt(util.vector().blockSurface(bearing, Direction.UP));
		scene.idle(80);
	}
}
