package ir.jaamebaade.jaamebaade_client.ui.theme

import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TypographyTest {
    @Test
    fun persianTextHasRoomForAscendersAndDescenders() {
        for (font in CustomFonts.getAllFonts()) {
            with(font.specs) {
                for (group in listOf(label, body, title, display, headline)) {
                    for (size in listOf(group.small, group.medium, group.large)) {
                        assertTrue(
                            "${font.name}: ${size.fontSize} text with ${size.lineHeight} lines",
                            size.lineHeight.value >= size.fontSize.value * 1.25f,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun labelsAndMenuRowsStaySmallerThanHeadings() {
        with(Typography) {
            assertEquals(12.sp, labelSmall.fontSize)
            assertEquals(13.sp, labelMedium.fontSize)
            assertEquals(14.sp, labelLarge.fontSize)
            assertEquals(15.sp, menuLabel.fontSize)
            assertEquals(16.sp, titleMedium.fontSize)
            assertTrue(titleMedium.fontSize < headlineMedium.fontSize)
        }
    }
}
