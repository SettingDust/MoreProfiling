import cloche.standard.*
import earth.terrarium.cloche.api.target.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

plugins {
    id("cloche.standard")
    kotlin("jvm")
    kotlin("plugin.serialization")
}

group = "settingdust.moreprofiling"
base.archivesName.set("MoreProfiling")

repositories {
    maven("https://thedarkcolour.github.io/KotlinForForge/") { content { includeGroup("thedarkcolour") } }
}

// NeoForge 21.0 publishes two equally ranked Minecraft dependency variants.
abstract class PreferClient : AttributeDisambiguationRule<String> {
    override fun execute(details: MultipleCandidatesDetails<String>) {
        if (details.consumerValue == null && "client" in details.candidateValues) {
            details.closestMatch("client")
        }
    }
}

dependencies.attributesSchema.attribute(Attribute.of("net.neoforged.distribution", String::class.java)) {
    disambiguationRules.add(PreferClient::class.java)
}

cloche {
    metadata {
        modId.set("more_profiling")
        name.set("MoreProfiling")
        description.set("Profile more events with JFR")
        author("SettingDust")
        license.set("MIT")
        icon.set("icon.png")
        url.set("https://github.com/SettingDust/MoreProfiling")
        sources.set(url)
        issues.set(url.map { "$it/issues" })
    }

    val modProject = project
    common {}
    val versions = mapOf(
        "1.20.1" to "47.4.29",
        "1.21" to "21.0.76-beta",
        "1.21.1" to "21.1.228",
        "26.1.2" to "26.1.2.130",
        "26.2" to "26.2.0.95",
        "26.3" to "26.3.0.119",
        "26.4" to "26.4.0.33-beta",
    )
    for ((mc, fmlVersion) in versions) {
        val legacy = mc == "1.20.1"
        val modern = mc.startsWith("26.")
        val release = if (modern) 25 else if (legacy) 17 else 21
        val family = if (modern) "26" else "classic"
        val series = mc.split('.').take(2).joinToString(".")

        fun MinecraftTarget.configureMod() {
            minecraftVersion.set(mc)
            mixinPreapplication.set(false)
            mappings { official() }
            if (modern) {
                metadata.dependency {
                    modId.set("minecraft")
                    version {
                        start.set(series)
                        end.set("26.${series.substringAfter('.').toInt() + 1}")
                        endExclusive.set(true)
                    }
                }
            } else minecraftDefaults(modProject)
            sourceSet.java.srcDirs("src/shared/java", "src/$family/java")
            val oldOverlay = !modern || series == "26.1"
            sourceSet.java.srcDir(if (oldOverlay) "src/through26.1/java" else "src/from26.2/java")
            if (modern) {
                val density = if (series == "26.4") "26.3" else series
                val texturesAndStructures = if (series == "26.4") "26.4" else "26.1-26.3"
                sourceSet.java.srcDirs("src/$density/java", "src/$texturesAndStructures/java")
            } else {
                sourceSet.java.srcDir(if (legacy) "src/1.20.1/java" else "src/1.21/java")
            }
            sourceSet.kotlin.srcDirs("src/shared/kotlin", "src/$family/kotlin")
            sourceSet.resources.srcDir("src/shared/resources")
            val mixinFolder = if (modern) "26" else "shared"
            mixins.from(file("src/$mixinFolder/more-profiling.mixins.json"))
            tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.release.set(release) }
            tasks.named<KotlinJvmCompile>(sourceSet.getCompileTaskName("kotlin")) {
                compilerOptions.jvmTarget.set(JvmTarget.fromTarget(release.toString()))
            }
            dependencies {
                compileOnly.add("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
                compileOnly.add("io.github.llamalad7:mixinextras-common:0.5.4")
            }
            runs { client() }
            val classifier = "$loaderName-$mc"
            afterEvaluate { finalJar.get().archiveClassifier.set(classifier) }
        }

        fabric("fabric:$mc") {
            loaderVersion.set(if (modern) "0.20.1" else "0.19.2")
            includedClient()
            configureMod()
            languageSupport(modProject)
            sourceSet.java.srcDir("src/fabric/java")
            metadata {
                withJson { withContents { put("id", "more-profiling") } }
                entrypoint("preLaunch", "settingdust.moreprofiling.FabricEntrypoint")
                require("fabric-language-kotlin", "1.11.0")
                recommend("modmenu", "0")
            }
        }

        fun ForgeLikeTarget.configureFml() {
            loaderVersion.set(fmlVersion)
            configureMod()
            val runtime = when {
                modern -> "thedarkcolour:kotlinforforge-neoforge:6.6.0"
                legacy -> "thedarkcolour:kotlinforforge:4.11.0"
                else -> "thedarkcolour:kotlinforforge-neoforge:5.4.0"
            }
            if (!modern) mixinExtras(modProject, "0.5.4")
            languageSupport(modProject, runtime)
            metadata {
                modLoader.set("javafml")
                loaderVersion(if (legacy) "47" else if (modern) "11" else "4")
                require("kotlinforforge", runtime.substringAfterLast(':'))
            }
            sourceSet.java.srcDir("src/$loaderName/java")
            if (!legacy) sourceSet.java.srcDir(if (modern) "src/neoforge26/java" else "src/neoforgeClassic/java")
        }
        if (legacy) forge("forge:$mc") {
            configureFml()
        } else neoforge("neoforge:$mc") { configureFml() }
    }
}
