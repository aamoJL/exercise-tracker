package com.aamo.utility.components.inputs.form.validators

import androidx.compose.runtime.Composable

open class Validator<T>(
  val validate: (T) -> Boolean,
  val error: @Composable () -> String,
)