import io.typeflows.fs.TypeflowsFSEntry
import io.typeflows.fs.TypeflowsResources
import io.typeflows.util.Builder

/**
 * Standard repository project files and directories for a Typeflows project.
 */
class ProjectStandards : Builder<TypeflowsFSEntry> {
    override fun build() = TypeflowsResources.of(ProjectStandards::class.java)
}
