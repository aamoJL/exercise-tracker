package com.aamo.utility.components.inputs.form.states

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.delete
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.then
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.coerceIn
import androidx.compose.ui.text.input.KeyboardType
import com.aamo.utility.components.inputs.form.transforms.stringToDouble
import com.aamo.utility.components.inputs.form.transforms.stringToInt
import com.aamo.utility.components.inputs.form.transforms.stringToNullableInt
import com.aamo.utility.components.inputs.form.validators.Validator
import com.aamo.utility.extensions.EMPTY
import com.aamo.utility.extensions.toStringTrimmed

class NumberFormFieldState(
  initEnabled: Boolean = true,
  initValue: Int = 0,
  valueValidators: Array<Validator<Int>> = emptyArray(),
  inputTransformation: InputTransformation? = null,
  outputTransformation: OutputTransformation? = null,
) : TextBasedFieldState<Int>(
  initEnabled = initEnabled,
  initText = initValue.toString(),
  valueConversion = { stringToInt(it) },
  valueValidators = valueValidators,
  keyboardType = KeyboardType.Number,
  inputTransformation = InputTransformation {
    val textChanged = this.asCharSequence().toString() != this.originalText

    while (this.length > 0 && this.charAt(0) == '0') {
      this.delete(0, 1)
    }

    if (this.length == 0) insert(0, "0")

    var newSelection = this.selection

    // Validate changes
    this.asCharSequence().toString().also { value ->
      if (!when (value) {
          "-" -> true
          this.originalText -> false
          else -> value.toIntOrNull() != null
        }) {
        // Invalid value
        this.revertAllChanges()

        if (textChanged) newSelection = this.selection
      }
    }

    // move cursor, if no changes was made to the text
    this.selection = newSelection.coerceIn(0, length)
  }.let { default ->
    inputTransformation?.let { custom -> default.then(custom) } ?: default
  },
  outputTransformation = outputTransformation,
) {
  fun update(value: Int) {
    this.state.edit { replace(0, length, value.toString()) }
  }
}

class NullableNumberFormFieldState(
  initEnabled: Boolean = true,
  initValue: Int? = null,
  valueValidators: Array<Validator<Int?>> = emptyArray(),
  inputTransformation: InputTransformation? = null,
  outputTransformation: OutputTransformation? = null,
) : TextBasedFieldState<Int?>(
  initEnabled = initEnabled,
  initText = initValue?.toString() ?: String.EMPTY,
  valueConversion = { stringToNullableInt(it) },
  valueValidators = valueValidators,
  keyboardType = KeyboardType.Decimal,
  inputTransformation = InputTransformation {
    val textChanged = this.asCharSequence().toString() != this.originalText

    // Trim leading duplicate zeroes
    while (length > 1 && charAt(0) == '0') {
      delete(0, 1)
    }

    // move selection to end, if text changed to "0"
    if (textChanged && this.length == 1 && this.charAt(0) == '0') {
      this.selection = TextRange(1, 1)
    }

    var newSelection = this.selection

    // Validate changes
    this.asCharSequence().toString().also { value ->
      if (!when (value) {
          "-" -> true
          String.EMPTY -> true
          this.originalText -> false
          else -> value.toIntOrNull() != null
        }) {
        // Invalid value
        this.revertAllChanges()

        if (textChanged) newSelection = this.selection
      }
    }

    // move cursor
    this.selection = newSelection
  }.let { default ->
    inputTransformation?.let { custom -> default.then(custom) } ?: default
  },
  outputTransformation = outputTransformation,
)

class DecimalFormFieldState(
  initValue: Double = 0.0,
  valueValidators: Array<Validator<Double>> = emptyArray(),
  inputTransformation: InputTransformation? = null,
  outputTransformation: OutputTransformation? = null,
) : TextBasedFieldState<Double>(
  initText = initValue.toStringTrimmed(),
  valueConversion = { stringToDouble(it) },
  valueValidators = valueValidators,
  keyboardType = KeyboardType.Decimal,
  inputTransformation = InputTransformation {
    val textChanged = this.asCharSequence().toString() != this.originalText

    // Trim leading zeroes
    while (this.length > 0 && this.charAt(0) == '0') {
      this.delete(0, 1)
    }

    // Change empty to "0"
    if (this.length == 0) {
      insert(0, "0")
    }

    // Add zero, if the first character is a decimal separator
    if (this.charAt(0) == '.') {
      insert(0, "0")
    }

    // Trim leading duplicate zeroes after minus sign
    if (this.charAt(0) == '-') {
      while (this.length >= 3 && this.charAt(1) == '0' && this.charAt(2) == '0') {
        delete(1, 2)
      }
    }

    var newSelection = this.selection

    // Validate changes
    this.asCharSequence().toString().also { value ->
      if (!when (value) {
          String.EMPTY -> true
          "-" -> true
          "-." -> true
          this.originalText -> false
          else -> value.toDoubleOrNull()?.let { if (it.isFinite()) it else null } != null
        }) {
        // Invalid value
        this.revertAllChanges()

        if (textChanged) newSelection = this.selection
      }
    }

    // move cursor, if no changes was made to the text
    this.selection = newSelection
  }.let { default ->
    inputTransformation?.let { custom -> default.then(custom) } ?: default
  },
  outputTransformation = outputTransformation,
)