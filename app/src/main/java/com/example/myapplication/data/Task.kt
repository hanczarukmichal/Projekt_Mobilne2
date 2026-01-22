package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskStatus {
    PENDING, IN_PROGRESS, DONE
}

// Główne zadanie
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val location: String, // Np. "Warszawa, Centrum"
    val status: TaskStatus = TaskStatus.PENDING,
    val dateCreated: Long = System.currentTimeMillis()
)

// Podzadanie (np. "Kupić mleko" w ramach zadania "Zakupy")
@Entity(tableName = "subtasks")
data class SubTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val parentTaskId: Int, // Klucz obcy
    val description: String,
    val isCompleted: Boolean = false,
    val photoPath: String? = null // Ścieżka do zdjęcia dowodowego
)