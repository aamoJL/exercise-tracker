package com.aamo.exercisetracker.features.progress_tracking.records.use_cases

import com.aamo.exercisetracker.database.dao.TrackedProgressDao
import com.aamo.exercisetracker.features.progress_tracking.records.models.TrackedProgressRecordListModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun fetchTrackedProgressRecordsFlow(
  dao: TrackedProgressDao, progressId: Long
): Flow<TrackedProgressRecordListModel> {
  return dao.getProgressWithValuesFlow(progressId)
    .map { it ?: throw IllegalStateException("Failed to fetch data") }
    .map { (trackedProgress, values) ->
      TrackedProgressRecordListModel(
        progressName = trackedProgress.name,
        valueUnit = trackedProgress.unit,
        records = values.sortedByDescending { it.addedDate },
        valueType = if (trackedProgress.hasStopWatch) TrackedProgressRecordListModel.ValueType.DURATION
        else TrackedProgressRecordListModel.ValueType.COUNT
      )
    }
}