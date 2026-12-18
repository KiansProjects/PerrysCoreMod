pluginManagement {
    repositories {
        // Shared build setup of all Perrys mods (plugin `space.perrys.mod`), released from PerrysModPlugin.
        maven("https://kiansprojects.github.io/PerrysModPlugin/") {
            name = "PerrysModPlugin"
        }
        // For Loom, which the shared plugin uses.
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
        gradlePluginPortal()
    }
}

rootProject.name = "PerrysCoreMod"
