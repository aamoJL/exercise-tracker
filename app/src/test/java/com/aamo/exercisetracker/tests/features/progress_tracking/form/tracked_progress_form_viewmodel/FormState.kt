package com.aamo.exercisetracker.tests.features.progress_tracking.form.tracked_progress_form_viewmodel

import com.aamo.exercisetracker.database.entities.TrackedProgress
import com.aamo.exercisetracker.features.progress_tracking.form.TrackedProgressFormViewModel
import com.aamo.exercisetracker.features.progress_tracking.form.models.ProgressType
import com.aamo.utility.extensions.EMPTY
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Suppress("HardCodedStringLiteral")
class FormState {
  @Test
  fun canSave() {
    val model = TrackedProgress(
      id = 0,
      name = "Progress 1",
      intervalWeeks = 1,
      unit = "Unit",
      hasStopWatch = false,
      timerTime = 4.minutes.inWholeMilliseconds
    )

    assertTrue(TrackedProgressFormViewModel.TrackedProgressForm(model).isValid)
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model.copy(intervalWeeks = 0)).isValid
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model.copy(unit = String.EMPTY)).isValid
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model.copy(timerTime = null)).isValid
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(
        model.copy(hasStopWatch = true, timerTime = null)
      ).isValid
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(
        model.copy(timerTime = 1.minutes.inWholeMilliseconds)
      ).isValid
    )

    assertFalse(
      TrackedProgressFormViewModel.TrackedProgressForm(model.copy(name = String.EMPTY)).isValid
    )
    assertFalse(
      TrackedProgressFormViewModel.TrackedProgressForm(
        model.copy(timerTime = 0.seconds.inWholeMilliseconds)
      ).isValid
    )
    assertFalse(
      TrackedProgressFormViewModel.TrackedProgressForm(model).apply { isSubmitting = true }.isValid
    )
  }

  @Test
  fun unsavedChanges() {
    val model = TrackedProgress(
      id = 0,
      name = "Progress 1",
      intervalWeeks = 1,
      unit = "Unit",
      hasStopWatch = false,
      timerTime = 4.minutes.inWholeMilliseconds
    )

    assertFalse(TrackedProgressFormViewModel.TrackedProgressForm(model).hasChanges)

    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model).apply {
        name.update("New name")
      }.hasChanges
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model).apply {
        intervalWeeks.update(2)
      }.hasChanges
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model).apply {
        progressType.update(ProgressType.STOPWATCH)
      }.hasChanges
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model).apply {
        unit.update("New unit")
      }.hasChanges
    )
    assertTrue(
      TrackedProgressFormViewModel.TrackedProgressForm(model).apply {
        timerDuration.update(2.minutes)
      }.hasChanges
    )
  }

  @Test
  fun `progress type change disables timerDuration if type is not timer`() {
    val model = TrackedProgress(
      id = 0,
      name = "Progress 1",
      intervalWeeks = 1,
      unit = "Unit",
      hasStopWatch = false,
      timerTime = 4.minutes.inWholeMilliseconds
    )

    val form = TrackedProgressFormViewModel.TrackedProgressForm(model = model)

    assertTrue(form.timerDuration.enabled)
    assertEquals(ProgressType.TIMER, form.progressType.value)

    form.progressType.update(ProgressType.REPETITION)
    assertFalse(form.timerDuration.enabled)
    assertNotEquals(ProgressType.TIMER, form.progressType.value)
  }
}