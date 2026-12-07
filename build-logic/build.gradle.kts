import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
	`kotlin-dsl`
	`maven-publish`
}

val libProperties = Properties().apply {
	rootDir.resolve("../gradle.properties").reader().use(::load)
}

fun libProperty(key: String): String = libProperties.getProperty(key)
	?: error("Missing '$key' in valhest-lib/gradle.properties")

group = libProperty("group")
version = libProperty("version")

java {
	sourceCompatibility = JavaVersion.VERSION_25
	targetCompatibility = JavaVersion.VERSION_25
	withSourcesJar()
}

kotlin {
	compilerOptions {
		jvmTarget = JvmTarget.JVM_25
	}
}

val versions = mapOf(
	"MINECRAFT" to libProperty("minecraft_version"),
	"LOADER" to libProperty("loader_version"),
	"FABRIC_API" to libProperty("fabric_api_version"),
	"FABRIC_KOTLIN" to libProperty("fabric_kotlin_version"),
	"LIB_GROUP" to libProperty("group"),
	"LIB" to libProperty("version"),
)

val generateVersions = tasks.register("generateValhestVersions") {
	val outputDir = layout.buildDirectory.dir("generated/valhestVersions")
	inputs.properties(versions)
	outputs.dir(outputDir)

	doLast {
		val constants = versions.entries.joinToString("\n") { (name, value) ->
			"\tconst val $name = \"$value\""
		}
		val file = outputDir.get().file("org/valhest/gradle/ValhestVersions.kt").asFile
		file.parentFile.mkdirs()
		file.writeText("package org.valhest.gradle\n\nobject ValhestVersions {\n$constants\n}\n")
	}
}

sourceSets.main {
	kotlin.srcDir(generateVersions)
}

dependencies {
	implementation("net.fabricmc.fabric-loom:net.fabricmc.fabric-loom.gradle.plugin:${libProperty("loom_version")}")
	implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:${libProperty("kotlin_version")}")
}

gradlePlugin {
	plugins {
		register("valhestMod") {
			id = "valhest.mod"
			implementationClass = "org.valhest.gradle.ValhestModPlugin"
		}
	}
}
