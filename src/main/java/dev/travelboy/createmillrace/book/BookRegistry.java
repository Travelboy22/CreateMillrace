package dev.travelboy.createmillrace.book;

import dev.travelboy.createmillrace.CreateMillrace;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registrations for The Millwright's Handbook (its item is in MillraceBlocks). */
public final class BookRegistry {
	private BookRegistry() {}

	public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, CreateMillrace.MOD_ID);
	public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CreateMillrace.MOD_ID);

	public static final RegistryObject<MenuType<HandbookMenu>> HANDBOOK_MENU = MENUS.register("millwrights_handbook",
		() -> IForgeMenuType.create(HandbookMenu::new));
	public static final RegistryObject<KeepCatalystRecipe.Serializer> KEEP_CATALYST_SERIALIZER =
		SERIALIZERS.register("crafting_shapeless_keep_catalyst", KeepCatalystRecipe.Serializer::new);

	public static void register(IEventBus modBus) {
		MENUS.register(modBus);
		SERIALIZERS.register(modBus);
		CriteriaTriggers.register(MillraceTrigger.INSTANCE);
		new HandbookMod();
	}
}
