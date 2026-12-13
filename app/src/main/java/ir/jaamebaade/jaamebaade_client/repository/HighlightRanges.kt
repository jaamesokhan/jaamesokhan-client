package ir.jaamebaade.jaamebaade_client.repository

import ir.jaamebaade.jaamebaade_client.model.Highlight
import java.util.UUID

/**
 * Input is in reading order within one poem. Keep the source ID on each fragment
 * until persistence so split rows can inherit all their original label links.
 */
internal fun normalizeRanges(
    rows: List<Highlight>,
    labels: Map<Int, Set<Int>>,
    text: Map<Long, String>,
    mergeAdjacent: Boolean,
    newestGroup: String? = null,
): List<Highlight> {
    val result = mutableListOf<Highlight>()
    val usedGroups = mutableSetOf<String>()
    var previousSource: String? = null
    for ((verseId, ranges) in rows.groupBy { it.verseId }) {
        val verse = text.getValue(verseId)
        val boundaries = ranges.flatMap { listOf(it.startIndex, it.endIndex) }.distinct().sorted()
        val priority = compareBy<Highlight>({ it.groupId == newestGroup }, { it.createdAt }, { it.id })
        for ((start, end) in boundaries.zipWithNext()) {
            val winner = ranges.filter { it.startIndex <= start && it.endIndex >= end }
                .maxWithOrNull(priority) ?: continue
            val previous = result.lastOrNull()
            val source = winner.groupId.ifBlank { "legacy-${winner.id}" }
            val sameVerse = previous?.verseId == verseId
            val sameStyle = previous != null && previous.color == winner.color &&
                labels[previous.id].orEmpty() == labels[winner.id].orEmpty()
            val adjacent = previous != null && sameVerse &&
                verse.substring(previous.endIndex, start).isBlank()
            if (previous != null && adjacent && sameStyle &&
                (previous.id == winner.id || mergeAdjacent)) {
                result[result.lastIndex] = previous.copy(endIndex = end)
            } else {
                // A new selection through the middle of a group leaves independently editable ends.
                val group = when {
                    previous != null && !sameVerse && source == previousSource -> previous.groupId
                    usedGroups.add(source) -> source
                    else -> UUID.randomUUID().toString()
                }
                result.add(winner.copy(startIndex = start, endIndex = end, groupId = group))
            }
            previousSource = source
        }
    }
    return result
}
