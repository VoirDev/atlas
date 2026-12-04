package dev.voir.atlas

/**
 * Marks declarations that exist for Atlas dataset modules rather than for applications.
 *
 * Dataset artifacts are built on the same indexes and search engine as `atlas-core`, so those
 * declarations are public. They change without notice between versions: an application that opts in
 * takes on that risk.
 */
@RequiresOptIn(
    message = "This API is for Atlas dataset modules and may change in any release.",
    level = RequiresOptIn.Level.ERROR,
)
@Retention(AnnotationRetention.BINARY)
@Target(
    AnnotationTarget.CLASS,
    AnnotationTarget.FUNCTION,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.CONSTRUCTOR,
    AnnotationTarget.TYPEALIAS,
)
public annotation class AtlasInternalApi
