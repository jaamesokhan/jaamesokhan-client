package ir.jaamebaade.jaamebaade_client.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import ir.jaamebaade.jaamebaade_client.model.Highlight
import ir.jaamebaade.jaamebaade_client.model.HighlightVersePoemPoet

@Dao
interface HighlightDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertHighlight(highlight: Highlight): Long

    @Query("""
        SELECT h.*, v.poem_id AS poemId, v.text FROM highlights h
        JOIN verses v ON v.id = h.verse_id
        WHERE :poemId IS NULL OR v.poem_id = :poemId
        ORDER BY v.poem_id, v.verse_order, h.start_index
    """)
    fun lines(poemId: Int?): List<HighlightLine>

    @Update
    fun updateHighlights(highlights: List<Highlight>)

    @Query("SELECT * FROM highlights")
    fun getAll(): List<Highlight>

    @Query("SELECT * FROM highlights WHERE verse_id = :verseId")
    fun getHighlightsForVerse(verseId: Int): List<Highlight>

    @Delete
    fun deleteHighlight(highlight: Highlight)

    @Delete
    fun deleteHighlights(highlights: List<Highlight>)

    @Query(
        """
            SELECT 
                hg.id AS highlight_id,
                hg.start_index AS highlight_start_index,
                hg.end_index AS highlight_end_index,
                hg.verse_id  AS highlight_verse_id,
                hg.created_at AS highlight_created_at,
                hg.color AS highlight_color,
                hg.group_id AS highlight_group_id,
                v.id AS verse_id,
                v.text AS verse_text, 
                v.poem_id AS verse_poem_id, 
                v.verse_order AS verse_verse_order,
                v.position AS verse_position,
                v.normalized_text AS verse_normalized_text,
                p.id AS poem_id, 
                p.title AS poem_title, 
                p.category_id AS poem_category_id,
                pt.id AS poet_id, 
                pt.name AS poet_name,
                pt.description AS poet_description,
                pt.imageUrl AS poet_imageUrl,
                pt.download_status AS poet_download_status
            FROM highlights hg
            JOIN verses v ON hg.verse_id = v.id
            JOIN poems p ON v.poem_id = p.id
            JOIN categories c ON p.category_id = c.id
            JOIN poets pt ON c.poet_id = pt.id
            ORDER BY highlight_created_at ASC
        """
    )
    fun getHighlightsWithVersePoemPoet(): List<HighlightVersePoemPoet>
}

data class HighlightLine(
    @androidx.room.Embedded val highlight: Highlight,
    val poemId: Int,
    val text: String,
)
