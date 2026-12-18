package com.aamo.exercisetracker.features.exercise.form.models

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import com.aamo.utility.components.inputs.form.FormField
import com.aamo.utility.components.inputs.form.validators.Validator

class ExerciseSetFormFieldStateList(
  initValues: List<Int> = emptyList(),
  val valueValidators: Array<Validator<Int>> = emptyArray(),
) : FormField {
  override var enabled = true

  val fields = mutableStateListOf<ExerciseSetFormFieldState>(*initValues.map {
    createField(it)
  }.toTypedArray())

  override val isChanged: Boolean by derivedStateOf { initValues != fields.map { it.value } }
  override val isValid: Boolean by derivedStateOf { fields.all { it.isValid } }
  override val errors: List<@Composable (() -> String)> = emptyList()

  fun createField(value: Int): ExerciseSetFormFieldState {
    return ExerciseSetFormFieldState(
      initValue = value,
      valueValidators = valueValidators,
    )
  }
}