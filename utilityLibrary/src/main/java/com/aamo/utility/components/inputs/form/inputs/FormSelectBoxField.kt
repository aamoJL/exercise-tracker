package com.aamo.utility.components.inputs.form.inputs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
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
import androidx.compose.ui.Modifier
import com.aamo.utility.components.inputs.form.states.SelectFormFieldState

data class SelectOption<T>(val value: T, val text: String)

@Composable
fun <T> FormSelectBoxField(
  fieldState: SelectFormFieldState<T>,
  options: List<SelectOption<T>>,
  modifier: Modifier = Modifier,
  label: @Composable (TextFieldLabelScope.() -> Unit)? = null,
  placeholder: String? = null,
  colors: TextFieldColors = TextFieldDefaults.colors(),
) {
  val selection by remember(fieldState.value, options) {
    mutableStateOf(options.first { it.value == fieldState.value })
  }
  val state = rememberTextFieldState(initialText = "")
  var expanded by remember { mutableStateOf(false) }

  LaunchedEffect(selection) {
    state.edit {
      replace(0, this.length, selection.text)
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
      readOnly = true,
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier = Modifier
        .fillMaxWidth()
        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable),
    )
    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      options.forEach { (value, text) ->
        DropdownMenuItem(
          text = { Text(text) },
          onClick = {
            expanded = false
            fieldState.value = value
          },
          contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
        )
      }
    }
  }
}