package com.aamo.exercisetracker.features.routine.form.models

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import com.aamo.exercisetracker.utility.extensions.date.Day
import com.aamo.utility.components.inputs.form.FormField

class RoutineScheduleFieldState(
  initValues: List<Day> = emptyList(),
) : FormField {
  override var enabled: Boolean = true

  val values = mutableStateListOf<Day>(*initValues.toTypedArray())

  override val isChanged: Boolean by derivedStateOf {
    values.toList().let {
      it.size != initValues.size || !it.containsAll(initValues)
    }
  }
  override val isValid: Boolean = true
  override val errors: List<@Composable (() -> String)> = emptyList()
}