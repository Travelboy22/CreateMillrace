package dev.travelboy.createmillrace.book;

import dev.travelboy.createmillrace.CreateMillrace;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registrations for The Millwright's Handbook (a Patchouli book): its recipe type and the tutorial criterion. */
public final class BookRegistry {
	private BookRegistry() {}

	/** The Patchouli book id. */
	public static final String BOOK_ID = "createmillrace:millwrights_handbook";

	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CreateMillrace.MOD_ID);

	public static final RegistryObject<KeepCatalystRecipe.Serializer> KEEP_CATALYST_SERIALIZER =
		SERIALIZERS.register("crafting_shapeless_keep_catalyst", KeepCatalystRecipe.Serializer::new);

	public static void register(IEventBus modBus) {
		SERIALIZERS.register(modBus);
		CriteriaTriggers.register(MillraceTrigger.INSTANCE);
	}
}
