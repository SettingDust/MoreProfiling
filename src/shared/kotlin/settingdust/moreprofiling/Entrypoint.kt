package settingdust.moreprofiling

import net.minecraft.SharedConstants
import net.minecraft.util.profiling.jfr.Environment
import net.minecraft.util.profiling.jfr.JvmProfiler
import org.apache.logging.log4j.LogManager

object MoreProfiling {
    const val ID = "more-profiling"
    val LOGGER = LogManager.getLogger()!!
}

fun environment() = if (Platform.isClient()) Environment.CLIENT else Environment.SERVER

fun startLaunchProfiling() {
    if (!MoreProfilingConfig.common.launchProfiling) return
    SharedConstants.tryDetectVersion()
    launchProfiling = JvmProfiler.INSTANCE.start(environment())
}

fun stopProfiling() {
    if (JvmProfiler.INSTANCE.isRunning) JvmProfiler.INSTANCE.stop()
}
