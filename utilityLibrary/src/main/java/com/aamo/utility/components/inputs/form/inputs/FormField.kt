package com.aamo.utility.components.inputs.form.inputs

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Density
import com.aamo.utility.components.inputs.form.states.TextBasedFieldState
import kotlinx.coroutines.flow.collectLatest

@Composable
fun <T> FormField(
  fieldState: TextBasedFieldState<T>,
  modifier: Modifier = Modifier,
  readOnly: Boolean = false,
  textStyle: TextStyle = LocalTextStyle.current,
  labelPosition: TextFieldLabelPosition = TextFieldLabelPosition.Inside(),
  label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
  placeholder: @Composable (() -> Unit)? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  trailingIcon: @Composable (() -> Unit)? = null,
  prefix: @Composable (() -> Unit)? = null,
  suffix: @Composable (() -> Unit)? = null,
  supportingText: @Composable (() -> Unit)? = null,
  errorText: @Composable ((String) -> Unit)? = { Text(it) },
  isError: Boolean? = null,
  imeAction: ImeAction = ImeAction.Next,
  capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
  onKeyboardAction: KeyboardActionHandler? = null,
  lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
  onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
  scrollState: ScrollState = rememberScrollState(),
  shape: Shape = TextFieldDefaults.shape,
  colors: TextFieldColors = TextFieldDefaults.colors(),
  // TODO: is 'defaultContentPadding' still internal?
  @Suppress("INVISIBLE_REFERENCE", "HardCodedStringLiteral")
  contentPadding: PaddingValues = TextFieldDefaults.defaultContentPadding(label, labelPosition),
  interactionSource: MutableInteractionSource? = null,
) {
  var showError by rememberSaveable { mutableStateOf(false) }
  var hadFocus = rememberSaveable { false }

  LaunchedEffect(Unit) {
    snapshotFlow { fieldState.isValid }.collectLatest {
      showError = false
    }
  }

  TextField(
    state = fieldState.state,
    inputTransformation = fieldState.inputTransformation,
    outputTransformation = fieldState.outputTransformation,
    isError = isError ?: showError,
    supportingText = if (supportingText != null || (errorText != null && showError && fieldState.enabled)) {
      {
        Column {
          supportingText?.invoke()
          if (showError) {
            fieldState.valueValidators.forEach { validator ->
              validator.error.invoke().let { errorText?.invoke(it) }
            }
          }
        }
      }
    }
    else null,
    modifier = modifier.onFocusChanged {
      if (hadFocus && !it.hasFocus) showError = !fieldState.isValid
      hadFocus = it.hasFocus
    },
    enabled = fieldState.enabled,
    // ....
    readOnly = readOnly,
    textStyle = textStyle,
    labelPosition = labelPosition,
    label = label,
    placeholder = placeholder,
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    prefix = prefix,
    suffix = suffix,
    keyboardOptions = KeyboardOptions(
      capitalization = capitalization,
      imeAction = imeAction,
      keyboardType = fieldState.keyboardType,
    ),
    onKeyboardAction = onKeyboardAction,
    lineLimits = lineLimits,
    onTextLayout = onTextLayout,
    scrollState = scrollState,
    shape = shape,
    colors = colors,
    contentPadding = contentPadding,
    interactionSource = interactionSource,
  )
}