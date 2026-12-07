plugins {
	id("valhest.mod")
}

valhest {
	modId = "valhestlib"
	gameTests = true
}

tasks.named("publishToMavenLocal") {
	dependsOn(gradle.includedBuild("build-logic").task(":publishToMavenLocal"))
}
