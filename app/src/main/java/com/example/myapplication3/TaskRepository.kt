package com.example.myapplication3

import android.content.Context
import kotlinx.coroutines.flow.first

object TaskRepository {
    suspend fun getTasks(context: Context): List<Task> {
        val db = DatabaseHelper.getDatabase(context)
        return db.taskDao().getAll().first()
    }
}