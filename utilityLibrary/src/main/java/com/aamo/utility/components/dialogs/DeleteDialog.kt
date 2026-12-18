package com.aamo.utility.components.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun DeleteDialog(
  open: Boolean,
  title: String,
  deleteText: String,
  cancelText: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  if (!open) return

  AlertDialog(
    title = { Text(text = title) },
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(
        onClick = onConfirm,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
      ) {
        Text(text = deleteText)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(text = cancelText) }
    },
  )
}