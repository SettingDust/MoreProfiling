import cloche.standard.*
import earth.terrarium.cloche.api.target.*
import moreprofiling.PlatformVersions
import moreprofiling.supportedGames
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
    val shared = common("shared") {}
    val fabricApi = common("fabric:shared") { dependsOn(shared) }
    val forgeApi = common("forge:shared") { dependsOn(shared) }
    val neoForgeApi = common("neoforge:shared") { dependsOn(shared) }
    val distField = common("neoforge:dist-field") { dependsOn(neoForgeApi) }
    val distGetter = common("neoforge:dist-getter") { dependsOn(neoForgeApi) }

    val neoAdapters = variantsOf("1.21" to distField, "26.1" to distGetter)

    fun feature(name: String, vararg starts: String) = variantsOf(*starts.map { start ->
        start to common("minecraft:$start:$name") {
            dependsOn(shared)
            if (name == "api") mixins.from(file("src/minecraft/$start/api/more-profiling.mixins.json"))
        }
    }.toTypedArray())

    // The 1.20.1 API already provides the original texture and structure hooks.
    val minecraftSources = feature("api", "1.20.1", "26.1") +
        feature("overlay", "1.20.1", "26.2") +
        feature("density", "1.20.1", "26.1", "26.2", "26.3") +
        feature("texture", "26.1", "26.4") +
        feature("structure", "26.1", "26.4")

    for (game in supportedGames) {
        val (mc, fmlVersion, platform) = game
        val forge = platform == PlatformVersions.FORGE_47
        val release = platform.javaRelease
        val sources = minecraftSources.forVersion(mc).toTypedArray()

        fun MinecraftTarget.configureMod() {
            minecraftVersion.set(mc)
            mixinPreapplication.set(false)
            mappings { official() }
            if (game.series != null) {
                metadata.dependency {
                    modId.set("minecraft")
                    version {
                        start.set(game.series)
                        end.set(game.nextSeries)
                        endExclusive.set(true)
                    }
                }
            } else minecraftDefaults(modProject)
            dependsOn(*sources)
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
            loaderVersion.set(platform.fabricLoader)
            includedClient()
            configureMod()
            languageSupport(modProject)
            dependsOn(fabricApi)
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
            val runtime = platform.kotlinForForge
            if (platform != PlatformVersions.NEOFORGE_26) mixinExtras(modProject, "0.5.4")
            languageSupport(modProject, runtime)
            metadata {
                modLoader.set("javafml")
                loaderVersion(platform.javaFml)
                require("kotlinforforge", runtime.substringAfterLast(':'))
            }
            if (forge) dependsOn(forgeApi) else dependsOn(*neoAdapters.forVersion(mc).toTypedArray())
        }
        if (forge) forge("forge:$mc") {
            configureFml()
        } else neoforge("neoforge:$mc") { configureFml() }
    }
}
