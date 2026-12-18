package com.aamo.utility.components.inputs.number_field

import com.aamo.utility.extensions.EMPTY
import com.aamo.utility.extensions.letIf

object NonZeroIntFieldValidator : FieldValidator<Int> {
  override fun onValid(text: String, onValid: (value: Int, text: String) -> Unit) {
    IntFieldValidator.onValid(text, onValid = { v, t ->
      if (v == 0) onValid(0, String.EMPTY)
      else onValid(v, t)
    })
  }

  override fun onValid(value: Int, onValid: (text: String) -> Unit): Boolean {
    return IntFieldValidator.onValid(value) { t ->
      onValid(t.letIf({ value == 0 }) { String.EMPTY })
    }
  }
}