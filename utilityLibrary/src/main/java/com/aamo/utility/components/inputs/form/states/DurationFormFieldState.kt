package com.aamo.utility.components.inputs.form.states

import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.then
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import com.aamo.utility.components.inputs.form.FieldState
import com.aamo.utility.components.inputs.form.transforms.max
import com.aamo.utility.components.inputs.form.transforms.min
import com.aamo.utility.components.inputs.form.validators.Validator
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

open class DurationFormFieldState(
  initEnabled: Boolean = true,
  initValue: Duration,
  val valueValidators: Array<Validator<Duration>> = emptyArray(),
  outputTransformation: OutputTransformation? = null,
) : FieldState<Duration>(initEnabled = initEnabled) {
  override var enabled: Boolean = super.enabled
    get() = hoursState.enabled
    set(value) {
      hoursState.enabled = value
      minutesState.enabled = value
      secondsState.enabled = value
      field = value
    }

  val hoursState: NumberFormFieldState = NumberFormFieldState(
    initEnabled = initEnabled,
    initValue = initValue.inWholeHours.toInt(),
    outputTransformation = outputTransformation,
  )
  val minutesState: NumberFormFieldState = NumberFormFieldState(
    initEnabled = initEnabled,
    initValue = (initValue.inWholeMinutes % 60).toInt(),
    inputTransformation = min(0).then(max(59)),
    outputTransformation = outputTransformation,
  )
  val secondsState: NumberFormFieldState = NumberFormFieldState(
    initEnabled = initEnabled,
    initValue = (initValue.inWholeSeconds % 60).toInt(),
    inputTransformation = min(0).then(max(59)),
    outputTransformation = outputTransformation,
  )

  fun update(value: Duration) {
    if (this.value == value) return

    hoursState.state.edit { replace(0, length, value.inWholeHours.toInt().toString()) }
    minutesState.state.edit { replace(0, length, (value.inWholeMinutes % 60).toInt().toString()) }
    secondsState.state.edit { replace(0, length, (value.inWholeSeconds % 60).toInt().toString()) }
  }

  override val value: Duration by derivedStateOf {
    hoursState.value.hours + minutesState.value.minutes + secondsState.value.seconds
  }

  override val isChanged by derivedStateOf { value != initValue || enabled != initEnabled }
  override val isValid by derivedStateOf { valueValidators.all { it.validate(value) } }
  override val errors: List<@Composable (() -> String)> by derivedStateOf {
    valueValidators.filter { !it.validate(value) }.map { it.error }
  }
}