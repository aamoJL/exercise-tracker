@file:Suppress("HardCodedStringLiteral")

package com.aamo.exercisetracker.database.entities

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import androidx.room3.Relation
import com.aamo.exercisetracker.utility.extensions.general.EMPTY
import java.util.Date
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

// region Entities
@Entity(
  tableName = "exercise", foreignKeys = [ForeignKey(
    entity = Routine::class,
    parentColumns = ["id"],
    childColumns = ["routine_id"],
    onDelete = ForeignKey.CASCADE
  )], indices = [Index(value = ["routine_id"], unique = false)]
)
data class Exercise(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  @ColumnInfo(name = "routine_id") val routineId: Long,
  @ColumnInfo(name = "name") val name: String = String.EMPTY,
  @ColumnInfo(name = "rest_duration") val restDuration: Duration = 0.minutes,
)

@Entity(
  tableName = "exercise_set", foreignKeys = [ForeignKey(
    entity = Exercise::class,
    parentColumns = ["id"],
    childColumns = ["exercise_id"],
    onDelete = ForeignKey.CASCADE
  )], indices = [Index(value = ["exercise_id"], unique = false)]
)
data class ExerciseSet(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  @ColumnInfo(name = "exercise_id") val exerciseId: Long,
  @ColumnInfo(name = "value") val value: Int = 0,
  @ColumnInfo(name = "unit") val unit: String = String.EMPTY,
  @ColumnInfo(name = "value_type", defaultValue = "0")
  val valueType: ValueType = ValueType.REPETITION,
) {
  enum class ValueType(val id: Int) {
    REPETITION(id = 0),
    COUNTDOWN(id = 1)
  }
}

@Entity(
  tableName = "exercise_progress", foreignKeys = [ForeignKey(
    entity = Exercise::class,
    parentColumns = ["id"],
    childColumns = ["exercise_id"],
    onDelete = ForeignKey.CASCADE
  )], indices = [Index(value = ["exercise_id"], unique = false)]
)
data class ExerciseProgress(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  @ColumnInfo(name = "exercise_id") val exerciseId: Long,
  @ColumnInfo(name = "finished_date") val finishedDate: Date = Date(),
)
// endregion

data class ExerciseWithSets(
  @Embedded val exercise: Exercise,
  @Relation(parentColumns = ["id"], entityColumns = ["exercise_id"]) val sets: List<ExerciseSet>,
)

data class ExerciseWithProgress(
  @Embedded val exercise: Exercise,
  @Relation(parentColumns = ["id"], entityColumns = ["exercise_id"])
  val progress: ExerciseProgress?,
)