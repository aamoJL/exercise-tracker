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

// region Entities
@Entity(tableName = "tracked_progress")
data class TrackedProgress(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  @ColumnInfo(name = "name") val name: String = String.EMPTY,
  @ColumnInfo(name = "interval_weeks") val intervalWeeks: Int = 0,
  @ColumnInfo(name = "unit") val unit: String = String.EMPTY,
  @ColumnInfo(name = "has_stopwatch") val hasStopWatch: Boolean = false,
  @ColumnInfo(name = "timer_time") val timerTime: Long? = null
)

@Entity(
  tableName = "tracked_progress_value", foreignKeys = [ForeignKey(
    entity = TrackedProgress::class,
    parentColumns = ["id"],
    childColumns = ["tracked_progress_id"],
    onDelete = ForeignKey.CASCADE
  )], indices = [Index(value = ["tracked_progress_id"], unique = false)]
)
data class TrackedProgressValue(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  @ColumnInfo(name = "tracked_progress_id") val progressId: Long,
  @ColumnInfo(name = "value") val value: Int = 0,
  @ColumnInfo(name = "added_date") val addedDate: Date,
)
// endregion

data class TrackedProgressWithValues(
  @Embedded val trackedProgress: TrackedProgress,
  @Relation(parentColumns = ["id"], entityColumns = ["tracked_progress_id"])
  val values: List<TrackedProgressValue>
)