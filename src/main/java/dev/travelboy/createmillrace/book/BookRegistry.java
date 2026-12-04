package dev.travelboy.createmillrace.book;

import dev.travelboy.createmillrace.CreateMillrace;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Registrations for The Millwright's Handbook (its item is in MillraceBlocks). */
public final class BookRegistry {
	private BookRegistry() {}

	public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, CreateMillrace.MOD_ID);
	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, CreateMillrace.MOD_ID);
	public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, CreateMillrace.MOD_ID);

	public static final DeferredHolder<MenuType<?>, MenuType<HandbookMenu>> HANDBOOK_MENU = MENUS.register("millwrights_handbook",
		() -> IMenuTypeExtension.create(HandbookMenu::new));
	public static final DeferredHolder<RecipeSerializer<?>, KeepCatalystRecipe.Serializer> KEEP_CATALYST_SERIALIZER =
		SERIALIZERS.register("crafting_shapeless_keep_catalyst", KeepCatalystRecipe.Serializer::new);
	public static final DeferredHolder<CriterionTrigger<?>, MillraceTrigger> MILLRACE_TRIGGER =
		TRIGGERS.register("millrace", MillraceTrigger::new);

	public static void register(IEventBus modBus) {
		MENUS.register(modBus);
		SERIALIZERS.register(modBus);
		TRIGGERS.register(modBus);
		new HandbookMod(modBus);
	}
}
