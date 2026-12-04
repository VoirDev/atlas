package dev.voir.atlas.consumer

import dev.voir.atlas.DatasetContext

/** Reads a dataset loading context, which only dataset modules may do. */
fun locales(context: DatasetContext): Any = context.locales
