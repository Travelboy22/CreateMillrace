package dev.travelboy.createmillrace.wheel;

import java.util.List;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;

import dev.travelboy.createmillrace.MillraceConfig;
import dev.travelboy.createmillrace.api.MillraceHooks;
import dev.travelboy.createmillrace.material.AppliedMaterial;
import dev.travelboy.createmillrace.material.WheelMaterials;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
/**
 * The centre of a 7x7, 9x9 or 11x11 water wheel: a Create generator. Every water check (see MillraceConfig's
 * waterCheckInterval) it runs the {@link SpinRule} on its ring of water cells and turns at the size's speed in the
 * direction the side water pushes it, with the stress of its size times its material. It also keeps the material's
 * look in step with the datapack, and shows the water on Engineer's Goggles.
 */

public class BigWaterWheelBlockEntity extends GeneratingKineticBlockEntity implements WheelMaterials.Target {
	private SpinRule.Result water = SpinRule.Result.NONE;
	private AppliedMaterial material = AppliedMaterial.DEFAULT;
	/** Create Picky Wheels' multipliers for this wheel (see compat.PickyWheels), worked out at each water check. */
	private dev.travelboy.createmillrace.compat.PickyWheels.Factors picky = dev.travelboy.createmillrace.compat.PickyWheels.Factors.NONE;

	public BigWaterWheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		setLazyTickRate(MillraceConfig.waterCheckInterval());
	}

	public WheelSize size() {
		return getBlockState().getBlock() instanceof BigWaterWheelBlock b ? b.size() : WheelSize.SEVEN;
	}

	public Axis axis() {
		BlockState state = getBlockState();
		return state.getBlock() instanceof IRotate r ? r.getRotationAxis(state) : Axis.X;
	}

	/** Create Picky Wheels' multipliers for this wheel (NONE when that mod isn't installed). */
	public dev.travelboy.createmillrace.compat.PickyWheels.Factors picky() {
		return picky;
	}

	public SpinRule.Result water() {
		return water;
	}

	@Override
	public AppliedMaterial getMaterial() {
		return material;
	}

	@Override
	public void setMaterial(AppliedMaterial material) {
		this.material = material;
		notifyUpdate();
		refreshCapacity();
	}

	/** Changes only the look, without updating the kinetic network. Used by the Ponder scenes. */
	public void setMaterialForDisplay(AppliedMaterial material) {
		this.material = material;
	}

	public ItemInteractionResult applyMaterial(Player player, InteractionHand hand, ItemStack stack) {
		if (level == null)
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		return WheelMaterials.tryApply(level, worldPosition, player, hand, stack, this, true, MillraceConfig.upgradeCost(size()));
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		updateWater();
	}

	/** Re-checks the water and the material's datapack stats; updates the speed if anything changed. */
	public void updateWater() {
		if (level == null || level.isClientSide)
			return;
		WheelSize size = size();
		SpinRule.Result result = SpinRule.evaluate(level, worldPosition, axis(), size.ring, size.halfWidth(), 0, 0);
		picky = dev.travelboy.createmillrace.compat.PickyWheels.evaluate(level, worldPosition,
			SpinRule.ringCells(worldPosition, axis(), size.ring, size.halfWidth(), 0, 0));

		// the datapack may have changed the material's stats or look since the wheel was upgraded
		AppliedMaterial refreshed = WheelMaterials.get(material.id()).map(material::withStats).orElse(material);
		boolean statsChanged = refreshed.stressMultiplier() != material.stressMultiplier()
			|| refreshed.speedMultiplier() != material.speedMultiplier();
		boolean lookChanged = !refreshed.sameAs(material);
		material = refreshed;

		boolean directionChanged = result.direction() != water.direction();
		boolean changed = !result.equals(water);
		water = result;
		if (directionChanged && result.direction() != 0) {
			dev.travelboy.createmillrace.book.MillraceTrigger.fireNear(level, worldPosition, "wheel_turning");
			if (size.ring >= WheelSize.NINE.ring)
				dev.travelboy.createmillrace.book.MillraceTrigger.fireNear(level, worldPosition, "big_wheel_turning");
		}
		boolean outputChanged = outputChanged();
		if (directionChanged || statsChanged || outputChanged)
			updateGeneratedRotation();
		else if (changed || lookChanged)
			sendData();
	}

	private void refreshCapacity() {
		if (level != null && !level.isClientSide)
			updateGeneratedRotation();
	}

	/** RPM at full speed: the config's speed for this size times the material, then any script or mod hook. */
	public float baseSpeed() {
		return output()[0];
	}

	/** Total SU at full speed. */
	public float totalStress() {
		return output()[1];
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

	/**
	 * Speed and stress, worked out at most once a tick: on the server, listeners of {@link MillraceHooks} (the KubeJS
	 * event wheelOutput) may change them; the client shows the plain values.
	 */
	private float[] output() {
		float speed = MillraceConfig.wheelSpeed(size()) * material.speedMultiplier() * picky.speed();
		float stress = MillraceConfig.wheelStress(size()) * material.stressMultiplier() * picky.stress();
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
			MillraceHooks.WheelOutput out = MillraceHooks.output(level, worldPosition, false, size().halfWidth(), 1,
				material.id(), speed, stress);
			output[0] = out.speed();
			output[1] = out.stress();
		}
		return output;
	}

	@Override
	public float getGeneratedSpeed() {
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
	protected AABB createRenderBoundingBox() {
		return new AABB(worldPosition).inflate(size().ring + 1);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
		WaterTooltip.add(tooltip, material, water, size().span() + "x" + size().span(), false, axis());
		WaterTooltip.picky(tooltip, picky);
		return true;
	}

	@Override
	protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		super.write(tag, registries, clientPacket);
		tag.put("Water", water.write());
		tag.put("Material", material.write());
		tag.put("Picky", picky.write());
	}

	@Override
	protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
		super.read(tag, registries, clientPacket);
		water = SpinRule.Result.read(tag.getCompound("Water"));
		AppliedMaterial before = material;
		material = AppliedMaterial.read(tag.getCompound("Material"), registries.lookupOrThrow(Registries.BLOCK));
		picky = dev.travelboy.createmillrace.compat.PickyWheels.Factors.read(tag.getCompound("Picky"));
		if (clientPacket && !before.sameAs(material) && level != null)
			level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 16);
	}
}
