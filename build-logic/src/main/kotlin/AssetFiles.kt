import org.gradle.api.Project
import org.gradle.api.file.FileTree
import java.io.File
import java.security.MessageDigest

/**
 * The image files under the root `assets/` directory that Atlas publishes: `flags/` and
 * `cryptos/`, without macOS folder metadata. `atlas-assets` packs exactly these files, and their
 * [assetsHash] names the folder they are hosted under.
 */
fun Project.assetFiles(): FileTree =
    rootProject.fileTree(rootProject.layout.projectDirectory.dir("assets")) {
        include("flags/**", "cryptos/**")
        exclude("**/.DS_Store")
    }

/**
 * Hashes the published image files, so any change to a file's path or content changes the hash.
 *
 * @param root The `assets/` directory the files' paths are relative to.
 * @param files The files of [assetFiles].
 * @return The first 12 hexadecimal digits of a SHA-256 over every relative path and content hash,
 *   in path order.
 */
fun assetsHash(root: File, files: Iterable<File>): String {
    val digest = MessageDigest.getInstance("SHA-256")
    files.map { it.relativeTo(root).invariantSeparatorsPath to it }
        .sortedBy { it.first }
        .forEach { (path, file) ->
            val content = MessageDigest.getInstance("SHA-256").digest(file.readBytes())
            digest.update("$path\n${content.toHex()}\n".toByteArray())
        }
    return digest.digest().toHex().take(12)
}

/** @return These bytes as lowercase hexadecimal. */
private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }
