package ir.jaamebaade.jaamebaade_client.ui.theme

import androidx.compose.ui.graphics.Color

/** Always persist the light palette's original ARGB keys, regardless of the active theme. */
object HighlightColors {
    val Green = Color(0xFF8FBF6B)
    val Yellow = Color(0xFFE8D06A)
    val Blue = Color(0xFF7FA8D9)
    val Pink = Color(0xFFE38FA8)
    val Purple = Color(0xFFB08FD9)

    /** Must match [ir.jaamebaade.jaamebaade_client.model.Highlight]'s column default. */
    val Default = Green

    val palette = listOf(Green, Yellow, Blue, Pink, Purple)
    private val muted = mapOf(
        Green to Color(0xFF405438),
        Yellow to Color(0xFF655529),
        Blue to Color(0xFF344F68),
        Pink to Color(0xFF683E4D),
        Purple to Color(0xFF514268),
    )

    fun display(color: Color, dark: Boolean): Color =
        if (dark) muted[color] ?: color else color
}
