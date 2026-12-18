package com.aamo.utility.components.inputs.form.transforms

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.delete
import com.aamo.utility.extensions.EMPTY

fun stringToInt(value: String): Int {
  return when (value) {
    String.EMPTY -> 0
    "-" -> 0
    else -> value.toIntOrNull()
  } ?: 0
}

fun stringToNullableInt(value: String): Int? {
  return when (value) {
    String.EMPTY -> null
    "-" -> 0
    else -> value.toIntOrNull()
  }
}

fun stringToDouble(value: String): Double {
  return when (value) {
    String.EMPTY -> 0.0
    "-" -> 0.0
    "." -> 0.0
    "-." -> 0.0
    else -> value.toDoubleOrNull()
  } ?: 0.0
}

val zeroAsNull: InputTransformation = InputTransformation {
  if (this.length == 1 && this.charAt(0) == '0') {
    this.delete(0, 1)
  }
}

fun min(limit: Int = Int.MIN_VALUE) = InputTransformation {
  this.asCharSequence().toString().toIntOrNull()?.also { value ->
    if (value < limit) this.revertAllChanges()
  }
}

fun max(limit: Int = Int.MAX_VALUE) = InputTransformation {
  this.asCharSequence().toString().toIntOrNull()?.also { value ->
    if (value > limit) this.revertAllChanges()
  }
}