package com.aamo.exercisetracker.features.exercise.form.models

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.aamo.utility.components.inputs.form.FormField
import com.aamo.utility.components.inputs.form.validators.Validator

class ExerciseSetFormFieldState(
  initValue: Int,
  valueValidators: Array<Validator<Int>> = emptyArray(),
) : FormField {
  var value: Int by mutableIntStateOf(initValue)

  override var enabled: Boolean = true
  override val isChanged by derivedStateOf { value != initValue }
  override val isValid: Boolean by derivedStateOf { valueValidators.all { it.validate(value) } }
  override val errors: List<@Composable (() -> String)> by derivedStateOf {
    valueValidators.filter { it.validate(value) }.map { it.error }
  }
}