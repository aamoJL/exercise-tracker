package com.aamo.exercisetracker.features.exercise.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.aamo.exercisetracker.database.entities.Exercise
import com.aamo.exercisetracker.database.entities.ExerciseSet
import com.aamo.exercisetracker.database.entities.ExerciseWithSets
import com.aamo.exercisetracker.features.exercise.form.components.ExerciseSetSwipeToDismissBox
import com.aamo.exercisetracker.features.exercise.form.models.ExerciseSetFormFieldStateList
import com.aamo.exercisetracker.features.exercise.form.use_cases.deleteExercise
import com.aamo.exercisetracker.features.exercise.form.use_cases.fetchExercise
import com.aamo.exercisetracker.features.exercise.form.use_cases.saveExercise
import com.aamo.exercisetracker.ui.components.BackgroundSurface
import com.aamo.exercisetracker.ui.components.FormList
import com.aamo.exercisetracker.ui.components.HorizontalDividerLabel
import com.aamo.exercisetracker.ui.components.LoadingScreen
import com.aamo.exercisetracker.ui.components.inputs.BackNavigationIconButton
import com.aamo.exercisetracker.ui.components.inputs.LabelledCheckBox
import com.aamo.exercisetracker.ui.components.inputs.LoadingIconButton
import com.aamo.exercisetracker.ui.components.inputs.text_field.borderlessTextFieldColors
import com.aamo.exercisetracker.ui.components.modals.DeleteDialog
import com.aamo.exercisetracker.ui.components.modals.UnsavedDialog
import com.aamo.exercisetracker.ui.theme.ExerciseTrackerTheme
import com.aamo.exercisetracker.utility.viewmodels.ViewModelState
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.inputs.FormField
import com.aamo.utility.components.inputs.form.states.DurationFormFieldState
import com.aamo.utility.components.inputs.form.states.TextFormFieldState
import com.aamo.utility.components.inputs.form.transforms.hideZero
import com.aamo.utility.components.inputs.form.validators.IntValidator
import com.aamo.utility.components.inputs.form.validators.TextValidator
import com.aamo.utility.components.inputs.form.validators.Validator
import com.aamo.utility.extensions.EMPTY
import com.aamo.utility.extensions.ifElse
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@Serializable
data class ExerciseFormScreen(val exerciseId: Long, val routineId: Long)

class ExerciseFormViewModel(
  private val fetchData: suspend () -> ExerciseWithSets?,
  private val saveData: suspend (ExerciseWithSets) -> Unit,
  private val deleteData: suspend (Exercise) -> Unit,
) : ViewModel() {
  class ExerciseForm(
    private val exercise: Exercise,
    sets: List<ExerciseSet>,
  ) : Form() {
    @Field val name = TextFormFieldState(
      initValue = exercise.name,
      valueValidators = arrayOf(TextValidator.required()),
    )
    @Field val restDuration = DurationFormFieldState(
      initEnabled = exercise.restDuration > 0.seconds,
      initValue = exercise.restDuration,
      valueValidators = arrayOf(
        Validator({ it > 0.seconds }) { stringResource(com.aamo.utility.R.string.input_error_required) },
      ),
      outputTransformation = hideZero,
    )
    @Field val unit = TextFormFieldState(
      initEnabled = sets.firstOrNull()?.valueType != ExerciseSet.ValueType.COUNTDOWN,
      initValue = sets.firstOrNull()?.unit ?: String.EMPTY,
      valueValidators = arrayOf(TextValidator.required())
    )
    @Field val sets = ExerciseSetFormFieldStateList(
      initValues = sets.map { it.value },
      valueValidators = arrayOf(IntValidator.required()),
    )
    var timerToggle: ViewModelState<Boolean> = ViewModelState(!unit.enabled).onChange {
      unit.enabled = !it
      if (it) {
        _previousUnit = unit.value
        unit.update(String.EMPTY)
      }
      else unit.update(_previousUnit)
    }
    var restToggle: ViewModelState<Boolean> = ViewModelState(restDuration.enabled).onChange {
      restDuration.enabled = it
      if (it) restDuration.update(_previousRestDuration)
      else {
        _previousRestDuration = restDuration.value
        restDuration.update(0.seconds)
      }
    }

    val isNew = exercise.id == 0L

    private var _previousRestDuration = this.restDuration.value
    private var _previousUnit = this.unit.value

    fun getExercise(): Exercise {
      return exercise.copy(
        name = name.value,
        restDuration = restDuration.value,
      )
    }

    fun getSets(): List<ExerciseSet> {
      return sets.fields.map { field ->
        ExerciseSet(
          exerciseId = exercise.id,
          value = field.value,
          unit = unit.value,
          valueType = if (timerToggle.value) ExerciseSet.ValueType.COUNTDOWN else ExerciseSet.ValueType.REPETITION
        )
      }
    }
  }

  private var model: Exercise? = null

  private val _form = MutableSharedFlow<ExerciseForm?>().onStart {
    val (exercise, sets) = fetchData() ?: throw IllegalStateException("Failed to fetch data")
    model = exercise

    emit(ExerciseForm(exercise, sets))
  }.catch { }
  val form = _form.stateIn(
    scope = viewModelScope, started = SharingStarted.Lazily, initialValue = null
  )

  fun save() {
    val form = form.value ?: return
    if (!form.isValid) return

    viewModelScope.launch {
      form.submit {
        saveData(
          form.let {
            ExerciseWithSets(
              exercise = checkNotNull(it.getExercise()),
              sets = it.getSets(),
            )
          })
      }
    }
  }

  /**
   * Deletes the exercise from the database
   */
  fun delete() {
    val form = form.value ?: return
    if (form.isNew) return

    viewModelScope.launch {
      runCatching { deleteData(checkNotNull(model)) }
    }
  }
}

fun NavGraphBuilder.exerciseFormScreen(
  onBack: () -> Unit,
  onUpdate: (id: Long) -> Unit,
  onAdd: (id: Long) -> Unit,
  onDeleted: () -> Unit,
) {
  composable<ExerciseFormScreen> { navStack ->
    val (exerciseId, routineId) = navStack.toRoute<ExerciseFormScreen>()
    val dao = RoutineDatabase.getDatabase(LocalContext.current.applicationContext).routineDao()
    val defaultUnit = stringResource(R.string.default_repetitions_unit)
    val viewmodel: ExerciseFormViewModel = viewModel(factory = viewModelFactory {
      initializer {
        ExerciseFormViewModel(
          fetchData = {
            fetchExercise(
              dao = dao,
              exerciseId = exerciseId,
              routineId = routineId,
              defaultUnit = defaultUnit,
            )
          },
          saveData = { model ->
            saveExercise(dao = dao, model = model).also {
              if (model.exercise.id == 0L) onAdd(it) else onUpdate(it)
            }
          },
          deleteData = { model ->
            deleteExercise(dao = dao, model = model).also {
              onDeleted()
            }
          },
        )
      }
    })
    val form by viewmodel.form.collectAsStateWithLifecycle()

    LoadingScreen(model = form) {
      ExerciseFormScreenContent(
        form = it,
        onBack = onBack,
        onSave = { viewmodel.save() },
        onDelete = { viewmodel.delete() })
    }
  }
}

@Composable
private fun ExerciseFormScreenContent(
  form: ExerciseFormViewModel.ExerciseForm,
  onBack: () -> Unit,
  onSave: () -> Unit,
  onDelete: () -> Unit,
) {
  var openDeleteDialog by remember { mutableStateOf(false) }
  var openUnsavedDialog by remember { mutableStateOf(false) }

  UnsavedDialog(
    open = openUnsavedDialog, onDismiss = { openUnsavedDialog = false },
    onConfirm = {
      openUnsavedDialog = false
      onBack()
    },
  )
  DeleteDialog(
    open = openDeleteDialog,
    title = stringResource(R.string.dialog_title_delete_exercise),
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
              ifTrue = { stringResource(R.string.title_new_exercise) },
              ifFalse = { stringResource(R.string.title_existing_exercise) })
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
                contentDescription = stringResource(R.string.cd_delete_exercise)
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
              contentDescription = stringResource(R.string.cd_save_exercise)
            )
          }
        },
      )
    },
  ) { innerPadding ->
    BackgroundSurface(modifier = Modifier.fillMaxSize()) {
      Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
          .padding(innerPadding)
          .padding(8.dp)
      ) {
        ExerciseInfo(form = form)
        FormList(
          title = stringResource(R.string.title_sets),
          actions = {
            OutlinedIconButton(onClick = { form.sets.apply { fields.add(createField(0)) } }) {
              Icon(
                painter = painterResource(R.drawable.rounded_add_24),
                contentDescription = stringResource(R.string.cd_add_new_item),
              )
            }
          },
          modifier = Modifier.fillMaxWidth(),
        ) {
          LazyColumn {
            itemsIndexed(
              items = form.sets.fields,
              key = { _, set -> set.hashCode() },
            ) { i, set ->
              Column(modifier = Modifier.animateItem()) {
                ExerciseSetSwipeToDismissBox(
                  value = set.value,
                  isDuration = form.timerToggle.value,
                  suffix = form.unit.value,
                  imeAction = ifElse(
                    condition = i < form.sets.fields.size - 1,
                    ifTrue = { ImeAction.Next },
                    ifFalse = { ImeAction.Done }),
                  onChange = { set.value = it },
                  onRemove = { form.sets.fields.remove(set) },
                )
                if (i != form.sets.fields.size - 1) {
                  HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerHighest)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ExerciseInfo(
  form: ExerciseFormViewModel.ExerciseForm,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier) {
    HorizontalDividerLabel(
      label = stringResource(R.string.label_exercise),
      modifier = Modifier.padding(12.dp),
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
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          LabelledCheckBox(
            checked = form.timerToggle.value,
            onCheckedChange = { form.timerToggle.update(it) },
            label = { Text(stringResource(R.string.label_timer)) },
          )
          FormField(
            fieldState = form.unit,
            label = { Text(stringResource(R.string.label_set_unit)) },
            shape = RectangleShape,
            colors = borderlessTextFieldColors(),
            capitalization = KeyboardCapitalization.None,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
          shape = MaterialTheme.shapes.extraSmall,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            LabelledCheckBox(
              checked = form.restToggle.value,
              onCheckedChange = { form.restToggle.update(it) },
              label = { Text(stringResource(R.string.label_rest_duration)) },
              modifier = Modifier
            )
            DurationField(
              fieldState = form.restDuration,
              modifier = Modifier.padding(4.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun DurationField(
  fieldState: DurationFormFieldState,
  modifier: Modifier = Modifier,
) {
  var showError by rememberSaveable { mutableStateOf(false) }
  var hadFocus = rememberSaveable { false }

  val isError = remember(showError, fieldState.enabled, fieldState.isValid) {
    showError && fieldState.enabled && !fieldState.isValid
  }

  LaunchedEffect(Unit) {
    snapshotFlow { fieldState.isValid }.collectLatest {
      showError = false
    }
  }

  Column(
    modifier = modifier.onFocusChanged {
      if (hadFocus && !it.hasFocus) showError = !fieldState.isValid
      hadFocus = it.hasFocus
    },
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = modifier,
    ) {
      FormField(
        fieldState = fieldState.minutesState,
        label = {
          Text(
            text = stringResource(R.string.label_minutes),
            overflow = TextOverflow.Ellipsis,
            softWrap = false
          )
        },
        isError = isError,
        errorText = null,
        shape = RectangleShape,
        colors = borderlessTextFieldColors(),
        modifier = Modifier.weight(1f),
      )
      Text(
        text = ":",
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        modifier = Modifier.padding(horizontal = 6.dp),
      )
      FormField(
        fieldState = fieldState.secondsState,
        label = {
          Text(
            text = stringResource(R.string.label_seconds),
            overflow = TextOverflow.Ellipsis,
            softWrap = false
          )
        },
        isError = isError,
        errorText = null,
        shape = RectangleShape,
        colors = borderlessTextFieldColors(),
        modifier = Modifier.weight(1f),
      )
    }
    if (isError && fieldState.errors.isNotEmpty()) {
      Row(modifier = Modifier.padding(bottom = 4.dp)) {
        fieldState.errors.forEach { error ->
          Text(
            text = error.invoke(),
            style = MaterialTheme.typography.bodySmall,
            color = borderlessTextFieldColors().errorSupportingTextColor,
            modifier = Modifier.padding(horizontal = 20.dp)
          )
        }
      }
    }
  }
}

@Suppress("HardCodedStringLiteral")
@PreviewLightDark
@Composable
private fun PreviewRepetitions() {
  ExerciseTrackerTheme {
    ExerciseFormScreenContent(
      form = ExerciseFormViewModel.ExerciseForm(
        exercise = Exercise(
          routineId = 0,
          name = "Exercise 1",
          restDuration = 0.minutes,
        ),
        sets = listOf(
          ExerciseSet(
            exerciseId = 0, unit = "Reps", value = 1, valueType = ExerciseSet.ValueType.REPETITION
          )
        ),
      ),
      onBack = {}, onSave = {}, onDelete = {},
    )
  }
}

@Suppress("HardCodedStringLiteral")
@PreviewLightDark
@Composable
private fun PreviewTimer() {
  ExerciseTrackerTheme {
    ExerciseFormScreenContent(
      form = ExerciseFormViewModel.ExerciseForm(
        exercise = Exercise(
          routineId = 0,
          name = "Exercise 1",
          restDuration = 3.minutes,
        ),
        sets = listOf(
          ExerciseSet(
            exerciseId = 0,
            unit = String.EMPTY,
            value = 30.seconds.inWholeMilliseconds.toInt(),
            valueType = ExerciseSet.ValueType.COUNTDOWN,
          )
        ),
      ),
      onBack = {}, onSave = {}, onDelete = {},
    )
  }
}