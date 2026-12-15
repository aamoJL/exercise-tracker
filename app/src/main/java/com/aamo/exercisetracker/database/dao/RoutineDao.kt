@file:Suppress("HardCodedStringLiteral")

package com.aamo.exercisetracker.database.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.RoomWarnings
import androidx.room3.Transaction
import androidx.room3.Upsert
import com.aamo.exercisetracker.database.entities.Exercise
import com.aamo.exercisetracker.database.entities.ExerciseProgress
import com.aamo.exercisetracker.database.entities.ExerciseSet
import com.aamo.exercisetracker.database.entities.ExerciseWithProgress
import com.aamo.exercisetracker.database.entities.ExerciseWithSets
import com.aamo.exercisetracker.database.entities.Routine
import com.aamo.exercisetracker.database.entities.RoutineSchedule
import com.aamo.exercisetracker.database.entities.RoutineWithExerciseProgresses
import com.aamo.exercisetracker.database.entities.RoutineWithSchedule
import com.aamo.exercisetracker.utility.extensions.general.letIf
import com.aamo.exercisetracker.utility.extensions.general.onNull
import kotlinx.coroutines.flow.Flow

data class RoutineScheduleIds(val routineId: Long, val scheduleId: Long?)

@Dao
interface RoutineDao {
  // region GET
  @Query("SELECT * FROM routine_schedule WHERE routine_id = :routineId")
  suspend fun getScheduleByRoutineId(routineId: Long): RoutineSchedule?

  @Query("SELECT * FROM exercise_set WHERE exercise_id = :exerciseId")
  suspend fun getExerciseSets(exerciseId: Long): List<ExerciseSet>

  @Transaction
  @Query("SELECT * FROM exercise WHERE id = :exerciseId")
  suspend fun getExerciseWithSets(exerciseId: Long): ExerciseWithSets?

  @Query("SELECT * FROM exercise_progress WHERE exercise_id = :exerciseId")
  suspend fun getExerciseProgressByExerciseId(exerciseId: Long): ExerciseProgress?

  @Transaction
  @Query("SELECT * FROM routine WHERE id = :routineId")
  suspend fun getRoutineWithSchedule(routineId: Long): RoutineWithSchedule?

  @Transaction
  @Query("SELECT * FROM routine")
  fun getRoutinesWithScheduleFlow(): Flow<List<RoutineWithSchedule>>

  @Transaction
  @Query("SELECT * FROM routine WHERE id = :routineId")
  fun getRoutineWithProgressesFlow(routineId: Long): Flow<RoutineWithExerciseProgresses?>

  @SuppressWarnings(RoomWarnings.QUERY_MISMATCH)
  @Transaction
  @Query(
    """
    SELECT routine.*, exercise.*, progress.*
    FROM routine 
    JOIN routine_schedule AS schedule ON schedule.routine_id = routine.id 
    JOIN exercise ON exercise.routine_id = routine.id
    LEFT OUTER JOIN exercise_progress AS progress ON progress.exercise_id = exercise.id
  """
  )
  fun getRoutineSchedulesWithProgressesFlow(): Flow<Map<RoutineWithSchedule, List<ExerciseWithProgress>>>
  // endregion

  // region UPSERT
  @Upsert
  suspend fun upsert(routine: Routine): Long

  @Upsert
  suspend fun upsert(schedule: RoutineSchedule): Long

  @Upsert
  suspend fun upsert(exercise: Exercise): Long

  @Upsert
  suspend fun upsert(vararg exerciseSet: ExerciseSet)

  @Upsert
  suspend fun upsert(exerciseProgress: ExerciseProgress): Long

  /**
   * @return exerciseId
   */
  @Transaction
  suspend fun upsert(exercise: Exercise, sets: List<ExerciseSet>): Long {
    // Upsert exercise
    val exerciseId = upsert(exercise).letIf({ it == -1L }) { exercise.id }

    // Delete old sets
    delete(*getExerciseSets(exerciseId).toTypedArray())

    // Upsert new sets
    upsert(*sets.map { it.copy(exerciseId = exerciseId) }.toTypedArray())

    return exerciseId
  }

  /**
   * Inserts or updates routine and it's schedule.
   * If the new schedule is null, the old schedule will be deleted
   *
   * @return routine ID and schedule ID as a pair
   */
  @Transaction
  suspend fun upsert(routine: Routine, schedule: RoutineSchedule?): RoutineScheduleIds {
    val updatedRoutine =
      upsert(routine).let { id -> routine.letIf(id != -1L) { routine.copy(id = id) } }

    val schedule = schedule.let { new ->
      this.getScheduleByRoutineId(routineId = updatedRoutine.id)?.let { old ->
        // update old schedule
        new?.copy(id = old.id).onNull {
          // Delete old schedule if the routine does not have new schedule
          this.delete(old)
        }
      } ?: new
    }?.let { s ->
      // Save schedule
      upsert(s.copy(routineId = updatedRoutine.id)).let { id ->
        s.letIf(id != -1L) { s.copy(id = id) }
      }
    }

    return RoutineScheduleIds(updatedRoutine.id, schedule?.id)
  }
  // endregion

  // region DELETE
  @Delete
  suspend fun delete(vararg routine: Routine): Int

  @Delete
  suspend fun delete(routineSchedule: RoutineSchedule)

  @Delete
  suspend fun delete(exercise: Exercise): Int

  @Delete
  suspend fun delete(vararg exerciseSet: ExerciseSet)
  // endregion
}