package dev.voir.atlas.index

import kotlin.jvm.JvmInline

/**
 * Text that has already been through [TextIndex.normalize].
 *
 * Folding is the expensive half of a comparison, so dataset text is folded when its catalog is built
 * and kept in this form. The wrapper makes "already folded" a property of the type, so raw and folded
 * text cannot be swapped at a call site.
 *
 * @property value The folded text.
 */
@JvmInline
internal value class FoldedText private constructor(val value: String) {
    /** True when there is nothing left to compare against after folding. */
    val isEmpty: Boolean get() = value.isEmpty()

    /** Folding of raw text. */
    companion object {
        /** Stands in for text that folds away to nothing, and for absent values. */
        val EMPTY: FoldedText = FoldedText("")

        /**
         * Folds raw text for later comparison.
         * @param raw Raw text, or null for an absent value.
         * @return Folded text, or [EMPTY] when there was nothing to fold.
         */
        fun of(raw: String?): FoldedText = if (raw == null) EMPTY else FoldedText(TextIndex.normalize(raw))
    }
}
