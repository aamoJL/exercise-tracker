package com.aamo.utility.components.inputs.form.validators

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.aamo.utility.R

class TextValidator(
  validate: (String) -> Boolean,
  error: @Composable (() -> String),
) : Validator<String>(validate, error) {
  companion object {
    fun required(): Validator<String> = Validator(
      validate = { it.isNotEmpty() },
      error = { stringResource(R.string.input_error_required) },
    )
  }
}