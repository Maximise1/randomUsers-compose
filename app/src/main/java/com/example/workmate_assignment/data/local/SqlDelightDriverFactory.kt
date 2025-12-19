package com.example.workmate_assignment.data.local

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.workmate_assignment.database.AppDatabase
import databases.User

const val DB_NAME = "users.db"

class SqlDelightDriverFactory(
    private val context: Context
) {
    fun createDriver() =
        AndroidSqliteDriver(
            AppDatabase.Schema,
            context,
            DB_NAME
        )
}