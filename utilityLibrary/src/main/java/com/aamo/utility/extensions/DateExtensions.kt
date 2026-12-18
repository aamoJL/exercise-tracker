package com.aamo.utility.extensions

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

fun LocalDate.toMillis(zone: ZoneId = ZoneId.systemDefault()): Long =
  this.atStartOfDay(zone).toInstant().toEpochMilli()

fun localDateFromMillis(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
  LocalDate.ofInstant(Instant.ofEpochMilli(millis), zone)

fun LocalDate.toFormatString(style: FormatStyle = FormatStyle.SHORT): String =
  this.format(DateTimeFormatter.ofLocalizedDate(style))