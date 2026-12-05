package dev.travelboy.createmillrace.compat.kubejs;

import dev.latvian.mods.kubejs.item.InputItem;
import dev.latvian.mods.kubejs.recipe.RecipeKey;
import dev.latvian.mods.kubejs.recipe.component.ItemComponents;
import dev.latvian.mods.kubejs.recipe.component.StringComponent;
import dev.latvian.mods.kubejs.recipe.schema.RecipeSchema;

/**
 * KubeJS 6 schema for {@code createmillrace:crafting_shapeless_keep_catalyst} (see KeepCatalystRecipe):
 * {@code event.recipes.createmillrace.crafting_shapeless_keep_catalyst(book, ingredients, catalyst)}.
 * On 1.21.1 the same schema is a data file read by KubeJS itself.
 */
public interface KeepCatalystRecipeSchema {
	RecipeKey<String> BOOK = StringComponent.ID.key("book");
	RecipeKey<InputItem[]> INGREDIENTS = ItemComponents.UNWRAPPED_INPUT_ARRAY.key("ingredients");
	RecipeKey<InputItem> CATALYST = ItemComponents.INPUT.key("catalyst");

	RecipeSchema SCHEMA = new RecipeSchema(BOOK, INGREDIENTS, CATALYST);
}
