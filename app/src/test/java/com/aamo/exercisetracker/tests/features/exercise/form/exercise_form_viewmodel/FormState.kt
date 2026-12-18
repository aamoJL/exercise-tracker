package com.aamo.exercisetracker.tests.features.exercise.form.exercise_form_viewmodel

import com.aamo.exercisetracker.database.entities.Exercise
import com.aamo.exercisetracker.database.entities.ExerciseSet
import com.aamo.exercisetracker.features.exercise.form.ExerciseFormViewModel
import com.aamo.utility.extensions.EMPTY
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.minutes

@Suppress("HardCodedStringLiteral")
class Form {
  @Test
  fun canSave() {
    val exercise = Exercise(
      routineId = 0,
      name = "Exercise 1",
      restDuration = 3.minutes,
    )
    val set = ExerciseSet(
      exerciseId = 0,
      unit = "Unit",
      value = 1,
      valueType = ExerciseSet.ValueType.REPETITION,
    )

    listOf(
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set)),
      ExerciseFormViewModel.ExerciseForm(exercise.copy(restDuration = 0.minutes), listOf(set)),
      ExerciseFormViewModel.ExerciseForm(
        exercise, listOf(set.copy(unit = String.EMPTY, valueType = ExerciseSet.ValueType.COUNTDOWN))
      ),
      ExerciseFormViewModel.ExerciseForm(
        exercise, listOf(set.copy(valueType = ExerciseSet.ValueType.COUNTDOWN))
      ),
    ).forEach {
      assertTrue(it.isValid)
    }

    listOf(
      ExerciseFormViewModel.ExerciseForm(exercise.copy(name = String.EMPTY), listOf(set)),
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set.copy(unit = String.EMPTY))),
      ExerciseFormViewModel.ExerciseForm(exercise, listOf()),
      ExerciseFormViewModel.ExerciseForm(exercise.copy(restDuration = 0.minutes), listOf(set))
        .apply { restToggle.update(true) },
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set)).apply { isSubmitting = true },
    ).forEachIndexed { i, form ->
      assertFalse(i.toString(), form.isValid)
    }
  }

  @Test
  fun unsavedChanges() {
    val exercise = Exercise(
      routineId = 0,
      name = "Exercise 1",
      restDuration = 3.minutes,
    )
    val set = ExerciseSet(
      exerciseId = 0,
      unit = "Unit",
      value = 1,
      valueType = ExerciseSet.ValueType.REPETITION,
    )

    assertFalse(ExerciseFormViewModel.ExerciseForm(exercise, listOf(set)).hasChanges)

    listOf(
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set)).apply { name.update("Update") },
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set))
        .apply { restDuration.update(0.minutes) },
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set)).apply { unit.update("Update") },
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set))
        .apply { sets.fields.add(sets.createField(0)) },
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set))
        .apply { sets.fields.first().value = 10 },
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set)).apply { timerToggle.update(true) },
      ExerciseFormViewModel.ExerciseForm(exercise, listOf(set)).apply { restToggle.update(false) },
    ).forEachIndexed { index, form ->
      assertTrue(index.toString(), form.hasChanges)
    }
  }
}