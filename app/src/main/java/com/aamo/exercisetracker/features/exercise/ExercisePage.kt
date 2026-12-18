package com.aamo.exercisetracker.features.exercise

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import com.aamo.exercisetracker.features.exercise.form.ExerciseFormScreen
import com.aamo.exercisetracker.features.exercise.form.exerciseFormScreen
import com.aamo.exercisetracker.features.exercise.view.ExerciseScreen
import com.aamo.exercisetracker.features.exercise.view.exerciseScreen
import com.aamo.exercisetracker.features.routine.view.RoutineScreen
import com.aamo.utility.extensions.onFalse

fun NavGraphBuilder.exercisePage(navController: NavController) {
  exerciseScreen(onBack = { navController.navigateUp() }, onEdit = { exerciseId, routineId ->
    navController.navigate(
      ExerciseFormScreen(exerciseId = exerciseId, routineId = routineId)
    )
  })
  exerciseFormScreen(
    onBack = { navController.navigateUp() },
    onAdd = { _ ->
      navController.popBackStack<RoutineScreen>(inclusive = false).onFalse {
        navController.navigateUp()
      }
    },
    onUpdate = { id ->
      navController.navigate(ExerciseScreen(id)) {
        popUpTo<ExerciseScreen> { inclusive = true }
        launchSingleTop = true
      }
    },
    onDeleted = {
      navController.popBackStack<ExerciseScreen>(inclusive = true).onFalse {
        navController.navigateUp()
      }
    },
  )
}