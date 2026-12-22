package com.aamo.exercisetracker.tests.features.routine.form.routine_form_viewmodel

import com.aamo.exercisetracker.database.entities.Routine
import com.aamo.exercisetracker.database.entities.RoutineSchedule
import com.aamo.exercisetracker.features.routine.form.RoutineFormViewModel
import com.aamo.exercisetracker.utility.extensions.date.Day
import com.aamo.utility.extensions.EMPTY
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

@Suppress("HardCodedStringLiteral")
class FormState {
  @Test
  fun canSave() {
    val routine = Routine(name = "Routine 1")
    val schedule = RoutineSchedule(routineId = 0, sunday = true)

    assertTrue(RoutineFormViewModel.RoutineForm(routine, schedule).isValid)
    assertTrue(RoutineFormViewModel.RoutineForm(routine, schedule.copy(sunday = false)).isValid)

    assertFalse(
      RoutineFormViewModel.RoutineForm(
        routine.copy(name = String.EMPTY), schedule
      ).isValid
    )
    assertFalse(
      RoutineFormViewModel.RoutineForm(routine, schedule).apply { isSubmitting = true }.isValid
    )
  }

  @Test
  fun unsavedChanges() {
    val routine = Routine(name = "Routine 1")
    val schedule = RoutineSchedule(routineId = 0, sunday = true)

    assertFalse(RoutineFormViewModel.RoutineForm(routine, schedule).hasChanges)

    assertTrue(
      RoutineFormViewModel.RoutineForm(routine, schedule)
        .apply { name.update("New name") }.hasChanges
    )
    assertTrue(
      RoutineFormViewModel.RoutineForm(routine, schedule)
        .apply { days.values.add(Day.MONDAY) }.hasChanges
    )
  }
}