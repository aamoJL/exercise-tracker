package com.aamo.utility.components.inputs.number_field

import com.aamo.utility.extensions.EMPTY

object NonZeroNullableIntFieldValidator : FieldValidator<Int?> {
  override fun onValid(text: String, onValid: (value: Int?, text: String) -> Unit) {
    NullableIntFieldValidator.onValid(text, onValid = { v, t ->
      if (v == 0) onValid(null, String.EMPTY)
      else onValid(v, t)
    })
  }

  override fun onValid(value: Int?, onValid: (text: String) -> Unit): Boolean {
    return NullableIntFieldValidator.onValid(value, onValid)
  }
}