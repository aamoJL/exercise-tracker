package com.aamo.exercisetracker.database.converters

import androidx.room3.ColumnTypeConverter
import java.util.Date

class DateConverter {
  @ColumnTypeConverter
  fun fromTimestamp(millis: Long?): Date? {
    return millis?.let { Date(it) }
  }

  /**
   * @return timestamp in milliseconds
   */
  @ColumnTypeConverter
  fun dateToTimestamp(date: Date?): Long? {
    return date?.time
  }
}