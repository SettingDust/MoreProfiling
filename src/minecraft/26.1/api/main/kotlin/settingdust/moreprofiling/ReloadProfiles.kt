package settingdust.moreprofiling

import java.nio.file.Path
import kotlin.io.path.div
import kotlin.io.path.writeText
import net.minecraft.server.packs.resources.ProfiledReloadInstance.State

// 26.x exposes aggregate counters instead of per-stage ProfileResults trees.
internal actual fun State.writeProfiles(path: Path) {
    val filename = name().replace(Regex("[^a-zA-Z0-9-_.]"), "_")
    (path / "${filename}_apply.txt").writeText("count=${reloadCount().get()}\nnanos=${reloadNanos().get()}\n")
    (path / "${filename}_prepare.txt").writeText("count=${preparationCount().get()}\nnanos=${preparationNanos().get()}\n")
}
