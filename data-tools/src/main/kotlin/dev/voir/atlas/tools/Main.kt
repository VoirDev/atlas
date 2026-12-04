package dev.voir.atlas.tools

import java.io.File
import kotlin.system.exitProcess

/**
 * Validates `data/` and writes the generated Kotlin source for one target.
 *
 * Arguments: the target (`core` or a dataset module name without `atlas-`), the data directory,
 * and the output directory, which is cleared first. Image files are read from the `assets/`
 * directory beside the data directory. Problems in the data are printed together and fail the run.
 *
 * @param args Target, data directory and output directory.
 */
fun main(args: Array<String>) {
    require(args.size == 3) { "Usage: <target> <data directory> <output directory>" }
    val (target, dataDir, outputDir) = args

    val data = DataDirectory(File(dataDir))
    val sources = try {
        when (target) {
            "core" -> CoreSources.generate(data)
            "currencies" -> CurrencySources.generate(data)
            "regions" -> RegionSources.generate(data)
            "languages" -> LanguageSources.generate(data)
            "timezones" -> TimezoneSources.generate(data)
            "central-banks" -> CentralBankSources.generate(data)
            "cryptos" -> CryptoSources.generate(data)
            "countries" -> CountrySources.generate(data)
            "states" -> StateSources.generate(data)
            "cities" -> CitySources.generate(data)
            "media" -> MediaSources.generate(data, File(dataDir).absoluteFile.resolveSibling("assets"))
            else -> error("Unknown target '$target'.")
        }
    } catch (problems: DataProblemsException) {
        System.err.println(problems.message)
        exitProcess(1)
    }

    val output = File(outputDir)
    output.deleteRecursively()
    for (source in sources) {
        source.writeTo(output)
    }
}
