package ir.jaamebaade.jaamebaade_client

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import ir.jaamebaade.jaamebaade_client.model.Highlight
import ir.jaamebaade.jaamebaade_client.repository.normalizeRanges
import ir.jaamebaade.jaamebaade_client.ui.theme.HighlightColors
import ir.jaamebaade.jaamebaade_client.view.SelectionToolbarPositionProvider
import org.junit.Assert.*
import org.junit.Test

class HighlightTest {
    private val lines = (1L..3L).associateWith { "دل از من برد" }
    private fun mark(id: Int, start: Int, end: Int, color: Int = id) =
        Highlight(id, 1L, start, end, id.toLong(), color, "g$id")

    @Test fun splitKeepsOriginalLabelSourceAndSeparatesGroups() {
        val result = normalizeRanges(listOf(mark(1, 0, 12), mark(2, 3, 8)), emptyMap(), lines, true)
        assertEquals(listOf(1, 2, 1), result.map { it.id })
        assertEquals(listOf(0 to 3, 3 to 8, 8 to 12), result.map { it.startIndex to it.endIndex })
        assertEquals(3, result.map { it.groupId }.distinct().size)
    }

    @Test fun newestWinsEvenAfterClockChange() {
        val rows = listOf(mark(2, 0, 8), mark(1, 3, 12))
        val result = normalizeRanges(rows, emptyMap(), lines, false, "g1")
        assertEquals(listOf(0 to 3, 3 to 12), result.map { it.startIndex to it.endIndex })
    }

    @Test fun matchingNeighborsOnlyJoinAfterEditing() {
        val rows = listOf(mark(1, 0, 2), mark(2, 3, 8, 1))
        assertEquals(2, normalizeRanges(rows, emptyMap(), lines, false).size)
        assertEquals(2, normalizeRanges(rows, mapOf(1 to setOf(42)), lines, true).size)
        assertEquals(8, normalizeRanges(rows, emptyMap(), lines, true).single().endIndex)
    }

    @Test fun overwrittenMiddleVerseSeparatesRemainingGroups() {
        val original = mark(1, 0, 12)
        val rows = listOf(original, original.copy(id = 2, verseId = 2),
            mark(4, 0, 12).copy(verseId = 2), original.copy(id = 3, verseId = 3))
        val result = normalizeRanges(rows, emptyMap(), lines, true)
        assertEquals(listOf(1, 4, 3), result.map { it.id })
        assertEquals(3, result.map { it.groupId }.distinct().size)
        assertEquals(result, normalizeRanges(result, emptyMap(), lines, true))
    }

    @Test fun toolbarClearsFullSelectionAndRespectsMargins() {
        fun position(bounds: Rect) = SelectionToolbarPositionProvider(bounds, 12)
            .calculatePosition(IntRect.Zero, IntSize(360, 640), LayoutDirection.Rtl, IntSize(240, 48))
        val above = position(Rect(280f, 130f, 355f, 460f))
        assertEquals(70, above.y)
        assertEquals(108, above.x)
        val below = position(Rect(4f, 30f, 60f, 180f))
        assertEquals(192, below.y)
        assertEquals(12, below.x)
    }

    @Test fun darkPaletteHasReadableContrastAndStableLightKeys() {
        HighlightColors.palette.forEach {
            assertEquals(it, HighlightColors.display(it, false))
            val background = HighlightColors.display(it, true)
            assertTrue((Color(0xFFE6E2D9).luminance() + .05f) / (background.luminance() + .05f) >= 4.5f)
        }
    }
}
