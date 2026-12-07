# Valhest Lib

Core library for the Valhest mods.

> ⚠️ Supported versions: **26.3**

> 📥 Library version: **0.1.0**

> 🛠️ Maven coordinates: **org.valhest:valhestlib**

---

## 📑 Contents

- [Requirements](#-requirements)
- [Local repository](#-local-repository)

---

## 📦 Requirements

- Minecraft **26.3**
- Fabric Loader **0.20.1+**
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
- Java **25**

---

## 🔗 Local repository

1. Enter the project directory:
    ```shell
    cd valhest-lib
    ```

2. Publish the library and the `valhest.mod` Gradle plugin to your maven local repository:
    ```shell
    ./gradlew publishToMavenLocal
    ```

3. In your mod's `settings.gradle.kts`:
    ```kotlin
    pluginManagement {
        repositories {
            mavenLocal()
            maven("https://maven.fabricmc.net/")
            mavenCentral()
            gradlePluginPortal()
        }
    }
    ```

4. In your mod's `build.gradle.kts`:
    ```kotlin
    plugins {
        id("valhest.mod") version "0.1.0"
    }

    valhest {
        modId = "yourmodid"
        dependsOnLib = true
    }
    ```

5. In your mod's `fabric.mod.json`, add the library to `depends`:
    ```json
    "depends": {
        "valhestlib": "*"
    }
    ```
