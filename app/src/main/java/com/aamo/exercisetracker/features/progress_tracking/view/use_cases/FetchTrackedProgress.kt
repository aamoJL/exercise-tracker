package com.aamo.exercisetracker.features.progress_tracking.view.use_cases

import com.aamo.exercisetracker.database.dao.TrackedProgressDao
import com.aamo.exercisetracker.features.progress_tracking.view.models.ProgressTrackingTrackedProgressModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Duration.Companion.milliseconds

fun fetchTrackedProgressFlow(
  dao: TrackedProgressDao, progressId: Long
): Flow<ProgressTrackingTrackedProgressModel> {
  return (dao.getProgressWithValuesFlow(progressId)).map {
    it ?: throw IllegalStateException("Failed to fetch data")
  }.map { (trackedProgress, values) ->
    ProgressTrackingTrackedProgressModel(
      id = trackedProgress.id,
      name = trackedProgress.name,
      values = values.sortedBy { it.addedDate }.map { it.value },
      recordUnit = trackedProgress.unit,
      progressType = if (trackedProgress.hasStopWatch) ProgressTrackingTrackedProgressModel.ProgressType.STOPWATCH
      else if (trackedProgress.timerTime?.let { it > 0 } == true) ProgressTrackingTrackedProgressModel.ProgressType.COUNTDOWN
      else ProgressTrackingTrackedProgressModel.ProgressType.REPETITION,
      countdownTime = trackedProgress.timerTime?.milliseconds)
  }
}