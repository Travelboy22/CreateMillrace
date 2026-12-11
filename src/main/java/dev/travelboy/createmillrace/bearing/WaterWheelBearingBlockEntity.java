package dev.travelboy.createmillrace.bearing;

import java.util.List;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.AssemblyException;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.bearing.BearingBlock;
import com.simibubi.create.content.contraptions.bearing.BearingContraption;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import dev.travelboy.createmillrace.MillraceConfig;
import dev.travelboy.createmillrace.api.MillraceHooks;
import dev.travelboy.createmillrace.material.AppliedMaterial;
import dev.travelboy.createmillrace.material.WheelMaterials;
import dev.travelboy.createmillrace.wheel.SpinRule;
import dev.travelboy.createmillrace.wheel.WaterTooltip;
import net.createmod.catnip.lang.LangBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A bearing that turns any wheel built in front of it into a water wheel, using Create's own bearing contraption
 * (so the whole build, including the block on the bearing's face, rotates like a windmill's sails do).
 * <p>
 * After assembly it measures the wheel: if its blocks reach N blocks from the axis, it needs water in the ring
 * N+1 blocks out, by the same {@link SpinRule} as the fixed big wheels, over every layer of the wheel's depth.
 */
public class WaterWheelBearingBlockEntity extends MechanicalBearingBlockEntity implements WheelMaterials.Target {
	private SpinRule.Result water = SpinRule.Result.NONE;
	private AppliedMaterial material = AppliedMaterial.DEFAULT;
	private int ring;
	private int depthMin;
	private int depthMax;
	/** 0: within the limits, 1: too wide, 2: too deep, 3: outer edge too sparse, 4: too few spokes, 5: a script
	 * (MillraceHooks.wheelShape) turned the shape down.
	 * Worked out on the server, synced for the goggles. */
	private int limit;
	/** Shape measured at assembly: outer edge fill (0..1) and spokes halfway out (see {@link WheelShape}). */
	private float rimFill = 1;
	private int spokes = WheelShape.SOLID;
	private int checkTimer;
	/** Create Picky Wheels' multipliers for this wheel (see compat.PickyWheels), worked out at each water check. */
	private dev.travelboy.createmillrace.compat.PickyWheels.Factors picky = dev.travelboy.createmillrace.compat.PickyWheels.Factors.NONE;

	public WaterWheelBearingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		super.addBehaviours(behaviours);
		// Direction comes from the water, not from a scroll option.
		behaviours.remove(movementMode);
	}

	@Override
	protected boolean isWindmill() {
		return true;
	}

	@Override
	public boolean isWoodenTop() {
		return true;
	}

	/** Create Picky Wheels' multipliers for this wheel (NONE when that mod isn't installed). */
	public dev.travelboy.createmillrace.compat.PickyWheels.Factors picky() {
		return picky;
	}

	public SpinRule.Result water() {
		return water;
	}

	public int ring() {
		return ring;
	}

	public int layers() {
		return running ? depthMax - depthMin + 1 : 0;
	}

	public void toggleAssembly() {
		if (running)
			disassemble();
		else
			assembleNextTick = true;
	}

	@Override
	public AppliedMaterial getMaterial() {
		return material;
	}

	@Override
	public void setMaterial(AppliedMaterial material) {
		this.material = material;
		notifyUpdate();
		if (level != null && !level.isClientSide)
			updateGeneratedRotation();
	}

	public ItemInteractionResult applyMaterial(Player player, InteractionHand hand, ItemStack stack) {
		if (level == null)
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		return WheelMaterials.tryApply(level, worldPosition, player, hand, stack, this, false, MillraceConfig.bearingUpgradeCost());
	}

	@Override
	public void assemble() {
		if (!(level.getBlockState(worldPosition).getBlock() instanceof BearingBlock))
			return;

		Direction direction = getBlockState().getValue(BearingBlock.FACING);
		BearingContraption contraption = new BearingContraption(false, direction);
		BlockPos anchor = worldPosition.relative(direction);
		WheelAttachment.begin(anchor, direction);
		try {
			if (!contraption.assemble(level, worldPosition))
				return;
			lastException = null;
		} catch (AssemblyException e) {
			lastException = e;
			sendData();
			return;
		} finally {
			WheelAttachment.end();
		}

		measure(contraption, direction);

		contraption.removeBlocksFromWorld(level, BlockPos.ZERO);
		movedContraption = ControlledContraptionEntity.create(level, this, contraption);
		movedContraption.setPos(anchor.getX(), anchor.getY(), anchor.getZ());
		movedContraption.setRotationAxis(direction.getAxis());
		level.addFreshEntity(movedContraption);

		AllSoundEvents.CONTRAPTION_ASSEMBLE.playOnServer(level, worldPosition);

		running = true;
		angle = 0;
		water = evaluate();
		dev.travelboy.createmillrace.book.MillraceTrigger.fireNear(level, worldPosition, "bearing_assembled");
		if (water.direction() != 0)
			dev.travelboy.createmillrace.book.MillraceTrigger.fireNear(level, worldPosition, "bearing_turning");
		sendData();
		updateGeneratedRotation();
	}

	private void measure(BearingContraption contraption, Direction facing) {
		Direction.Axis axis = facing.getAxis();
		int dMin = Integer.MAX_VALUE, dMax = Integer.MIN_VALUE;
		java.util.Map<Integer, java.util.Set<Long>> layers = new java.util.HashMap<>();
		for (BlockPos p : contraption.getBlocks().keySet()) {
			int d = axis.choose(p.getX(), p.getY(), p.getZ());
			int a = axis == Direction.Axis.X ? p.getZ() : p.getX();
			dMin = Math.min(dMin, d);
			dMax = Math.max(dMax, d);
			layers.computeIfAbsent(d, k -> new java.util.HashSet<>()).add(WheelShape.key(a, p.getY()));
		}
		// sizes are circles: the farthest block from the axle as the crow flies (a square's corners count)
		int reach = WheelShape.reach(layers.values());
		ring = reach + 1;
		depthMin = dMin == Integer.MAX_VALUE ? 0 : dMin;
		depthMax = dMax == Integer.MIN_VALUE ? 0 : dMax;
		rimFill = WheelShape.rimFill(layers.values(), reach);
		spokes = WheelShape.spokes(layers.values(), reach);
	}

	public int depthMin() {
		return depthMin;
	}

	public int depthMax() {
		return depthMax;
	}

	/** Cells inside the water ring that may also hold the wheel's water. */
	public int waterInset() {
		return WheelShape.waterInset(ring - 1, MillraceConfig.bearingWaterInsetMax(), MillraceConfig.bearingWaterInsetPerReach());
	}

	public float rimFill() {
		return rimFill;
	}

	public int spokes() {
		return spokes;
	}

	private int requiredSpokes() {
		return WheelShape.requiredSpokes(ring - 1, MillraceConfig.bearingMinSpokes(), MillraceConfig.bearingSpokePerReach());
	}

	private boolean shapeChecked() {
		return ring - 1 >= MillraceConfig.bearingShapeRulesFromReach();
	}

	private SpinRule.Result evaluate() {
		limit = ring - 1 > MillraceConfig.bearingMaxRadius() ? 1
			: depthMax - depthMin + 1 > MillraceConfig.bearingMaxDepth() ? 2
			: shapeChecked() && rimFill + 1e-4 < MillraceConfig.bearingMinRimFill() ? 3
			: shapeChecked() && spokes < requiredSpokes() ? 4 : 0;
		if (running && limit != 1 && limit != 2 && MillraceHooks.active()) {
			// scripts may pass a shape the rules turn down, or turn down one they pass (limit 5)
			Boolean allowed = MillraceHooks.wheelShape(level, worldPosition, ring - 1, depthMax - depthMin + 1, rimFill,
				spokes, requiredSpokes(), limit == 0);
			if (allowed != null)
				limit = allowed ? 0 : limit == 0 ? 5 : limit;
		}
		if (!running || ring < 1 || limit != 0)
			return SpinRule.Result.NONE;
		Direction facing = getBlockState().getValue(BearingBlock.FACING);
		BlockPos anchor = worldPosition.relative(facing);
		return SpinRule.evaluate(level, anchor, facing.getAxis(), ring, ring - 1, depthMin, depthMax, waterInset());
	}

	@Override
	public void tick() {
		super.tick();
		if (level.isClientSide || !running)
			return;
		if (++checkTimer < MillraceConfig.waterCheckInterval())
			return;
		checkTimer = 0;
		updateWater();
	}

	public void updateWater() {
		if (level == null || level.isClientSide)
			return;
		SpinRule.Result result = evaluate();
		picky = running && ring > 0 ? dev.travelboy.createmillrace.compat.PickyWheels.evaluate(level, worldPosition,
			SpinRule.ringCells(worldPosition.relative(getBlockState().getValue(BearingBlock.FACING)),
				getBlockState().getValue(BearingBlock.FACING).getAxis(), ring, ring - 1, depthMin, depthMax))
			: dev.travelboy.createmillrace.compat.PickyWheels.Factors.NONE;
		// the datapack may have changed the material's stats or look since the wheel was upgraded
		AppliedMaterial refreshed = WheelMaterials.get(material.id()).map(material::withStats).orElse(material);
		boolean statsChanged = refreshed.stressMultiplier() != material.stressMultiplier()
			|| refreshed.speedMultiplier() != material.speedMultiplier();
		boolean lookChanged = !refreshed.sameAs(material);
		material = refreshed;
		boolean directionChanged = result.direction() != water.direction();
		boolean changed = !result.equals(water);
		water = result;
		if (directionChanged && result.direction() != 0)
			dev.travelboy.createmillrace.book.MillraceTrigger.fireNear(level, worldPosition, "bearing_turning");
		boolean outputChanged = outputChanged();
		if (directionChanged || statsChanged || outputChanged)
			updateGeneratedRotation();
		else if (changed || lookChanged)
			sendData();
	}

	@Override
	public void onSpeedChanged(float prevSpeed) {
		// Like Create's windmill: a speed change must not queue a re-assembly.
		boolean keep = assembleNextTick;
		super.onSpeedChanged(prevSpeed);
		assembleNextTick = keep;
	}

	@Override
	public void disassemble() {
		super.disassemble();
		water = SpinRule.Result.NONE;
	}

	/** RPM at full speed: the bearing formula for this ring times the material, then any script or mod hook. */
	public float baseSpeed() {
		return ring < 1 ? 0 : output()[0];
	}

	/** Total SU at full speed. */
	public float totalStress() {
		return ring < 1 ? 0 : output()[1];
	}

	private final float[] output = new float[2];
	private long outputTick = Long.MIN_VALUE;
	/** The plain speed and stress the cached output was worked out from: a material or size change renews it. */
	private float outputFromSpeed = -1, outputFromStress = -1;
	/** Output at the last water check, to notice a script changing it (the network then needs a refresh). */
	private float checkedSpeed = -1, checkedStress = -1;

	private boolean outputChanged() {
		float[] o = output();
		boolean changed = o[0] != checkedSpeed || o[1] != checkedStress;
		checkedSpeed = o[0];
		checkedStress = o[1];
		return changed;
	}

	/** Speed and stress, at most once a tick; server-side hooks (KubeJS wheelOutput) may change them. */
	private float[] output() {
		int layers = depthMax - depthMin + 1;
		float speed = MillraceConfig.bearingSpeed(ring) * material.speedMultiplier() * picky.speed();
		float stress = MillraceConfig.bearingStress(ring, layers) * material.stressMultiplier() * picky.stress();
		if (level == null || level.isClientSide || !MillraceHooks.active()) {
			output[0] = speed;
			output[1] = stress;
			return output;
		}
		long tick = level.getGameTime();
		if (tick != outputTick || speed != outputFromSpeed || stress != outputFromStress) {
			outputTick = tick;
			outputFromSpeed = speed;
			outputFromStress = stress;
			MillraceHooks.WheelOutput out = MillraceHooks.output(level, worldPosition, true, ring - 1, layers,
				material.id(), speed, stress);
			output[0] = out.speed();
			output[1] = out.stress();
		}
		return output;
	}

	@Override
	public float getGeneratedSpeed() {
		if (!running)
			return 0;
		return water.direction() * baseSpeed();
	}

	@Override
	public float calculateAddedStressCapacity() {
		float speed = Math.abs(baseSpeed());
		float capacity = speed == 0 ? 0 : totalStress() / speed;
		this.lastCapacityProvided = capacity;
		return capacity;
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		if (!running) {
			WaterTooltip.add(tooltip, material, SpinRule.Result.NONE, "-", true, null, dev.travelboy.createmillrace.compat.PickyWheels.Factors.NONE);
			new LangBuilder("createmillrace").translate("goggles.assemble_hint")
				.style(ChatFormatting.GRAY)
				.forGoggles(tooltip, 1);
			return true;
		}
		int span = ring * 2 - 1;
		String size = span + "x" + span + "x" + (depthMax - depthMin + 1);
		WaterTooltip.add(tooltip, material, water, size, true, getBlockState().getValue(BearingBlock.FACING).getAxis(), picky);
		if (limit == 1)
			new LangBuilder("createmillrace").translate("goggles.too_large", MillraceConfig.bearingMaxRadius())
				.style(ChatFormatting.RED)
				.forGoggles(tooltip, 1);
		else if (limit == 2)
			new LangBuilder("createmillrace").translate("goggles.too_deep", MillraceConfig.bearingMaxDepth())
				.style(ChatFormatting.RED)
				.forGoggles(tooltip, 1);
		if (shapeChecked()) {
			int fill = Math.round(rimFill * 100), need = (int) Math.round(MillraceConfig.bearingMinRimFill() * 100);
			new LangBuilder("createmillrace").translate("goggles.rim")
				.space()
				.add(Component.literal(fill + "%").withStyle(limit == 3 ? ChatFormatting.RED : ChatFormatting.AQUA))
				.style(ChatFormatting.GRAY)
				.forGoggles(tooltip, 1);
			String count = spokes >= WheelShape.SOLID ? Component.translatable("createmillrace.goggles.spokes_solid").getString()
				: String.valueOf(spokes);
			new LangBuilder("createmillrace").translate("goggles.spokes")
				.space()
				.add(Component.literal(count).withStyle(limit == 4 ? ChatFormatting.RED : ChatFormatting.AQUA))
				.style(ChatFormatting.GRAY)
				.forGoggles(tooltip, 1);
			if (limit == 3)
				new LangBuilder("createmillrace").translate("goggles.too_sparse", need)
					.style(ChatFormatting.RED)
					.forGoggles(tooltip, 1);
			else if (limit == 4)
				new LangBuilder("createmillrace").translate("goggles.too_few_spokes", requiredSpokes())
					.style(ChatFormatting.RED)
					.forGoggles(tooltip, 1);
			else if (limit == 5)
				new LangBuilder("createmillrace").translate("goggles.not_allowed")
					.style(ChatFormatting.RED)
					.forGoggles(tooltip, 1);
		}
		return true;
	}

	@Override
	public void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		tag.put("Water", water.write());
		tag.put("Material", material.write());
		tag.put("Picky", picky.write());
		tag.putInt("Ring", ring);
		tag.putInt("DepthMin", depthMin);
		tag.putInt("DepthMax", depthMax);
		tag.putInt("Limit", limit);
		tag.putFloat("RimFill", rimFill);
		tag.putInt("Spokes", spokes);
		super.write(tag, registries, clientPacket);
	}

	@Override
	protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		water = SpinRule.Result.read(tag.getCompound("Water"));
		material = AppliedMaterial.read(tag.getCompound("Material"), registries.lookupOrThrow(Registries.BLOCK));
		picky = dev.travelboy.createmillrace.compat.PickyWheels.Factors.read(tag.getCompound("Picky"));
		ring = tag.getInt("Ring");
		depthMin = tag.getInt("DepthMin");
		depthMax = tag.getInt("DepthMax");
		limit = tag.getInt("Limit");
		rimFill = tag.contains("RimFill") ? tag.getFloat("RimFill") : 1;
		spokes = tag.contains("Spokes") ? tag.getInt("Spokes") : WheelShape.SOLID;
		super.read(tag, registries, clientPacket);
	}
}
