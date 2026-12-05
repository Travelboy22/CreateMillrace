package dev.travelboy.createmillrace.compat.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.recipe.schema.RegisterRecipeSchemasEvent;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.travelboy.createmillrace.api.MillraceAPI;
import dev.travelboy.createmillrace.api.MillraceHooks;

/**
 * Optional KubeJS integration (KubeJS 6 for 1.20.1). KubeJS finds this class through {@code kubejs.plugins.txt} and
 * only when it is installed; nothing else in the mod refers to KubeJS, so the mod runs the same without it.
 * <ul>
 * <li>Binding {@code Millrace} ({@link MillraceAPI}): settings and materials from scripts, and the base numbers.</li>
 * <li>Server events in {@code MillraceEvents}: wheelOutput, materialApplied (cancellable) and wheelShape.</li>
 * <li>Recipe schema {@code createmillrace:crafting_shapeless_keep_catalyst} ({@link KeepCatalystRecipeSchema}).</li>
 * </ul>
 */
public class MillraceKubeJSPlugin extends KubeJSPlugin {
	private static boolean listenerRegistered;

	@Override
	public void init() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			MillraceHooks.register(new KubeJSMillraceListener());
		}
	}

	@Override
	public void registerEvents() {
		MillraceJSEvents.GROUP.register();
	}

	@Override
	public void registerBindings(BindingsEvent event) {
		// server scripts set their settings and materials again on every (re)load
		if (event.getType() == ScriptType.SERVER)
			MillraceAPI.clearScripts();
		event.add("Millrace", MillraceAPI.class);
	}

	@Override
	public void registerRecipeSchemas(RegisterRecipeSchemasEvent event) {
		event.namespace("createmillrace").register("crafting_shapeless_keep_catalyst", KeepCatalystRecipeSchema.SCHEMA);
	}
}
