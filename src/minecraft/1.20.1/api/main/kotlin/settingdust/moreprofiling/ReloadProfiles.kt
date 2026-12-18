package settingdust.moreprofiling

import java.nio.file.Path
import kotlin.io.path.div
import net.minecraft.server.packs.resources.ProfiledReloadInstance.State
import settingdust.moreprofiling.mixin.dumpreloaderdebugresult.ProfiledResourceReloadSummaryAccessor

internal actual fun State.writeProfiles(path: Path) {
    this as ProfiledResourceReloadSummaryAccessor
    val filename = name.replace(Regex("[^a-zA-Z0-9-_.]"), "_")
    applyProfile.saveResults(path / "${filename}_apply.txt")
    prepareProfile.saveResults(path / "${filename}_prepare.txt")
}
