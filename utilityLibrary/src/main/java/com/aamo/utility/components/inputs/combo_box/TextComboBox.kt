package com.aamo.utility.components.inputs.combo_box

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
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
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlin.time.Duration.Companion.milliseconds

@OptIn(FlowPreview::class)
@Composable
fun TextComboBox(
  state: TextFieldState,
  suggestions: List<String>,
  modifier: Modifier = Modifier,
  label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  placeholder: String? = null,
  colors: TextFieldColors = TextFieldDefaults.colors(),
) {
  var expanded by remember { mutableStateOf(false) }
  var validSuggestions by remember(suggestions) {
    mutableStateOf(suggestions.filter { s ->
      s.contains(state.text, ignoreCase = true) && s != state.text
    })
  }

  LaunchedEffect(suggestions) {
    snapshotFlow { state.text }.debounce(250.milliseconds).collectLatest {
      validSuggestions =
        suggestions.filter { s -> s.contains(state.text, ignoreCase = true) && s != state.text }
    }
  }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = it },
    modifier = modifier,
  ) {
    TextField(
      state = state,
      label = label ?: {},
      colors = colors,
      placeholder = placeholder?.let { { Text(placeholder, softWrap = false) } },
      readOnly = false,
      trailingIcon = if (suggestions.isNotEmpty()) {
        { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
      }
      else null,
      lineLimits = TextFieldLineLimits.SingleLine,
      keyboardOptions = keyboardOptions,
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
            state.edit {
              replace(0, this.length, it)
            }
          },
          contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
        )
      }
    }
  }
}