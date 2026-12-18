package com.aamo.utility.models

data class NullableIntRange(val first: Int?, val last: Int?) {
  fun contains(value: Int): Boolean = (first ?: value) <= value && value <= (last ?: value)
}