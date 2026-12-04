package dev.voir.atlas.timezones

import dev.voir.atlas.LocalizedName
import dev.voir.atlas.TimezoneId
import kotlin.time.Duration

/**
 * An IANA time zone.
 *
 * Offsets describe the zone's standard time; daylight saving time is not modeled.
 * One instance exists per time zone in an [dev.voir.atlas.Atlas]; compare time zones by [id].
 *
 * @property id IANA zone name, such as `Europe/Paris`.
 * @property name Name of the zone's standard time, such as `Central European Time`, in English and
 *   in every translation locale the Atlas holds.
 * @property utcOffset Standard offset from UTC; negative west of Greenwich.
 * @property utcOffsetName Standard offset spelled as `UTC+01:00`.
 * @property abbreviation Abbreviation of the zone's standard time, such as `CET`.
 * @property exemplarCity City the zone is named for, such as `Paris`.
 */
public class Timezone internal constructor(
    public val id: TimezoneId,
    public val name: LocalizedName,
    public val utcOffset: Duration,
    public val utcOffsetName: String,
    public val abbreviation: String,
    public val exemplarCity: String,
) {
    /** @return `Timezone(Europe/Paris)`. */
    override fun toString(): String = "Timezone($id)"
}
