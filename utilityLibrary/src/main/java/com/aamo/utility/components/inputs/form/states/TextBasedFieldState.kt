package com.aamo.utility.components.inputs.form.states

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.KeyboardType
import com.aamo.utility.components.inputs.form.FieldState
import com.aamo.utility.components.inputs.form.validators.Validator
import com.aamo.utility.extensions.EMPTY

open class TextBasedFieldState<T>(
  initEnabled: Boolean = true,
  initText: String = String.EMPTY,
  val valueConversion: (String) -> T,
  val valueValidators: Array<Validator<T>> = emptyArray(),
  val inputTransformation: InputTransformation? = null,
  val outputTransformation: OutputTransformation? = null,
  val keyboardType: KeyboardType = KeyboardType.Unspecified,
) : FieldState<T>(
  initEnabled = initEnabled,
) {
  val state = TextFieldState(initialText = initText)
  override val value by derivedStateOf { valueConversion(state.text.toString()) }

  override val isChanged by derivedStateOf { state.text.toString() != initText || enabled != initEnabled }
  override val isValid by derivedStateOf { valueValidators.all { it.validate(value) } }
  override val errors: List<@Composable (() -> String)> by derivedStateOf {
    valueValidators.filter { it.validate(value) }.map { it.error }
  }
}