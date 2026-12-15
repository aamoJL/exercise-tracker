package com.aamo.exercisetracker.database.converters

import androidx.room3.ColumnTypeConverter
import com.aamo.exercisetracker.database.entities.ExerciseSet

class ExerciseSetValueTypeConverter {
  @ColumnTypeConverter
  fun to(typeId: Int?): ExerciseSet.ValueType {
    return ExerciseSet.ValueType.entries.firstOrNull { it.id == typeId }
      ?: ExerciseSet.ValueType.REPETITION
  }

  @ColumnTypeConverter
  fun from(type: ExerciseSet.ValueType?): Int {
    return type?.id ?: 0
  }
}