package dev.voir.atlas.tools

import dev.voir.atlas.timezones.wire.TimezoneWire
import dev.voir.atlas.timezones.wire.TimezonesWire
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

/** Generates the encoded data of `atlas-timezones`. */
object TimezoneSources {
    /** Standard offsets that exist anywhere: UTC-12:00 to UTC+14:00, in seconds. */
    private val OFFSETS = -12 * 3600..14 * 3600

    /**
     * Validates `timezones.json` and encodes it.
     * @param data The data directory.
     * @return The generated files.
     * @throws DataProblemsException When the time zones are invalid.
     */
    fun generate(data: DataDirectory): List<GeneratedSource> {
        val timezones = data.read("timezones.json", ListSerializer(TimezoneWire.serializer()))

        val problems = DataProblems()
        problems.uniqueIds("timezones", timezones.map { it.id })
        for (timezone in timezones) {
            val what = "timezone ${timezone.id}"
            problems.inRange("$what gmtOffset", timezone.gmtOffset, OFFSETS)
            problems.translations(what, timezone.translations.map { it.locale }, data.localeIds)
        }
        problems.throwIfAny()

        val bytes = ProtoBuf.encodeToByteArray(TimezonesWire(timezones))
        return listOf(GeneratedSource.encoded("dev.voir.atlas.timezones", "TimezonesEncoded", "timezones.json", bytes))
    }
}
