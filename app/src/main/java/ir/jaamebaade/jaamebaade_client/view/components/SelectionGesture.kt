package ir.jaamebaade.jaamebaade_client.view.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUp

/** Decide tap vs. selection once, so lifting after a long press cannot open the editor. */
internal suspend fun PointerInputScope.selectionGesture(
    tap: (Offset) -> Unit,
    start: (Offset) -> Unit,
    move: (Offset) -> Unit,
    finish: (Boolean) -> Unit,
) = awaitEachGesture {
    val down = awaitFirstDown()
    val pressed = awaitLongPressOrCancellation(down.id)
    if (pressed == null) {
        val up = currentEvent.changes.singleOrNull()
        if (up != null && up.id == down.id && up.changedToUp() &&
            (up.position - down.position).getDistance() <= viewConfiguration.touchSlop) {
            tap(up.position)
        }
    } else {
        start(pressed.position)
        val completed = drag(pressed.id) { change ->
            change.consume()
            move(change.position)
        }
        currentEvent.changes.forEach { if (it.changedToUp()) it.consume() }
        finish(completed)
    }
}
