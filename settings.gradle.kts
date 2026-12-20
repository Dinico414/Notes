import org.gradle.api.initialization.resolve.RepositoriesMode.FAIL_ON_PROJECT_REPOS

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}

rootProject.name = "Notes"
include(":app")

// ── Xenon-Commons source toggle ────────────────────────────────────────────────────────────
// Switch between the local source checkout and the published JitPack artifact with a single
// property, instead of commenting this block in and out:
//
//   gradle.properties            xenonCommonsLocal=true|false
//   command line                 ./gradlew :app:assembleDebug -PxenonCommonsLocal=false
//
// true  -> builds the library from `xenonCommonsPath` (edit + debug it from this IDE)
// false -> resolves com.github.Dinico414:Xenon-Commons from JitPack as normal
//
// The substitution must be explicit: the module publishes as `com.xenon.commons:mylibrary` while
// this app asks for `com.github.Dinico414:Xenon-Commons`, so Gradle's automatic coordinate match
// never fires.
//
// `false` is the safe default for anyone who does not have the checkout.
val xenonCommonsLocal = providers.gradleProperty("xenonCommonsLocal")
    .map(String::toBoolean)
    .getOrElse(false)
val xenonCommonsPath = providers.gradleProperty("xenonCommonsPath")
    .getOrElse("D:/Dokumente/GitHub/Xenon-Commons")

if (xenonCommonsLocal) {
    includeBuild(xenonCommonsPath) {
        dependencySubstitution {
            substitute(module("com.github.Dinico414:Xenon-Commons"))
                .using(project(":app:mylibrary"))
        }
    }
}

// ── TodoListCompose in the same IDE window ────────────────────────────────────────────────
// Included WITHOUT any dependencySubstitution: it is a second application, not a library, so it
// contributes nothing to this build's dependency graph. Including it here is purely so its sources
// show up in this window alongside Notes and Xenon-Commons for synchronised editing.
//
// Like the Commons toggle, this is property-driven so it can be switched off without editing code.
val includeTodoLocally = providers.gradleProperty("includeTodoLocally")
    .map(String::toBoolean)
    .getOrElse(false)
val todoPath = providers.gradleProperty("todoPath")
    .getOrElse("C:/Users/nicob/AndroidStudioProjects/TodoListCompose")

if (includeTodoLocally) {
    includeBuild(todoPath)
}

// ── XenonStore in the same IDE window ────────────────────────────────────────────────
// Included WITHOUT any dependencySubstitution: it is a second application, not a library, so it
// contributes nothing to this build's dependency graph. Including it here is purely so its sources
// show up in this window alongside Notes and Xenon-Commons for synchronised editing.
//
// Like the Commons toggle, this is property-driven so it can be switched off without editing code.
val includeStoreLocally = providers.gradleProperty("includeStoreLocally")
    .map(String::toBoolean)
    .getOrElse(false)
val storePath = providers.gradleProperty("storePath")
    .getOrElse("C:/Users/nicob/AndroidStudioProjects/XenonStoreCompose")

if (includeStoreLocally) {
    includeBuild(storePath)
}
