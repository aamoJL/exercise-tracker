package com.aamo.exercisetracker.ui.components.inputs.duration_field

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aamo.exercisetracker.R
import com.aamo.utility.components.inputs.form.inputs.FormField
import com.aamo.utility.components.inputs.form.states.DurationFormFieldState
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DurationField(
  fieldState: DurationFormFieldState,
  modifier: Modifier = Modifier,
  shape: Shape = TextFieldDefaults.shape,
  imeAction: ImeAction = ImeAction.Next,
  colors: TextFieldColors = TextFieldDefaults.colors(),
) {
  var showError by rememberSaveable { mutableStateOf(false) }
  var hadFocus = rememberSaveable { false }

  val isError = remember(showError, fieldState.enabled, fieldState.isValid) {
    showError && fieldState.enabled && !fieldState.isValid
  }

  LaunchedEffect(Unit) {
    snapshotFlow { fieldState.isValid }.collectLatest {
      showError = false
    }
  }

  Column(
    modifier = modifier.onFocusChanged {
      if (hadFocus && !it.hasFocus) showError = !fieldState.isValid
      hadFocus = it.hasFocus
    },
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = modifier,
    ) {
      FormField(
        fieldState = fieldState.minutesState,
        label = {
          Text(
            text = stringResource(R.string.label_minutes),
            overflow = TextOverflow.Ellipsis,
            softWrap = false
          )
        },
        isError = isError,
        errorText = null,
        shape = shape,
        colors = colors,
        imeAction = ImeAction.Next,
        modifier = Modifier.weight(1f),
      )
      Text(
        text = ":",
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        modifier = Modifier.padding(horizontal = 6.dp),
      )
      FormField(
        fieldState = fieldState.secondsState,
        label = {
          Text(
            text = stringResource(R.string.label_seconds),
            overflow = TextOverflow.Ellipsis,
            softWrap = false
          )
        },
        isError = isError,
        errorText = null,
        shape = shape,
        colors = colors,
        imeAction = imeAction,
        modifier = Modifier.weight(1f),
      )
    }
    if (isError && fieldState.errors.isNotEmpty()) {
      Row(modifier = Modifier.padding(bottom = 4.dp)) {
        fieldState.errors.forEach { error ->
          Text(
            text = error.invoke(),
            style = MaterialTheme.typography.bodySmall,
            color = colors.errorSupportingTextColor,
            modifier = Modifier.padding(horizontal = 20.dp)
          )
        }
      }
    }
  }
}