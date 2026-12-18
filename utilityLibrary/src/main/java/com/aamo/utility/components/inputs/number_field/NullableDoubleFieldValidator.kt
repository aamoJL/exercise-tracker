package com.aamo.utility.components.inputs.number_field

import com.aamo.utility.extensions.EMPTY
import com.aamo.utility.extensions.isValidDecimalNumberString
import com.aamo.utility.extensions.letIf

object NullableDoubleFieldValidator : FieldValidator<Double?> {
  override fun onValid(text: String, onValid: (value: Double?, text: String) -> Unit) {
    val result = transformText(text = text) ?: return

    getValueFromText(text = result) { value ->
      onValid(value, result)
    }
  }

  override fun onValid(value: Double?, onValid: (text: String) -> Unit): Boolean {
    return if (value?.isFinite() == false) false
    else {
      onValid(getTextFromValue(value = value))
      true
    }
  }

  private fun getTextFromValue(value: Double?): String {
    return value?.toBigDecimal()?.stripTrailingZeros()?.toPlainString() ?: String.EMPTY
  }

  private fun getValueFromText(text: String, onValid: ((Double?) -> Unit) = {}): Boolean {
    if (!text.isValidDecimalNumberString()) return false

    val value = when (text) {
      String.EMPTY -> null
      "." -> null
      "-" -> null
      "-." -> null
      else -> text.toDoubleOrNull() ?: return false
    }

    if (value?.isFinite() == false) return false

    onValid(value)
    return true
  }

  private fun transformText(text: String): String? {
    if (text.isEmpty()) return String.EMPTY

    // zeroes needs to be trimmed so the value will be valid when the text is "0-"
    //    leading zero will be left, if the value is a decimal
    val result = text.letIf({ a -> a.startsWith('0') }) { a ->
      a.trimStart('0').letIf({ b -> b.startsWith(".") }) { c -> "0".plus(c) }
    }

    if (!getValueFromText(result)) return null // invalid value

    return result.letIf({ it.isEmpty() }) { "0" }
  }
}