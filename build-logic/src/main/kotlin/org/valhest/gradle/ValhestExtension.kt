package org.valhest.gradle

open class ValhestExtension internal constructor(
	private val onModId: (String) -> Unit,
	private val onDependsOnLib: () -> Unit,
	private val onGameTests: () -> Unit,
	private val onDatagen: () -> Unit,
) {
	private var configuredModId: String? = null

	var modId: String
		get() = configuredModId ?: error("valhest { modId = ... } was not set")
		set(value) {
			check(configuredModId == null) { "modId can only be set once" }
			configuredModId = value
			onModId(value)
		}

	var dependsOnLib: Boolean = false
		set(value) {
			check(!field || value) { "dependsOnLib cannot be turned off once enabled" }
			if (value && !field) {
				field = true
				onDependsOnLib()
			}
		}

	var gameTests: Boolean = false
		set(value) {
			check(!field || value) { "gameTests cannot be turned off once enabled" }
			if (value && !field) {
				field = true
				onGameTests()
			}
		}

	var datagen: Boolean = false
		set(value) {
			check(!field || value) { "datagen cannot be turned off once enabled" }
			if (value && !field) {
				field = true
				onDatagen()
			}
		}
}
