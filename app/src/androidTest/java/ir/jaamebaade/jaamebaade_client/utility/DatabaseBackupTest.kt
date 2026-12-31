package ir.jaamebaade.jaamebaade_client.utility

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import ir.jaamebaade.jaamebaade_client.database.AppDatabase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.StringReader
import java.io.StringWriter

class DatabaseBackupTest {
    private lateinit var db: AppDatabase
    private lateinit var backup: DatabaseBackup

    @Before fun init() {
        db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext, AppDatabase::class.java
        ).build()
        backup = DatabaseBackup(db)
    }

    @After fun close() { db.close() }

    @Test fun backupRoundTripAndTruncationRollback() {
        db.openHelper.writableDatabase.execSQL("INSERT INTO poets(id,name,description,imageUrl,download_status) VALUES (1,'test','',NULL,'Downloaded')")
        val text = StringWriter().also(backup::export).toString()
        db.openHelper.writableDatabase.execSQL("DELETE FROM poets")
        backup.restore(StringReader(text))
        assertEquals(1, db.poetDao().getAll().single().id)
        assertTrue(runCatching { backup.restore(StringReader(text.dropLast(10))) }.isFailure)
        assertEquals(1, db.poetDao().getAll().single().id)
    }
}
