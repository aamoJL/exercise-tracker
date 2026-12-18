package com.aamo.utility.components.dialogs

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun BasicDialog(
  open: Boolean,
  title: String,
  confirmText: String,
  cancelText: String,
  onDismiss: () -> Unit,
  onConfirm: () -> Unit,
) {
  if (!open) return

  AlertDialog(
    title = { Text(text = title) },
    onDismissRequest = onDismiss,
    confirmButton = {
      TextButton(onClick = onConfirm) {
        Text(text = confirmText)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text(text = cancelText) }
    },
  )
}