package ir.jaamebaade.jaamebaade_client.repository

import ir.jaamebaade.jaamebaade_client.database.AppDatabase
import ir.jaamebaade.jaamebaade_client.model.Highlight
import ir.jaamebaade.jaamebaade_client.model.HighlightLabelCrossRef
import java.util.concurrent.Callable
import javax.inject.Inject

class HighlightRepository @Inject constructor(appDatabase: AppDatabase) {
    private val db = appDatabase
    private val highlightDao = db.highlightDao()
    private val refs = db.highlightLabelCrossRefDao()

    // Defer joining neighbors until the picker closes. The temporary default
    // green must never cause a later recolor to spread into an older highlight.
    fun saveSelection(poemId: Int, rows: List<Highlight>) = db.runInTransaction(Callable {
        rows.forEach { highlightDao.insertHighlight(it) }
        normalize(poemId, rows.first().groupId)
        db.verseDao().getPoemVersesWithHighlights(poemId)
    })

    fun loadPoem(poemId: Int) = db.runInTransaction(Callable {
        normalize(poemId)
        db.verseDao().getPoemVersesWithHighlights(poemId)
    })

    fun normalizeLibrary() = db.runInTransaction { normalize(null) }

    private fun normalize(poemId: Int?, newestGroup: String? = null) {
        val lines = highlightDao.lines(poemId)
        if (lines.isEmpty()) return
        val labels = refs.linksForPoem(poemId)
            .groupBy({ it.highlightId }, { it.labelId })
            .mapValues { it.value.toSet() }
        for (poem in lines.groupBy { it.poemId }.values) {
            val original = poem.associate { it.highlight.id to it.highlight }
            val normalized = normalizeRanges(
                original.values.toList(), labels, poem.associate { it.highlight.verseId to it.text },
                mergeAdjacent = newestGroup == null, newestGroup = newestGroup,
            )
            val retained = mutableSetOf<Int>()
            val changed = mutableListOf<Highlight>()
            for (row in normalized) {
                if (retained.add(row.id)) {
                    if (row != original[row.id]) changed.add(row)
                } else {
                    val id = highlightDao.insertHighlight(row.copy(id = 0)).toInt()
                    labels[row.id].orEmpty().forEach { refs.assign(HighlightLabelCrossRef(id, it)) }
                }
            }
            if (changed.isNotEmpty()) highlightDao.updateHighlights(changed)
            val removed = original.filterKeys { it !in retained }.values
            if (removed.isNotEmpty()) highlightDao.deleteHighlights(removed.toList())
        }
    }

    fun updateHighlights(highlights: List<Highlight>) = highlightDao.updateHighlights(highlights)
    fun deleteHighlight(highlight: Highlight) = highlightDao.deleteHighlight(highlight)
    fun deleteHighlights(highlights: List<Highlight>) = highlightDao.deleteHighlights(highlights)
    fun getAllHighlightsWithVersePoemPoet() = highlightDao.getHighlightsWithVersePoemPoet()
}