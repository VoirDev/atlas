package dev.voir.atlas.states.wire

import kotlinx.serialization.Serializable

/**
 * One country's states, as `atlas-states` encodes them.
 * @property states States in data order.
 */
@Serializable
internal class StatesWire(
    val states: List<StateWire> = emptyList(),
)

/**
 * The state fields of one entry in a country file's `states`; its `cities` go to `atlas-cities`.
 * @property id Subdivision identifier, prefixed with the country code.
 * @property name English name.
 * @property stateCode Code of the subdivision within its country, when it has one.
 * @property latitude Latitude of its centre in degrees, when known.
 * @property longitude Longitude of its centre in degrees, when known.
 * @property type Kind of subdivision, such as `province`, when known.
 * @property translations Names in translation locales.
 */
@Serializable
internal class StateWire(
    val id: String,
    val name: String,
    val stateCode: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val type: String? = null,
    val translations: List<StateTranslationWire> = emptyList(),
)

/**
 * A state's name in one translation locale.
 * @property locale Translation locale id.
 * @property name Translated name.
 */
@Serializable
internal class StateTranslationWire(
    val locale: String,
    val name: String,
)
