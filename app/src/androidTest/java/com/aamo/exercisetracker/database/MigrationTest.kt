@file:Suppress("HardCodedStringLiteral")

package com.aamo.exercisetracker.database

import android.content.Context
import androidx.room3.Room
import androidx.room3.migration.Migration
import androidx.room3.testing.MigrationTestHelper
import androidx.room3.useReaderConnection
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.aamo.exercisetracker.database.MigrationTest.Constants.TEST_DB
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class MigrationTest {
  private object Constants {
    const val TEST_DB = "migration-test"
  }

  private val instrumentation = InstrumentationRegistry.getInstrumentation()
  private val migrations: Array<Migration> = emptyArray()

  @get:Rule val helper: MigrationTestHelper = MigrationTestHelper(
    instrumentation = InstrumentationRegistry.getInstrumentation(),
    databaseClass = RoutineDatabase::class,
    driver = AndroidSQLiteDriver(),
    file = instrumentation.targetContext.getDatabasePath(TEST_DB)
  )

  @Test
  @Throws(IOException::class)
  fun migrateAll() = runTest {
    val context: Context = ApplicationProvider.getApplicationContext()
    context.deleteDatabase(TEST_DB)

    // Create earliest version of the database.
    helper.createDatabase(1).apply {
      close()
    }

    val db = Room.databaseBuilder<RoutineDatabase>(instrumentation.targetContext, TEST_DB)
      .setDriver(AndroidSQLiteDriver()).addMigrations(*migrations).build()

    db.useReaderConnection { _ ->
      // Perform additional validation
    }

    db.close()
  }
}