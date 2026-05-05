package com.dybala.todoapp

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File

class FileStorageHelper(private val context: Context) {

    private val fileName = "tasks.json"
    private val gson = Gson()

    fun saveTasks(tasks: List<Task>) {
        val json = gson.toJson(tasks)
        context.openFileOutput(fileName, Context.MODE_PRIVATE).use { stream ->
            stream.write(json.toByteArray())
        }
    }

    fun loadTasks(): MutableList<Task> {
        return try {
            val file = File(context.filesDir, fileName)
            if (!file.exists()) return mutableListOf()
            val json = file.readText()
            val type = object : TypeToken<MutableList<Task>>() {}.type
            gson.fromJson(json, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
    }
}