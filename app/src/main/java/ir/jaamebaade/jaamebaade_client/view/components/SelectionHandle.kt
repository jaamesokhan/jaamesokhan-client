package ir.jaamebaade.jaamebaade_client.view.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection

@Composable
internal fun SelectionHandle(
    point: Offset,
    onStart: () -> Unit,
    onMove: (Offset) -> Unit,
    onFinish: (Boolean) -> Unit,
) {
    val currentMove = rememberUpdatedState(onMove)
    val currentStart = rememberUpdatedState(onStart)
    val currentFinish = rememberUpdatedState(onFinish)
    Popup(popupPositionProvider = object : PopupPositionProvider {
        override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize,
            layoutDirection: LayoutDirection, popupContentSize: IntSize) =
            IntOffset(point.x.toInt() - popupContentSize.width / 2, point.y.toInt() - popupContentSize.height / 4)
    }) {
        Box(Modifier.size(32.dp).pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { currentStart.value() },
                onDragCancel = { currentFinish.value(false) },
                onDragEnd = { currentFinish.value(true) },
                onDrag = { change, delta ->
                    change.consume()
                    currentMove.value(delta)
                },
            )
        }.padding(9.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
    }
}
