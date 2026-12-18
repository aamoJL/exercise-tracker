package com.aamo.utility.components.inputs.form.transforms

import androidx.compose.foundation.text.input.TextFieldBuffer
import com.aamo.utility.extensions.EMPTY

fun TextFieldBuffer.hideDisabled(enabled: Boolean) {
  if (!enabled) replace(0, length, String.EMPTY)
}