package com.example

import io.typeflows.fs.TypeflowsFSEntry
import io.typeflows.fs.TypeflowsResources
import io.typeflows.util.Builder

/**
 * Standard repository project files and directories
 *
 * This class provides a predefined set of files and directories that
 * conform to the recommended structure for Http4k projects, facilitating
 * consistency and best practices across projects.
 */
class Standards : Builder<TypeflowsFSEntry> {
    override fun build() = TypeflowsResources.of(Standards::class.java)
}
