package com.aamo.utility.components.inputs.form.transforms

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.delete
import com.aamo.utility.extensions.SPACE

val hideZero: OutputTransformation = OutputTransformation {
  if (this.length == 1 && this.charAt(0) == '0') {
    delete(0, 1)
  }
}

val trimStart: InputTransformation = InputTransformation {
  while (this.length > 0 && this.charAt(0) == Char.SPACE) {
    delete(0, 1)
  }
}