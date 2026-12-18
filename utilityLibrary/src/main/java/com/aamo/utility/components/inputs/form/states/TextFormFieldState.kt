package com.aamo.utility.components.inputs.form.states

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.ui.text.input.KeyboardType
import com.aamo.utility.components.inputs.form.transforms.trimStart
import com.aamo.utility.components.inputs.form.validators.Validator
import com.aamo.utility.extensions.EMPTY

class TextFormFieldState(
  initEnabled: Boolean = true,
  initValue: String = String.EMPTY,
  valueValidators: Array<Validator<String>> = emptyArray(),
  outputTransformation: OutputTransformation? = null,
) : TextBasedFieldState<String>(
  initEnabled = initEnabled,
  initText = initValue,
  valueConversion = { it },
  valueValidators = valueValidators,
  inputTransformation = trimStart,
  outputTransformation = outputTransformation,
  keyboardType = KeyboardType.Text
) {
  fun update(value: String) {
    state.edit { replace(0, length, value) }
  }
}

class NullableTextFormFieldState(
  initText: String?,
  valueValidators: Array<Validator<String?>> = emptyArray(),
  outputTransformation: OutputTransformation? = null,
) : TextBasedFieldState<String?>(
  initText = initText ?: String.EMPTY,
  valueConversion = { it.ifBlank { null } },
  valueValidators = valueValidators,
  inputTransformation = trimStart,
  outputTransformation = outputTransformation,
  keyboardType = KeyboardType.Text
)