package dev.voir.atlas.timezones.wire

import kotlinx.serialization.Serializable

/**
 * Every time zone, as `atlas-timezones` encodes them.
 * @property timezones Time zones in `data/timezones.json` order.
 */
@Serializable
internal class TimezonesWire(
    val timezones: List<TimezoneWire> = emptyList(),
)

/**
 * One record of `data/timezones.json`.
 * @property id IANA zone name.
 * @property gmtOffset Standard offset from UTC, in seconds.
 * @property gmtOffsetName Standard offset spelled as `UTC+04:30`.
 * @property abbreviation Abbreviation of the zone's standard time.
 * @property tzName English name of the zone's standard time.
 * @property translations Time names in translation locales.
 * @property exemplarCity City the zone is named for.
 */
@Serializable
internal class TimezoneWire(
    val id: String,
    val gmtOffset: Int,
    val gmtOffsetName: String,
    val abbreviation: String,
    val tzName: String,
    val translations: List<TimezoneTranslationWire> = emptyList(),
    val exemplarCity: String,
)

/**
 * A time zone's time name in one translation locale.
 * @property locale Translation locale id.
 * @property tzName Translated name.
 */
@Serializable
internal class TimezoneTranslationWire(
    val locale: String,
    val tzName: String,
)
