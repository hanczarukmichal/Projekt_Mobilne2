package com.example.myapplication.data

import androidx.room.Embedded
import androidx.room.Relation

// Klasa pomocnicza do pobierania zadania razem z listą jego podzadań
data class TaskWithSubtasks(
    @Embedded val task: Task,
    @Relation(
        parentColumn = "id",
        entityColumn = "parentTaskId"
    )
    val subTasks: List<SubTask>
)