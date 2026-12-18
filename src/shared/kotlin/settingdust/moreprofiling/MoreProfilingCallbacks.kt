package settingdust.moreprofiling

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import jdk.jfr.Event
import kotlin.io.path.createDirectories
import kotlin.io.path.div
import net.minecraft.server.packs.resources.ProfiledReloadInstance.State
import net.minecraft.util.profiling.metrics.storage.MetricsPersister
import net.minecraft.util.profiling.jfr.JvmProfiler

fun MutableList<Class<out Event>>.registerEvents() {
    registerProfilerEvent()
    registerResourceLoadingEvents()
    registerWorldGenEvents()
}

var launchProfiling = false

fun finishLaunchProfiling() {
    if (MoreProfilingConfig.common.launchProfiling && launchProfiling) {
        val path = JvmProfiler.INSTANCE.stop()
        MoreProfiling.LOGGER.info("Launch profiling finished. Exported to $path")
        launchProfiling = false
    }
}

val RESOURCE_PROFILING_DIRECTORY =
    (MetricsPersister.PROFILING_RESULTS_DIR / "resources").also { it.createDirectories() }

fun dumpResourceProfiling(summaries: List<State>) {
    if (!MoreProfilingConfig.common.dumpDebugReloaderResult) return
    val timestamp =
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss.SSS", Locale.UK)
            .withZone(ZoneId.systemDefault())
            .format(Instant.now())
    val path = (RESOURCE_PROFILING_DIRECTORY / timestamp).createDirectories()
    for (summary in summaries) summary.writeProfiles(path)
}

var worldLoadProfiling = false

fun startWorldLoading() {
    if (MoreProfilingConfig.common.worldLoadProfiling && !JvmProfiler.INSTANCE.isRunning) {
        worldLoadProfiling = true
        JvmProfiler.INSTANCE.start(environment())
    }
}

fun finishWorldLoading() {
    if (MoreProfilingConfig.common.worldLoadProfiling && worldLoadProfiling) {
        val path = JvmProfiler.INSTANCE.stop()
        MoreProfiling.LOGGER.info("World loading profiling finished. Exported to $path")
        worldLoadProfiling = false
    }
}

var resourceLoadProfiling = false

fun startResourceLoading() {
    if (MoreProfilingConfig.common.resourceLoadProfiling && !JvmProfiler.INSTANCE.isRunning) {
        resourceLoadProfiling = true
        JvmProfiler.INSTANCE.start(environment())
    }
}

fun finishResourceLoading() {
    if (MoreProfilingConfig.common.resourceLoadProfiling && resourceLoadProfiling) {
        val path = JvmProfiler.INSTANCE.stop()
        MoreProfiling.LOGGER.info("Resource loading profiling finished. Exported to $path")
        resourceLoadProfiling = false
    }
}
