package com.aamo.exercisetracker.features.progress_tracking.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.input.insert
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.aamo.exercisetracker.R
import com.aamo.exercisetracker.database.RoutineDatabase
import com.aamo.exercisetracker.database.entities.TrackedProgress
import com.aamo.exercisetracker.features.progress_tracking.form.models.ProgressType
import com.aamo.exercisetracker.features.progress_tracking.form.use_cases.deleteTrackedProgress
import com.aamo.exercisetracker.features.progress_tracking.form.use_cases.fetchTrackedProgress
import com.aamo.exercisetracker.features.progress_tracking.form.use_cases.saveTrackedProgress
import com.aamo.exercisetracker.ui.components.BackgroundSurface
import com.aamo.exercisetracker.ui.components.HorizontalDividerLabel
import com.aamo.exercisetracker.ui.components.LoadingScreen
import com.aamo.exercisetracker.ui.components.inputs.BackNavigationIconButton
import com.aamo.exercisetracker.ui.components.inputs.HorizontalRadioButton
import com.aamo.exercisetracker.ui.components.inputs.LoadingIconButton
import com.aamo.exercisetracker.ui.components.inputs.duration_field.DurationField
import com.aamo.exercisetracker.ui.components.inputs.text_field.borderlessTextFieldColors
import com.aamo.exercisetracker.ui.components.modals.DeleteDialog
import com.aamo.exercisetracker.ui.components.modals.UnsavedDialog
import com.aamo.exercisetracker.ui.theme.ExerciseTrackerTheme
import com.aamo.exercisetracker.utility.viewmodels.ViewModelState
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.inputs.FormField
import com.aamo.utility.components.inputs.form.states.DurationFormFieldState
import com.aamo.utility.components.inputs.form.states.NumberFormFieldState
import com.aamo.utility.components.inputs.form.states.TextFormFieldState
import com.aamo.utility.components.inputs.form.transforms.hideDisabled
import com.aamo.utility.components.inputs.form.transforms.hideZero
import com.aamo.utility.components.inputs.form.validators.TextValidator
import com.aamo.utility.components.inputs.form.validators.Validator
import com.aamo.utility.extensions.EMPTY
import com.aamo.utility.extensions.ifElse
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@Serializable
data class TrackedProgressFormScreen(val progressId: Long)

class TrackedProgressFormViewModel(
  private val fetchData: suspend () -> TrackedProgress?,
  private val saveData: suspend (TrackedProgress) -> Unit,
  private val deleteData: suspend (TrackedProgress) -> Unit,
) : ViewModel() {
  class TrackedProgressForm(private val model: TrackedProgress) : Form() {
    @Field val name = TextFormFieldState(
      initValue = model.name,
      valueValidators = arrayOf(TextValidator.required()),
    )
    @Field val intervalWeeks = NumberFormFieldState(
      initValue = model.intervalWeeks,
      outputTransformation = hideZero,
    )
    @Field val unit = TextFormFieldState(
      initEnabled = !model.hasStopWatch,
      initValue = model.unit,
    )
    @Field val timerDuration: DurationFormFieldState = DurationFormFieldState(
      initEnabled = model.timerTime != null,
      initValue = (model.timerTime ?: 0L).milliseconds,
      valueValidators = arrayOf(
        Validator({ it > 0.seconds }) { stringResource(com.aamo.utility.R.string.input_error_required) },
      ),
      outputTransformation = {
        hideDisabled(timerDuration.enabled)
        if (this.length == 1) insert(0, "0")
      })
    val progressType = ViewModelState(
      when {
        model.hasStopWatch -> ProgressType.STOPWATCH
        model.timerTime != null -> ProgressType.TIMER
        else -> ProgressType.REPETITION
      }
    ).onChange {
      unit.enabled = it == ProgressType.REPETITION || it == ProgressType.TIMER
      timerDuration.enabled = it == ProgressType.TIMER
    }

    var isNew = model.id == 0L

    fun getTrackedProgress(): TrackedProgress {
      return model.copy(
        name = name.value,
        intervalWeeks = intervalWeeks.value,
        unit = if (unit.enabled) unit.value else String.EMPTY,
        hasStopWatch = progressType.value == ProgressType.STOPWATCH,
        timerTime = if (timerDuration.enabled && timerDuration.value > 0.seconds) {
          timerDuration.value.inWholeMilliseconds
        }
        else null,
      )
    }
  }

  private val _form = MutableSharedFlow<TrackedProgressForm?>().onStart {
    val data = fetchData() ?: throw Exception("Failed to fetch data")

    emit(TrackedProgressForm(model = data))
  }
  val form = _form.stateIn(
    scope = viewModelScope, started = SharingStarted.Lazily, initialValue = null
  )

  fun save() {
    val form = form.value ?: return
    if (!form.isValid) return

    viewModelScope.launch {
      form.submit {
        saveData(form.getTrackedProgress())
      }
    }
  }

  fun delete() {
    val form = form.value ?: return
    if (form.isNew) return

    viewModelScope.launch {
      runCatching { deleteData(form.getTrackedProgress()) }
    }
  }
}

fun NavGraphBuilder.trackedProgressFormScreen(
  onBack: () -> Unit,
  onSaved: (id: Long) -> Unit,
  onDeleted: () -> Unit,
) {
  composable<TrackedProgressFormScreen> { navStack ->
    val progressId = navStack.toRoute<TrackedProgressFormScreen>().progressId
    val defaultUnit = stringResource(R.string.default_repetitions_unit)
    val dao =
      RoutineDatabase.getDatabase(LocalContext.current.applicationContext).trackedProgressDao()
    val viewmodel: TrackedProgressFormViewModel = viewModel(factory = viewModelFactory {
      initializer {
        TrackedProgressFormViewModel(
          fetchData = {
            fetchTrackedProgress(dao = dao, progressId = progressId, defaultUnit = defaultUnit)
          },
          saveData = { model ->
            saveTrackedProgress(dao = dao, model = model).also {
              onSaved(it)
            }
          },
          deleteData = { model ->
            deleteTrackedProgress(dao = dao, model = model).also {
              onDeleted()
            }
          },
        )
      }
    })
    val form by viewmodel.form.collectAsStateWithLifecycle()

    LoadingScreen(model = form) {
      TrackedProgressFormScreenContent(
        form = it,
        onBack = onBack,
        onSave = { viewmodel.save() },
        onDelete = { viewmodel.delete() })
    }
  }
}

@Composable
private fun TrackedProgressFormScreenContent(
  form: TrackedProgressFormViewModel.TrackedProgressForm,
  onBack: () -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
) {
  var openDeleteDialog by remember { mutableStateOf(false) }
  var openUnsavedDialog by remember { mutableStateOf(false) }

  UnsavedDialog(
    open = openUnsavedDialog,
    onDismiss = { openUnsavedDialog = false },
    onConfirm = {
      openUnsavedDialog = false
      onBack()
    },
  )
  DeleteDialog(
    open = openDeleteDialog,
    title = stringResource(R.string.dialog_title_delete_tracked_progress),
    onDismiss = { openDeleteDialog = false },
    onConfirm = {
      openDeleteDialog = false
      onDelete()
    })

  BackHandler(enabled = form.hasChanges) {
    openUnsavedDialog = true
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = ifElse(
              condition = form.isNew,
              ifTrue = { stringResource(R.string.title_new_tracked_progress) },
              ifFalse = { stringResource(R.string.title_existing_tracked_progress) })
          )
        },
        navigationIcon = {
          BackNavigationIconButton(onBack = {
            if (form.hasChanges) openUnsavedDialog = true else onBack()
          })
        },
        actions = {
          if (!form.isNew) {
            IconButton(onClick = { openDeleteDialog = true }) {
              Icon(
                painter = painterResource(R.drawable.rounded_delete_24),
                contentDescription = stringResource(R.string.cd_delete_tracked_progress)
              )
            }
          }
          LoadingIconButton(
            onClick = onSave,
            isLoading = form.isSubmitting,
            enabled = form.isValid,
          ) {
            Icon(
              painter = painterResource(R.drawable.round_done_24),
              contentDescription = stringResource(R.string.cd_save_tracked_progress)
            )
          }
        },
      )
    },
  ) { innerPadding ->
    BackgroundSurface(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .padding(innerPadding)
          .padding(8.dp)
      ) {
        HorizontalDividerLabel(
          label = stringResource(R.string.label_progress), modifier = Modifier.padding(12.dp)
        )
        ElevatedCard(shape = MaterialTheme.shapes.small) {
          Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .padding(8.dp)
              .fillMaxWidth()
          ) {
            FormField(
              fieldState = form.name,
              label = { Text(stringResource(R.string.label_name)) },
              shape = RectangleShape,
              colors = borderlessTextFieldColors(),
              modifier = Modifier.fillMaxWidth()
            )
            FormField(
              fieldState = form.intervalWeeks,
              label = { Text(stringResource(R.string.label_weekly_interval_optional)) },
              shape = RectangleShape,
              colors = borderlessTextFieldColors(),
              suffix = { Text(stringResource(R.string.suffix_weeks)) },
              modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Column {
                Surface(
                  color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
                  shape = MaterialTheme.shapes.extraSmall,
                ) {
                  ProgressTypeRadios(
                    state = form.progressType,
                    modifier = Modifier.width(intrinsicSize = IntrinsicSize.Max),
                  )
                }
              }
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField(
                  fieldState = form.unit,
                  label = { Text(stringResource(R.string.label_progress_unit)) },
                  capitalization = KeyboardCapitalization.None,
                  shape = RectangleShape,
                  colors = borderlessTextFieldColors(),
                  modifier = Modifier.fillMaxWidth()
                )
                DurationField(
                  fieldState = form.timerDuration,
                  shape = RectangleShape,
                  colors = borderlessTextFieldColors(),
                  imeAction = ImeAction.Done,
                  modifier = Modifier.fillMaxWidth()
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun ProgressTypeRadios(
  state: ViewModelState<ProgressType>,
  modifier: Modifier = Modifier,
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = modifier.selectableGroup()) {
    HorizontalRadioButton(
      title = stringResource(R.string.label_repetitions),
      selected = state.value == ProgressType.REPETITION,
      onSelect = { state.update(ProgressType.REPETITION) },
      modifier = Modifier.fillMaxWidth()
    )
    HorizontalRadioButton(
      title = stringResource(R.string.label_timer),
      selected = state.value == ProgressType.TIMER,
      onSelect = { state.update(ProgressType.TIMER) },
      modifier = Modifier.fillMaxWidth()
    )
    HorizontalRadioButton(
      title = stringResource(R.string.label_stopwatch),
      selected = state.value == ProgressType.STOPWATCH,
      onSelect = { state.update(ProgressType.STOPWATCH) },
      modifier = Modifier.fillMaxWidth()
    )
  }
}

@Suppress("HardCodedStringLiteral")
@Preview
@Composable
private fun Preview() {
  ExerciseTrackerTheme {
    TrackedProgressFormScreenContent(
      form = TrackedProgressFormViewModel.TrackedProgressForm(
      model = TrackedProgress(
        id = 0,
        name = "Progress 1",
        intervalWeeks = 2,
        unit = "Reps",
        hasStopWatch = false,
        timerTime = null,
      ),
    ), onBack = {}, onSave = {}, onDelete = {})
  }
}