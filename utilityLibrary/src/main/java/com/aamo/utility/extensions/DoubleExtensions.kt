package com.aamo.utility.extensions

fun Double.toStringTrimmed(): String = this.toString().trimEnd('0').trimEnd('.')