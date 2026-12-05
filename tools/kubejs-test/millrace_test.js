// Millrace KubeJS test script: uses the binding, every event and the recipe schema.
// Copy to run/kubejs/server_scripts/ and run ./gradlew runGameTestServer -PwithKubeJS; the kubejs* GameTests
// check each effect (they skip themselves when KubeJS isn't installed).

// Binding: a setting, and two materials from the script
Millrace.setting('kubejs_test.value', 42)
Millrace.addMaterial('kubejs:gold', { ingredient: { item: 'minecraft:gold_ingot' }, count: 1, tier: 5, stress_multiplier: 2.5 })
Millrace.addMaterial('kubejs:forbidden', { ingredient: { item: 'minecraft:dirt' }, count: 1, tier: 6 })

// Events
MillraceEvents.wheelOutput(event => {
	if (event.material == 'kubejs:gold') event.stress = event.stress * 10
})
MillraceEvents.materialApplied(event => {
	if (event.material == 'kubejs:forbidden') event.cancel()
})
MillraceEvents.wheelShape(event => {
	// a bearing standing on a gold block may turn any shape
	if (event.level.getBlock(event.pos.below()).id == 'minecraft:gold_block') event.setAllowed(true)
})

// Recipe schema
ServerEvents.recipes(event => {
	event.recipes.createmillrace.crafting_shapeless_keep_catalyst('createmillrace:millwrights_handbook',
		['minecraft:book', 'minecraft:stick'], 'minecraft:stick').id('kubejs:handbook_from_stick')
})
