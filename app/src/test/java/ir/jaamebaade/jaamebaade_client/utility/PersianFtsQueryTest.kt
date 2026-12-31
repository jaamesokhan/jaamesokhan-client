package ir.jaamebaade.jaamebaade_client.utility

import org.junit.Assert.assertEquals
import org.junit.Test

class PersianFtsQueryTest {
    @Test fun prefixSpellingsAreEquivalent() {
        assertEquals(buildPersianFtsQuery("می روم"), buildPersianFtsQuery("می‌روم"))
        assertEquals(buildPersianFtsQuery("می روم"), buildPersianFtsQuery("میروم"))
    }
    @Test fun pluralSpellingsAreEquivalent() {
        assertEquals(buildPersianFtsQuery("کتاب ها"), buildPersianFtsQuery("کتاب‌ها"))
        assertEquals(buildPersianFtsQuery("کتاب ها"), buildPersianFtsQuery("کتابها"))
    }
    @Test fun operatorsAreQuoted() {
        assertEquals("\"OR*\"", buildPersianFtsQuery("OR"))
        assertEquals("", buildPersianFtsQuery("؟!"))
    }
}
