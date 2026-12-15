package com.aamo.exercisetracker.ui.components.modals

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomModalBottomSheet(
  show: Boolean,
  onDismissRequest: () -> Unit,
  skipPartiallyExpanded: Boolean = true,
  maxHeightPercent: Float = .8f,
  dragHandle: @Composable (() -> Unit)? = { BottomSheetDefaults.DragHandle() },
  content: @Composable ColumnScope.() -> Unit,
) {
  var visibility by remember { mutableStateOf(SheetVisibility.HIDDEN) }
  val sheetState = rememberBottomSheetState(
    initialValue = SheetValue.Hidden,
    enabledValues = if (skipPartiallyExpanded) setOf(
      SheetValue.Hidden, SheetValue.Expanded
    )
    else setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded),
  )

  // Set visibility
  LaunchedEffect(show) {
    if (show) {
      visibility = SheetVisibility.VISIBLE
    }
    else if (visibility != SheetVisibility.HIDDEN) {
      visibility = SheetVisibility.CLOSING
    }
  }

  // Hide with animation when closing
  LaunchedEffect(visibility) {
    if (visibility == SheetVisibility.CLOSING) {
      sheetState.hide()
      visibility = SheetVisibility.HIDDEN
    }
  }

  if (visibility != SheetVisibility.HIDDEN) {
    ModalBottomSheet(
      sheetState = sheetState, onDismissRequest = onDismissRequest, dragHandle = dragHandle
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight(maxHeightPercent)
      ) {
        content()
      }
    }
  }
}