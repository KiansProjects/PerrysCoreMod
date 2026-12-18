plugins {
    id("space.perrys.mod") version "1.3.0"
}

// Helpers for the client game tests of the mods (game test steps, wiki screenshots). They are published as their
// own jar (capability space.perrys:PerrysCoreMod-gametest), so they never end up in the mod players install.
val testkit: SourceSet by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output + sourceSets["client"].output +
        sourceSets["client"].compileClasspath
}

java {
    registerFeature("gametest") {
        usingSourceSet(testkit)
        withSourcesJar()
    }
}

sourceSets.named("gametest") {
    compileClasspath += testkit.output
    runtimeClasspath += testkit.output
}

publishing {
    repositories {
        // Maven repo for GitHub Pages, see .github/workflows/publish.yml.
        maven(layout.buildDirectory.dir("repo")) {
            name = "pages"
        }
    }
}
