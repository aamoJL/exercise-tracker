@file:Suppress("SameParameterValue")

package com.aamo.utility.components.inputs.number_field

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aamo.utility.extensions.EMPTY

data class CountInputDrag(
  val enabled: Boolean = true, val deltaPx: Int = 50
)

object CountInputDefaults {
  val drag = CountInputDrag()
}

@Composable
fun CountInput(
  value: Int,
  onValueChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
  label: String = String.EMPTY,
  minValue: Int = Int.MIN_VALUE,
  maxValue: Int = Int.MAX_VALUE,
  text: @Composable (value: Int) -> Unit = {
    Text(text = it.toString(), style = MaterialTheme.typography.bodyLarge)
  },
  addIcon: @Composable () -> Unit = { Text("+", fontSize = 32.sp) },
  removeIcon: @Composable () -> Unit = { Text("-", fontSize = 32.sp) },
  color: Color = MaterialTheme.colorScheme.secondaryContainer,
  shape: CornerBasedShape = MaterialTheme.shapes.small,
  shadowElevation: Dp = 0.dp,
  containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
  drag: CountInputDrag? = null,
) {
  var dragStartValue by remember { mutableIntStateOf(value) }
  var dragDelta by remember { mutableFloatStateOf(0f) }

  ButtonDefaults.textButtonColors()

  Column {
    if (label.isNotEmpty()) {
      Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
    Surface(
      shape = shape,
      shadowElevation = shadowElevation,
      color = containerColor,
      modifier = modifier,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(IntrinsicSize.Max)
      ) {
        FilledIconButton(
          onClick = { onValueChange(value - 1) },
          shape = RectangleShape,
          enabled = value > minValue,
          colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = color,
            contentColor = MaterialTheme.colorScheme.contentColorFor(color),
          ),
          modifier = Modifier
            .fillMaxHeight()
            .aspectRatio(1f),
        ) {
          removeIcon()
        }
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .fillMaxHeight()
            .weight(1f)
            .padding(4.dp)
            .draggable(
              enabled = drag?.enabled ?: false,
              orientation = Orientation.Horizontal,
              onDragStarted = {
                dragStartValue = value
                dragDelta = 0f
              },
              state = rememberDraggableState { delta ->
                if (drag == null) return@rememberDraggableState

                dragDelta += delta
                onValueChange(
                  (dragStartValue + (dragDelta / drag.deltaPx).toInt()).coerceIn(minValue, maxValue)
                )
              },
            ),
        ) {
          text(value)
        }
        FilledIconButton(
          onClick = { onValueChange(value + 1) },
          shape = RectangleShape,
          enabled = value < maxValue,
          colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = color,
            contentColor = MaterialTheme.colorScheme.contentColorFor(color),
          ),
          modifier = Modifier
            .fillMaxHeight()
            .aspectRatio(1f),
        ) {
          addIcon()
        }
      }
    }
  }
}

@Suppress("HardCodedStringLiteral")
@Preview(showBackground = true)
@Composable
private fun Preview() {
  CountInput(
    value = 123,
    onValueChange = {},
    label = "Label",
    minValue = 0,
    maxValue = 200,
    modifier = Modifier
  )
}