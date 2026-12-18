package com.aamo.utility.components.inputs.form.inputs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldLabelScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.aamo.utility.components.inputs.form.states.TextBasedFieldState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@Composable
fun <T> FormComboBoxField(
  fieldState: TextBasedFieldState<T>,
  suggestions: List<String>,
  modifier: Modifier = Modifier,
  label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
  capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences,
  imeAction: ImeAction = ImeAction.Next,
  placeholder: String? = null,
  colors: TextFieldColors = TextFieldDefaults.colors(),
) {
  var expanded by remember { mutableStateOf(false) }
  var validSuggestions by remember(suggestions) {
    mutableStateOf(suggestions.filter { s ->
      s.contains(fieldState.state.text, ignoreCase = true) && s != fieldState.state.text
    })
  }

  LaunchedEffect(suggestions) {
    snapshotFlow { fieldState.state.text }.debounce(250.milliseconds).collectLatest {
      validSuggestions = suggestions.filter { s ->
        s.contains(
          fieldState.state.text, ignoreCase = true
        ) && s != fieldState.state.text
      }
    }
  }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = it },
    modifier = modifier,
  ) {
    FormField(
      fieldState = fieldState,
      label = label ?: {},
      colors = colors,
      placeholder = placeholder?.let { { Text(placeholder, softWrap = false) } },
      readOnly = false,
      trailingIcon = if (suggestions.isNotEmpty()) {
        { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
      }
      else null,
      imeAction = imeAction,
      capitalization = capitalization,
      modifier = Modifier
        .fillMaxWidth()
        .menuAnchor(
          enabled = suggestions.isNotEmpty(),
          type = ExposedDropdownMenuAnchorType.PrimaryEditable,
        ),
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      validSuggestions.forEach {
        DropdownMenuItem(
          text = { Text(it) },
          onClick = {
            expanded = false
            fieldState.state.edit {
              replace(0, this.length, it)
            }
          },
          contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
        )
      }
    }
  }
}