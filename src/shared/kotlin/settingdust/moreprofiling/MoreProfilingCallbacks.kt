package settingdust.moreprofiling

import java.nio.file.Files
import java.nio.file.Path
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

internal enum class ProfilingPhase(val label: String) {
    LAUNCH("Launch"), WORLD("World loading"), RESOURCE("Resource loading")
}

class ProfilingSession private constructor(internal val phase: ProfilingPhase) : AutoCloseable {
    companion object {
        // JfrProfiler chooses its destination synchronously, before start returns ownership.
        private val startingPhase = ThreadLocal<ProfilingPhase>()

        @JvmStatic
        fun recordingDestination(original: Path): Path {
            val phase = startingPhase.get() ?: return original
            val prefix = "${original.fileName.toString().removeSuffix(".jfr")}-${phase.name.lowercase()}-"
            return Files.createTempFile(original.parent, prefix, ".jfr")
        }

        @Volatile
        internal var active: ProfilingSession? = null
            private set

        @Synchronized
        internal fun start(phase: ProfilingPhase): ProfilingSession? {
            val profiler = JvmProfiler.INSTANCE
            if (active != null || profiler.isRunning) return null
            startingPhase.set(phase)
            try {
                if (!profiler.start(environment())) return null
            } catch (error: Exception) {
                MoreProfiling.LOGGER.warn("Failed to start ${phase.label} profiling", error)
                return null
            } finally {
                startingPhase.remove()
            }
            return ProfilingSession(phase).also { active = it }
        }
    }

    override fun close() {
        synchronized(Companion) {
            if (active !== this) return
            try {
                val profiler = JvmProfiler.INSTANCE
                if (!profiler.isRunning) return
                val path = profiler.stop()
                MoreProfiling.LOGGER.info("${phase.label} profiling finished. Exported to $path")
            } catch (error: Exception) {
                MoreProfiling.LOGGER.warn("Failed to stop ${phase.label} profiling", error)
            } finally {
                active = null
            }
        }
    }
}

val launchProfiling get() = ProfilingSession.active?.phase == ProfilingPhase.LAUNCH

fun finishLaunchProfiling() {
    ProfilingSession.active?.takeIf { it.phase == ProfilingPhase.LAUNCH }?.close()
}

val RESOURCE_PROFILING_DIRECTORY =
    (MetricsPersister.PROFILING_RESULTS_DIR / "resources").also { it.createDirectories() }

internal expect fun State.writeProfiles(path: Path)

fun dumpResourceProfiling(summaries: List<State>) {
    if (!MoreProfilingConfig.common.dumpDebugReloaderResult) return
    val timestamp =
        DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss.SSS", Locale.UK)
            .withZone(ZoneId.systemDefault())
            .format(Instant.now())
    val path = (RESOURCE_PROFILING_DIRECTORY / timestamp).createDirectories()
    for (summary in summaries) summary.writeProfiles(path)
}

fun startWorldLoading(): ProfilingSession? =
    if (MoreProfilingConfig.common.worldLoadProfiling) ProfilingSession.start(ProfilingPhase.WORLD) else null

fun startResourceLoading(): ProfilingSession? =
    if (MoreProfilingConfig.common.resourceLoadProfiling) ProfilingSession.start(ProfilingPhase.RESOURCE) else null
