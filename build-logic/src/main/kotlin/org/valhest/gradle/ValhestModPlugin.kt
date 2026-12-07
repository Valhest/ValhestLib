package org.valhest.gradle

import net.fabricmc.loom.api.LoomGradleExtensionAPI
import net.fabricmc.loom.api.fabricapi.FabricApiExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.Delete
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.language.jvm.tasks.ProcessResources
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

class ValhestModPlugin : Plugin<Project> {
	override fun apply(project: Project) {
		project.pluginManager.apply("net.fabricmc.fabric-loom")
		project.pluginManager.apply("org.jetbrains.kotlin.jvm")
		project.pluginManager.apply("maven-publish")

		project.extensions.create<ValhestExtension>(
			"valhest",
			{ modId: String -> configureModId(project, modId) },
			{ configureLibDependency(project) },
			{ configureGameTests(project) },
			{ configureDatagen(project) },
		)

		configureJava(project)
		configureLoom(project)
		configureDependencies(project)
		configureResources(project)
		configureJar(project)
	}

	private fun configureJava(project: Project) {
		project.extensions.configure<JavaPluginExtension> {
			withSourcesJar()
			sourceCompatibility = JavaVersion.VERSION_25
			targetCompatibility = JavaVersion.VERSION_25
		}

		project.tasks.withType<JavaCompile>().configureEach {
			options.release.set(JAVA_VERSION)
		}

		project.extensions.configure<KotlinJvmProjectExtension> {
			compilerOptions {
				jvmTarget.set(JvmTarget.JVM_25)
			}
		}
	}

	private fun configureLoom(project: Project) {
		project.extensions.configure<LoomGradleExtensionAPI> {
			splitEnvironmentSourceSets()
		}
	}

	private fun configureDependencies(project: Project) {
		project.dependencies {
			"minecraft"("com.mojang:minecraft:${ValhestVersions.MINECRAFT}")
			"implementation"("net.fabricmc:fabric-loader:${ValhestVersions.LOADER}")
			"implementation"("net.fabricmc.fabric-api:fabric-api:${ValhestVersions.FABRIC_API}")
			"implementation"("net.fabricmc:fabric-language-kotlin:${ValhestVersions.FABRIC_KOTLIN}")
		}
	}

	private fun configureResources(project: Project) {
		project.tasks.withType<ProcessResources>().configureEach {
			val version = project.version.toString()
			inputs.property("version", version)

			filesMatching("fabric.mod.json") {
				expand(mapOf("version" to version))
			}
		}
	}

	private fun configureJar(project: Project) {
		val license = project.rootProject.file("LICENSE")

		project.tasks.named<Jar>("jar") {
			val projectName = project.name
			inputs.property("projectName", projectName)

			from(license) {
				rename { "${it}_$projectName" }
			}
		}
	}

	private fun configureModId(project: Project, modId: String) {
		project.extensions.getByType<BasePluginExtension>().archivesName.set(modId)

		project.extensions.configure<LoomGradleExtensionAPI> {
			mods.register(modId) {
				sourceSet(MAIN)
				sourceSet(CLIENT)
			}
		}

		project.extensions.configure<PublishingExtension> {
			publications {
				create<MavenPublication>(PUBLICATION) {
					artifactId = modId
					from(project.components.getByName(JAVA_COMPONENT))
				}
			}
		}
	}

	private fun configureLibDependency(project: Project) {
		project.repositories.mavenLocal {
			content {
				includeGroup(ValhestVersions.LIB_GROUP)
			}
		}

		project.dependencies {
			"implementation"("${ValhestVersions.LIB_GROUP}:$LIB_MOD_ID:${ValhestVersions.LIB}")
		}
	}

	private fun configureDatagen(project: Project) {
		project.extensions.configure<FabricApiExtension> {
			configureDataGeneration {
				client.set(true)
				modId.set(project.provider { project.extensions.getByType<ValhestExtension>().modId })
			}
		}
	}

	@Suppress("UnstableApiUsage")
	private fun configureGameTests(project: Project) {
		project.extensions.configure<FabricApiExtension> {
			configureTests {
				createSourceSet.set(true)
				enableGameTests.set(true)
				enableClientGameTests.set(false)
			}
		}

		val reportFile = project.layout.buildDirectory.file(GAME_TEST_REPORT).get().asFile

		project.extensions.configure<LoomGradleExtensionAPI> {
			runConfigs.named(GAME_TEST_RUN) {
				systemProperties.put(REPORT_FILE_PROPERTY, reportFile.absolutePath)
			}
		}

		val cleanRunDirectory = project.tasks.register<Delete>("cleanGameTestRunDir") {
			group = "fabric"
			description = "Deletes the game test world and configs so every run starts fresh"
			delete(project.layout.buildDirectory.dir(GAME_TEST_RUN_DIR))
		}

		project.tasks.named(GAME_TEST_TASK) {
			dependsOn(cleanRunDirectory)
		}
	}

	private companion object {
		const val JAVA_VERSION = 25
		const val MAIN = "main"
		const val CLIENT = "client"
		const val LIB_MOD_ID = "valhestlib"
		const val PUBLICATION = "mod"
		const val JAVA_COMPONENT = "java"
		const val GAME_TEST_RUN = "gameTest"
		const val GAME_TEST_TASK = "runGameTest"
		const val GAME_TEST_RUN_DIR = "run/gameTest"
		const val GAME_TEST_REPORT = "gametest/junit.xml"
		const val REPORT_FILE_PROPERTY = "fabric-api.gametest.report-file"
	}
}
