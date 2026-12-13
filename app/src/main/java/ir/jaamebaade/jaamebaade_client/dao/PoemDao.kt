package ir.jaamebaade.jaamebaade_client.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import ir.jaamebaade.jaamebaade_client.model.Pair
import ir.jaamebaade.jaamebaade_client.model.Poem
import ir.jaamebaade.jaamebaade_client.model.PoemWithFirstVerse
import ir.jaamebaade.jaamebaade_client.model.PoemWithPoet
import ir.jaamebaade.jaamebaade_client.model.Verse

@Dao
interface PoemDao {

    @Transaction
    @Insert
    fun insertAll(poem: List<Poem>)

    @Transaction
    @Query("SELECT * FROM poems")
    fun getAll(): List<Poem>

    @Transaction
    @Delete
    fun delete(poem: Poem)

    @Transaction
    @Update
    fun update(poem: Poem)

    @Query("SELECT * FROM poems WHERE category_id = :categoryId")
    fun getPoemsByCategory(categoryId: Int): List<Poem>

    @Query(
        """
            SELECT
                p.id AS poem_id,
                p.title AS poem_title,
                p.category_id AS poem_category_id,
                v.id AS verse_id,
                v.text AS verse_text,
                v.verse_order AS verse_verse_order,
                v.position AS verse_position,
                v.poem_id AS verse_poem_id,
                v.normalized_text AS verse_normalized_text
            FROM poems p
            JOIN verses v ON v.poem_id = p.id
            WHERE p.category_id = :categoryId 
            AND v.verse_order = 1
        """
    )
    fun getPoemPagingSource(categoryId: Int): PagingSource<Int, PoemWithFirstVerse>

    @Query("SELECT MIN(id) as `first`, MAX(id) as second FROM poems WHERE category_id = :categoryId")
    fun getFirstAndLastWithCategoryId(categoryId: Int): Pair


    @Query("SELECT * FROM poems WHERE id = :id")
    fun getPoemById(id: Int): Poem

    @Query("SELECT category_id FROM poems WHERE id = :poemId")

    fun getCategoryByPoemId(poemId: Int): Int

    // Shuffle the open collection independently of home-page filters and download metadata.
    @Query(
        """
        WITH RECURSIVE subtree(id) AS (
            SELECT id FROM categories WHERE id = :categoryId AND poet_id = :poetId
            UNION
            SELECT c.id FROM categories c JOIN subtree s ON c.parent_id = s.id
            WHERE c.poet_id = :poetId
        )
        SELECT p.id FROM poems p
        WHERE p.category_id IN (SELECT id FROM subtree)
        AND EXISTS (SELECT 1 FROM verses v WHERE v.poem_id = p.id AND v.verse_order = 1)
        ORDER BY RANDOM() LIMIT 1
        """
    )
    suspend fun shufflePoemId(poetId: Int, categoryId: Int): Int?

    // Global shuffle uses count + offset to avoid sorting the entire library.
    @Query(
        """
        SELECT COUNT(*)
        FROM poems pm
        JOIN categories c ON c.id = pm.category_id
        JOIN poets pt ON pt.id = c.poet_id
        WHERE (c.random_selected = 1 OR c.random_selected IS NULL)
        AND (pt.download_status IS NULL OR pt.download_status = 'Downloaded')
    """
    )
    fun getRandomPoemCandidateCount(): Int

    @Query(
        """
        SELECT
        pm.id AS poem_id,
        pm.title AS poem_title,
        pm.category_id AS poem_category_id,
        pt.id AS poet_id,
        pt.name AS poet_name,
        pt.description AS poet_description,
        pt.imageUrl AS poet_imageUrl,
        pt.download_status AS poet_download_status
        FROM poems pm
        JOIN categories c ON c.id = pm.category_id
        JOIN poets pt ON pt.id = c.poet_id
        WHERE (c.random_selected = 1 OR c.random_selected IS NULL)
        AND (pt.download_status IS NULL OR pt.download_status = 'Downloaded')
        ORDER BY pm.id
        LIMIT 1 OFFSET :offset
    """
    )
    fun getPoemAtRandomOffset(offset: Int): PoemWithPoet?

    @Query(
        """
        SELECT 
        pm.id AS poem_id,
        pm.title AS poem_title,
        pm.category_id AS poem_category_id,
        pt.id AS poet_id,
        pt.name AS poet_name,
        pt.description AS poet_description,
        pt.imageUrl AS poet_imageUrl,
        pt.download_status AS poet_download_status
        FROM poems pm
        JOIN categories c ON c.id = pm.category_id
        JOIN poets pt ON pt.id = c.poet_id
        WHERE pm.id = :poemId 
    """
    )
    fun getPoemWithPoet(poemId: Int): PoemWithPoet


    @Query(
        """
            SELECT
                v.id AS id,
                v.text AS text,
                v.verse_order AS verse_order,
                v.position AS position,
                v.poem_id AS poem_id,
                v.normalized_text AS normalized_text
            FROM poems p
            JOIN verses v ON v.poem_id = p.id
            WHERE p.id = :poemId 
            AND v.verse_order < 2
            ORDER BY v.verse_order ASC
        """
    )
    fun getPoemFirstVerse(poemId: Int): Verse
}
