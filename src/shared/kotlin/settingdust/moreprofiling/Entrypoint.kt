package settingdust.moreprofiling

import net.minecraft.SharedConstants
import net.minecraft.util.profiling.jfr.Environment
import org.apache.logging.log4j.LogManager

object MoreProfiling {
    const val ID = "more-profiling"
    val LOGGER = LogManager.getLogger()!!
}

fun environment() = if (Platform.isClient()) Environment.CLIENT else Environment.SERVER

fun startLaunchProfiling() {
    if (!MoreProfilingConfig.common.launchProfiling) return
    SharedConstants.tryDetectVersion()
    ProfilingSession.start(ProfilingPhase.LAUNCH)
}

fun stopProfiling() {
    ProfilingSession.active?.close()
}
