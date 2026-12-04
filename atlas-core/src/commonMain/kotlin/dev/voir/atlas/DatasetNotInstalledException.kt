package dev.voir.atlas

/**
 * Thrown when an application reads a dataset it did not install.
 *
 * This is a configuration mistake rather than a runtime condition: the fix is to install the dataset
 * when building [Atlas].
 *
 * @property datasetName Name of the dataset that was read.
 */
public class DatasetNotInstalledException(
    public val datasetName: String,
) : IllegalStateException(
    "Dataset '$datasetName' is not installed. Install it in the Atlas builder before reading it.",
)
