package dev.travelboy.createmillrace.compat.kubejs;

import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.travelboy.createmillrace.api.MillraceAPI;
import dev.travelboy.createmillrace.api.MillraceHooks;

/**
 * Optional KubeJS integration. KubeJS finds this class through {@code kubejs.plugins.txt} and only when it is
 * installed; nothing else in the mod refers to KubeJS, so the mod runs the same without it.
 * <ul>
 * <li>Binding {@code Millrace} ({@link MillraceAPI}): settings and materials from scripts, and the base numbers.</li>
 * <li>Server events in {@code MillraceEvents}: wheelOutput, materialApplied (cancellable) and wheelShape.</li>
 * <li>Recipe schema {@code createmillrace:crafting_shapeless_keep_catalyst}: a data file,
 * {@code data/createmillrace/kubejs/recipe_schema/}, read by KubeJS itself.</li>
 * </ul>
 */
public class MillraceKubeJSPlugin implements KubeJSPlugin {
	private static boolean listenerRegistered;

	@Override
	public void init() {
		if (!listenerRegistered) {
			listenerRegistered = true;
			MillraceHooks.register(new KubeJSMillraceListener());
		}
	}

	@Override
	public void registerEvents(EventGroupRegistry registry) {
		registry.register(MillraceJSEvents.GROUP);
	}

	@Override
	public void registerBindings(BindingRegistry bindings) {
		bindings.add("Millrace", MillraceAPI.class);
	}

	@Override
	public void beforeScriptsLoaded(ScriptManager manager) {
		// server scripts set their settings and materials again on every (re)load
		if (manager.scriptType == ScriptType.SERVER)
			MillraceAPI.clearScripts();
	}
}
