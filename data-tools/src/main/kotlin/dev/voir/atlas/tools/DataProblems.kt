package dev.voir.atlas.tools

import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Collects every problem found in the data, so one run reports all of them.
 */
class DataProblems {
    /** Shared limits the data's scores keep to. */
    companion object {
        /** Range a popularity score may fall in. */
        val POPULARITY: IntRange = 0..100
    }

    /** Problems found so far, in the order they were found. */
    private val problems = mutableListOf<String>()

    /**
     * Records a problem when a condition does not hold.
     * @param condition What the data must satisfy.
     * @param message Describes the problem, naming the record and field.
     */
    fun expect(condition: Boolean, message: () -> String) {
        if (!condition) {
            problems += message()
        }
    }

    /**
     * Checks that identifiers are unique regardless of case, as lookups match them.
     * @param what Name of the collection, used in messages.
     * @param ids Identifiers in file order.
     */
    fun uniqueIds(what: String, ids: List<String>) {
        ids.groupBy { it.lowercase() }
            .filterValues { it.size > 1 }
            .forEach { (_, duplicates) -> problems += "$what: duplicate id ${duplicates.joinToString(" / ")}" }
    }

    /**
     * Checks that a reference names a known record.
     * @param what Record and field holding the reference.
     * @param reference Referenced identifier, or null when the field is empty.
     * @param known Identifiers that may be referenced.
     */
    fun resolves(what: String, reference: String?, known: Set<String>) {
        expect(reference == null || reference in known) { "$what: unknown reference '$reference'" }
    }

    /**
     * Checks that every reference in a list names a known record.
     * @param what Record and field holding the references.
     * @param references Referenced identifiers.
     * @param known Identifiers that may be referenced.
     */
    fun allResolve(what: String, references: List<String>, known: Set<String>) {
        references.filter { it !in known }.forEach { problems += "$what: unknown reference '$it'" }
    }

    /**
     * Checks that a score lies in its range.
     * @param what Record and field holding the score.
     * @param value The score.
     * @param range Allowed scores.
     */
    fun inRange(what: String, value: Int, range: IntRange) {
        expect(value in range) { "$what: $value outside $range" }
    }

    /**
     * Checks that a point lies on the globe.
     * @param what Record holding the point.
     * @param latitude Latitude in degrees.
     * @param longitude Longitude in degrees.
     */
    fun coordinates(what: String, latitude: Double, longitude: Double) {
        expect(latitude in -90.0..90.0) { "$what: latitude $latitude outside -90..90" }
        expect(longitude in -180.0..180.0) { "$what: longitude $longitude outside -180..180" }
    }

    /**
     * Checks that every translation is written in a declared locale, at most once.
     * @param what Record holding the translations.
     * @param locales Locale of each translation.
     * @param known Declared locale ids.
     */
    fun translations(what: String, locales: List<String>, known: List<String>) {
        locales.filter { it !in known }.forEach { problems += "$what: translation in undeclared locale '$it'" }
        locales.groupBy { it }.filterValues { it.size > 1 }.keys
            .forEach { problems += "$what: more than one translation in '$it'" }
    }

    /**
     * Checks that a value is an ISO 8601 calendar date.
     * @param what Record and field holding the date.
     * @param value Date text, or null when the field is empty.
     */
    fun isoDate(what: String, value: String?) {
        if (value == null) {
            return
        }

        try {
            LocalDate.parse(value)
        } catch (_: DateTimeParseException) {
            problems += "$what: '$value' is not an ISO 8601 date"
        }
    }

    /**
     * Fails when any problem was recorded.
     * @throws DataProblemsException Listing every problem.
     */
    fun throwIfAny() {
        if (problems.isNotEmpty()) {
            throw DataProblemsException(problems)
        }
    }
}

/**
 * The data failed validation.
 * @param problems Every problem found.
 */
class DataProblemsException(problems: List<String>) :
    IllegalStateException("data/ has ${problems.size} problem(s):\n" + problems.joinToString("\n") { "  - $it" })
