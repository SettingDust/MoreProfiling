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
    val shared = common("shared") {}
    val fabricApi = common("fabric:shared") { dependsOn(shared) }
    val forgeApi = common("forge:shared") { dependsOn(shared) }
    val neoForgeApi = common("neoforge:shared") { dependsOn(shared) }
    val distField = common("neoforge:dist-field") { dependsOn(neoForgeApi) }
    val distGetter = common("neoforge:dist-getter") { dependsOn(neoForgeApi) }

    fun feature(name: String) = common("minecraft:$name") { dependsOn(shared) }
    val neoAdapters = variantsOf("1.21" to distField, "26.1" to distGetter)
    val resourceIds = variantsOf(
        "1.20.1" to common("minecraft:resource-location") {
            dependsOn(shared)
            mixins.from(file("src/minecraft/resource-location/more-profiling.mixins.json"))
        },
        "26.1" to common("minecraft:identifier") {
            dependsOn(shared)
            mixins.from(file("src/minecraft/identifier/more-profiling.mixins.json"))
        },
    )
    val overlays = variantsOf("1.20.1" to feature("overlay-client"), "26.2" to feature("overlay-gui"))
    val reloadHooks = variantsOf("1.20.1" to feature("reload-constructor"), "26.1" to feature("reload-tasks"))
    val reloadReports = variantsOf("1.20.1" to feature("reload-profile-tree"), "26.1" to feature("reload-stage-times"))
    val models = variantsOf("1.20.1" to feature("model-bakery"), "26.1" to feature("model-manager"))
    val sounds = variantsOf("1.20.1" to feature("sound-location"), "26.1" to feature("sound-identifier"))
    val density = variantsOf(
        "1.20.1" to feature("density-map-all-location"),
        "26.1" to feature("density-map-all-identifier"),
        "26.2" to feature("density-map-children"),
        "26.3" to feature("density-rewrite-children"),
    )
    val textures = variantsOf(
        "1.20.1" to feature("texture-load"),
        "26.1" to feature("texture-register"),
        "26.4" to feature("texture-entry"),
    )
    val structures = variantsOf(
        "1.20.1" to feature("structure-weighted-entry"),
        "26.1" to feature("structure-generator"),
        "26.4" to feature("structure-set"),
    )
    val minecraftSources = resourceIds + overlays + reloadHooks + reloadReports + models + sounds +
        density + textures + structures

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
            dependsOn(*minecraftSources.forVersion(mc).toTypedArray())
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
            if (legacy) dependsOn(forgeApi) else dependsOn(*neoAdapters.forVersion(mc).toTypedArray())
        }
        if (legacy) forge("forge:$mc") {
            configureFml()
        } else neoforge("neoforge:$mc") { configureFml() }
    }
}
