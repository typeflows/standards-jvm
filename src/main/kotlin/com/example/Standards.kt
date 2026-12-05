package com.example

import io.typeflows.fs.TypeflowsFSEntry
import io.typeflows.fs.TypeflowsResources
import io.typeflows.util.Builder

/**
 * Your organisation's standard repository files and directories.
 *
 * Typeflows exports the files in the resources folder of this class into each
 * repo that includes it, so that every project shares the same standards.
 */
class Standards : Builder<TypeflowsFSEntry> {
    override fun build() = TypeflowsResources.of(Standards::class.java)
}
