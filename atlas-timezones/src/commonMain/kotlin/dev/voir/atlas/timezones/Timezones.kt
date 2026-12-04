package dev.voir.atlas.timezones

import dev.voir.atlas.Atlas
import dev.voir.atlas.Dataset
import dev.voir.atlas.DatasetContext
import dev.voir.atlas.DatasetInstallation
import dev.voir.atlas.TimezoneId
import dev.voir.atlas.index.EncodedData
import dev.voir.atlas.timezones.wire.TimezonesWire
import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.protobuf.ProtoBuf
import kotlin.time.Duration.Companion.seconds

/**
 * The time zone dataset: IANA time zones with their standard offsets and localized names.
 *
 * ```
 * val atlas = Atlas { install(Timezones) }
 * atlas.timezones["Europe/Paris"]
 * ```
 */
public object Timezones : Dataset<TimezoneCatalog>, DatasetInstallation<TimezoneCatalog> {
    override val name: String = "timezones"

    /** This dataset, which is always loaded whole. */
    override val dataset: Dataset<TimezoneCatalog> get() = this

    override fun load(context: DatasetContext): TimezoneCatalog {
        val wire = ProtoBuf.decodeFromByteArray<TimezonesWire>(EncodedData.decode(TimezonesEncoded.chunks))
        val timezones = wire.timezones.map { timezone ->
            Timezone(
                id = TimezoneId(timezone.id),
                name = context.localizedName(
                    base = timezone.tzName,
                    translations = timezone.translations.map { it.locale to it.tzName },
                ),
                utcOffset = timezone.gmtOffset.seconds,
                utcOffsetName = timezone.gmtOffsetName,
                abbreviation = timezone.abbreviation,
                exemplarCity = timezone.exemplarCity,
            )
        }
        return TimezoneCatalog(timezones, context.locales)
    }
}

/**
 * Time zones installed in this Atlas.
 * @throws dev.voir.atlas.DatasetNotInstalledException When [Timezones] was not installed.
 */
public val Atlas.timezones: TimezoneCatalog get() = this[Timezones]
