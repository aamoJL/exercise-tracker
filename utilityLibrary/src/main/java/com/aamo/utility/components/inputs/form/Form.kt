package com.aamo.utility.components.inputs.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FIELD)
annotation class Field

interface FormField {
  var enabled: Boolean

  val isChanged: Boolean
  val isValid: Boolean
  val errors: List<@Composable () -> String>
}

abstract class FieldState<T>(
  initEnabled: Boolean = true,
) : FormField {
  override var enabled by mutableStateOf(initEnabled)

  abstract val value: T
}

abstract class Form {
  var errors by mutableStateOf<List<String>>(emptyList())
  var isSubmitting by mutableStateOf(false)

  private val fields: List<FormField> by lazy {
    val form = this::class.java
    val states = mutableListOf<FormField>()

    try {
      form.declaredFields.forEach { field ->
        field.getAnnotation(Field::class.java)?.also {
          field.isAccessible = true
          field.get(this).also { state ->
            if (state is FormField) states.add(state)
            else throw Exception()
          }
        }
      }
    }
    catch (_: Exception) {
    }

    return@lazy states
  }

  val hasChanges by derivedStateOf {
    fields.any { it.isChanged }
  }

  val isValid by derivedStateOf {
    !isSubmitting && fields.all { !it.enabled || it.isValid }
  }

  suspend fun submit(function: suspend () -> Unit) {
    isSubmitting = true
    errors = emptyList()

    runCatching { function() } //
      .onSuccess { isSubmitting = false } //
      .onFailure { error ->
        isSubmitting = false
        error.message?.also { errors = listOf(it) }
      }
  }
}