package com.aamo.utility.components.inputs.form.validators

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aamo.utility.R

class IntValidator(
  validate: (Int) -> Boolean,
  error: @Composable (() -> String),
) : Validator<Int>(validate, error) {
  companion object {
    fun required(): Validator<Int> = Validator(
      validate = { it > 0 },
      error = { stringResource(R.string.input_error_required) },
    )
  }
}