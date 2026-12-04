package dev.travelboy.createmillrace.client;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelRenderer;
import com.simibubi.create.foundation.model.BakedModelHelper;

import dev.travelboy.createmillrace.material.AppliedMaterial;
import dev.travelboy.createmillrace.material.WheelMaterial;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlock;
import dev.travelboy.createmillrace.wheel.BigWaterWheelBlockEntity;
import dev.travelboy.createmillrace.wheel.WheelSize;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperBufferFactory;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.render.SuperByteBufferCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Renders a big wheel from its generated OBJ model, retextured for its material: wood types swap the oak
 * template textures for the clicked planks and matching logs (Create's own logic); other materials swap them for
 * the textures their datapack file names.
 */
public class BigWaterWheelRenderer extends KineticBlockEntityRenderer<BigWaterWheelBlockEntity> {
	public static final SuperByteBufferCache.Compartment<Key> BIG_WHEEL = new SuperByteBufferCache.Compartment<>();

	public record Key(WheelSize size, Axis axis, AppliedMaterial material) {}

	public BigWaterWheelRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected void renderSafe(BigWaterWheelBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
		int light, int overlay) {
		// No Flywheel visual for this block entity, so always draw it here.
		BlockState state = be.getBlockState();
		if (!(state.getBlock() instanceof BigWaterWheelBlock))
			return;
		renderRotatingBuffer(be, getRotatedModel(be, state), ms, buffer.getBuffer(RenderType.cutoutMipped()), light);
	}

	@Override
	protected SuperByteBuffer getRotatedModel(BigWaterWheelBlockEntity be, BlockState state) {
		AppliedMaterial m = be.getMaterial();
		Key key = new Key(be.size(), state.getValue(BigWaterWheelBlock.AXIS),
			new AppliedMaterial(m.id(), m.planks(), m.textures(), 1, 1));
		return SuperByteBufferCache.getInstance().get(BIG_WHEEL, key, () -> {
			BakedModel model = generateModel(MillracePartials.WHEELS.get(key.size()).get(), key.material());
			PoseStack transform = CachedBuffers.rotateToFaceVertical(
				Direction.fromAxisAndDirection(key.axis(), AxisDirection.POSITIVE)).get();
			return SuperBufferFactory.getInstance().createForBlock(model, Blocks.AIR.defaultBlockState(), transform);
		});
	}

	public static BakedModel generateModel(BakedModel template, AppliedMaterial material) {
		if (material.textures().isPresent()) {
			WheelMaterial.Textures t = material.textures().get();
			Map<TextureAtlasSprite, TextureAtlasSprite> map = new Reference2ReferenceOpenHashMap<>();
			map.put(WaterWheelRenderer.OAK_PLANKS_TEMPLATE.get(), sprite(t.planks()));
			map.put(WaterWheelRenderer.OAK_LOG_TEMPLATE.get(), sprite(t.log()));
			map.put(WaterWheelRenderer.OAK_LOG_TOP_TEMPLATE.get(), sprite(t.logTop()));
			return BakedModelHelper.generateModel(template, map::get);
		}
		BlockState planks = material.planks().orElse(Blocks.SPRUCE_PLANKS.defaultBlockState());
		return WaterWheelRenderer.generateModel(template, planks);
	}

	private static TextureAtlasSprite sprite(ResourceLocation id) {
		return Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(id);
	}
}
