package com.aamo.exercisetracker.features.routine.form

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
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
import com.aamo.exercisetracker.database.entities.Routine
import com.aamo.exercisetracker.database.entities.RoutineSchedule
import com.aamo.exercisetracker.database.entities.RoutineWithSchedule
import com.aamo.exercisetracker.features.routine.form.components.ScheduleInput
import com.aamo.exercisetracker.features.routine.form.models.RoutineScheduleFieldState
import com.aamo.exercisetracker.features.routine.form.use_cases.deleteRoutine
import com.aamo.exercisetracker.features.routine.form.use_cases.fetchRoutineWithSchedule
import com.aamo.exercisetracker.features.routine.form.use_cases.saveRoutine
import com.aamo.exercisetracker.ui.components.HorizontalDividerLabel
import com.aamo.exercisetracker.ui.components.LoadingScreen
import com.aamo.exercisetracker.ui.components.inputs.BackNavigationIconButton
import com.aamo.exercisetracker.ui.components.inputs.LoadingIconButton
import com.aamo.exercisetracker.ui.components.inputs.text_field.borderlessTextFieldColors
import com.aamo.exercisetracker.ui.components.modals.DeleteDialog
import com.aamo.exercisetracker.ui.components.modals.UnsavedDialog
import com.aamo.exercisetracker.ui.theme.ExerciseTrackerTheme
import com.aamo.exercisetracker.utility.extensions.date.Day
import com.aamo.utility.components.inputs.form.Field
import com.aamo.utility.components.inputs.form.Form
import com.aamo.utility.components.inputs.form.inputs.FormField
import com.aamo.utility.components.inputs.form.states.TextFormFieldState
import com.aamo.utility.components.inputs.form.validators.TextValidator
import com.aamo.utility.extensions.ifElse
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class RoutineFormScreen(val id: Long)

class RoutineFormViewModel(
  private val fetchData: suspend () -> RoutineWithSchedule?,
  private val saveData: suspend (RoutineWithSchedule) -> Unit,
  private val deleteData: suspend (Routine) -> Unit
) : ViewModel() {
  class RoutineForm(
    private val routine: Routine,
    private val schedule: RoutineSchedule?,
  ) : Form() {
    @Field val name = TextFormFieldState(
      initValue = routine.name,
      valueValidators = arrayOf(TextValidator.required()),
    )
    @Field val days = RoutineScheduleFieldState(
      initValues = schedule?.asListOfDays() ?: emptyList(),
    )

    val isNew = routine.id == 0L

    fun getRoutine(): Routine {
      return routine.copy(
        name = name.value,
      )
    }

    fun getSchedule(): RoutineSchedule {
      return (schedule ?: RoutineSchedule(routineId = routine.id)).copy(
        sunday = days.values.contains(Day.SUNDAY),
        monday = days.values.contains(Day.MONDAY),
        tuesday = days.values.contains(Day.TUESDAY),
        wednesday = days.values.contains(Day.WEDNESDAY),
        thursday = days.values.contains(Day.THURSDAY),
        friday = days.values.contains(Day.FRIDAY),
        saturday = days.values.contains(Day.SATURDAY),
      )
    }
  }

  private val _form = MutableSharedFlow<RoutineForm?>().onStart {
    val data = fetchData() ?: throw Exception("Failed to fetch data")

    emit(
      RoutineForm(
        routine = data.routine,
        schedule = data.schedule,
      )
    )
  }.catch { }
  val form = _form.stateIn(
    scope = viewModelScope, started = SharingStarted.Lazily, initialValue = null
  )

  /**
   * Saves the routine to the database
   */
  fun save() {
    val form = form.value ?: return
    if (!form.isValid) return

    viewModelScope.launch {
      form.submit {
        saveData(
          RoutineWithSchedule(
            routine = form.getRoutine(),
            schedule = form.getSchedule(),
          )
        )
      }
    }
  }

  /**
   * Deletes the routine from the database
   */
  fun delete() {
    val form = form.value ?: return
    if (form.isNew) return

    viewModelScope.launch {
      runCatching { deleteData(form.getRoutine()) }
    }
  }
}

fun NavGraphBuilder.routineFormScreen(
  onBack: () -> Unit,
  onSaved: (id: Long) -> Unit,
  onDeleted: () -> Unit,
) {
  composable<RoutineFormScreen> { navStack ->
    val (id) = navStack.toRoute<RoutineFormScreen>()
    val dao = RoutineDatabase.getDatabase(LocalContext.current.applicationContext).routineDao()

    val viewmodel: RoutineFormViewModel = viewModel(factory = viewModelFactory {
      initializer {
        RoutineFormViewModel(
          fetchData = { fetchRoutineWithSchedule(dao = dao, routineId = id) },
          saveData = { (routine, schedule) ->
            saveRoutine(dao = dao, routine = routine, schedule = schedule).also { id ->
              onSaved(id)
            }
          },
          deleteData = { routine ->
            deleteRoutine(dao = dao, routine).also {
              onDeleted()
            }
          },
        )
      }
    })
    val form by viewmodel.form.collectAsStateWithLifecycle()

    LoadingScreen(model = form) {
      RoutineFormScreenContent(
        form = it,
        onBack = onBack,
        onSave = { viewmodel.save() },
        onDelete = { viewmodel.delete() })
    }
  }
}

@Composable
private fun RoutineFormScreenContent(
  form: RoutineFormViewModel.RoutineForm,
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
    title = stringResource(R.string.dialog_title_delete_routine),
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
              ifTrue = { stringResource(R.string.title_new_routine) },
              ifFalse = { stringResource(R.string.title_existing_routine) })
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
                contentDescription = stringResource(R.string.cd_delete_routine)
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
              contentDescription = stringResource(R.string.cd_save_routine)
            )
          }
        },
      )
    },
    modifier = Modifier.imePadding(),
  ) { innerPadding ->
    Column(
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier
        .padding(innerPadding)
        .padding(8.dp)
    ) {
      Column {
        HorizontalDividerLabel(
          label = stringResource(R.string.label_routine), modifier = Modifier.padding(12.dp)
        )
        ElevatedCard(shape = MaterialTheme.shapes.small) {
          Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .padding(8.dp)
              .padding(bottom = 4.dp)
              .fillMaxWidth()
          ) {
            FormField(
              fieldState = form.name,
              label = { Text(stringResource(R.string.label_name)) },
              shape = RectangleShape,
              colors = borderlessTextFieldColors(),
              modifier = Modifier.fillMaxWidth()
            )
          }
        }
      }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalDividerLabel(
          label = stringResource(R.string.label_schedule),
          modifier = Modifier.padding(12.dp),
        )
        ElevatedCard(shape = RoundedCornerShape(50), modifier = Modifier) {
          ScheduleInput(
            fieldState = form.days,
            modifier = Modifier.padding(4.dp),
          )
        }
      }
    }
  }
}

@Suppress("HardCodedStringLiteral")
@PreviewLightDark
@Composable
private fun Preview() {
  ExerciseTrackerTheme {
    RoutineFormScreenContent(
      form = RoutineFormViewModel.RoutineForm(
        routine = Routine(
          name = "Name",
        ),
        schedule = RoutineSchedule(
          routineId = 0,
          monday = true,
          wednesday = true,
          saturday = true,
        ),
      ),
      onBack = {}, onSave = {}, onDelete = {},
    )
  }
}