@file:Suppress("unused", "HardCodedStringLiteral")

package com.aamo.utility.extensions

fun Int.toStringWithSign(): String {
  return if (this == 0) 0.toString()
  else if (this > 0) "+$this"
  else this.toString()
}

fun Int?.isNullOr(or: Int): Boolean = this == null || this == or