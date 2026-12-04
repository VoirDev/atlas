package dev.voir.atlas.cities.wire

import kotlinx.serialization.Serializable

/**
 * One country's cities, grouped by state, as `atlas-cities` encodes them.
 * @property states The country's states that have cities.
 */
@Serializable
internal class CitiesWire(
    val states: List<StateCitiesWire> = emptyList(),
)

/**
 * The cities of one state.
 * @property stateId State the cities lie in.
 * @property cities Its cities in data order.
 */
@Serializable
internal class StateCitiesWire(
    val stateId: String,
    val cities: List<CityWire> = emptyList(),
)

/**
 * One entry in a state's `cities` in a country file.
 * @property id Numeric city identifier.
 * @property name English name.
 * @property latitude Latitude in degrees.
 * @property longitude Longitude in degrees.
 * @property translations Names in translation locales.
 */
@Serializable
internal class CityWire(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val translations: List<CityTranslationWire> = emptyList(),
)

/**
 * A city's name in one translation locale.
 * @property locale Translation locale id.
 * @property name Translated name.
 */
@Serializable
internal class CityTranslationWire(
    val locale: String,
    val name: String,
)
