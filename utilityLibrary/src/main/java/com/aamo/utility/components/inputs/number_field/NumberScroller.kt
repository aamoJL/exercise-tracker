package com.aamo.utility.components.inputs.number_field

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Suppress("unused", "HardCodedStringLiteral")
@Composable
fun NumberScroller(
  value: Int,
  min: Int,
  max: Int,
  onValueChange: (Int) -> Unit,
  modifier: Modifier = Modifier,
  transformText: (value: Int) -> String = { it.toString() },
  style: TextStyle = MaterialTheme.typography.displayLarge.copy(fontSize = 128.sp),
) {
  val values = remember(min, max) { (min..max).map { it } }
  var valueCache by remember { mutableIntStateOf(value) }
  val state = rememberLazyListState(values.indexOf(value))
  val density = LocalDensity.current
  val textMeasurer = rememberTextMeasurer(0)
  val height = remember(style, values) {
    with(density) {
      textMeasurer.measure(values.first().toString(), style).size.height.toDp()
    }
  }

  LaunchedEffect(value) {
    if (valueCache != value) {
      state.scrollToItem(values.indexOf(value))
    }
  }

  LaunchedEffect(state) {
    snapshotFlow { state.firstVisibleItemIndex }.collect {
      values[it].also { newValue ->
        valueCache = newValue

        if (value != newValue) {
          onValueChange(newValue)
        }
      }
    }
  }

  Box(modifier = modifier) {
    LazyColumn(
      state = state,
      flingBehavior = rememberSnapFlingBehavior(lazyListState = state),
      overscrollEffect = null,
      modifier = Modifier
        .fillMaxWidth()
        .height(height)
    ) {
      items(values) { value ->
        Text(
          text = transformText(value),
          style = style,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}