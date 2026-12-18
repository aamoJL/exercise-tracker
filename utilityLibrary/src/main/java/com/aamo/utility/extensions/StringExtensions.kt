@file:Suppress("unused", "HardCodedStringLiteral", "SameReturnValue")

package com.aamo.utility.extensions

import java.util.regex.Pattern

val String.Companion.EMPTY: String get() = ""
val Char.Companion.SPACE: Char get() = ' '
val String.Companion.EM_DASH: String get() = "—"

/**
 * Returns a string having leading character of the given chars removed.
 */
fun String.trimFirst(vararg chars: Char): String {
  return this.firstOrNull()?.let {
    if (chars.contains(it)) this.drop(1)
    else this
  } ?: this
}

fun String.isValidDecimalNumberString(): Boolean {
  return Pattern.matches("^-?\\d*\\.?\\d*", this)
}

fun String.isValidIntegerPattern(): Boolean {
  return Pattern.matches("^-?\\d*", this)
}

@Suppress("SameReturnValue")
data object StringFormat {
  const val TWO_DECIMALS: String = "%.2f"
}