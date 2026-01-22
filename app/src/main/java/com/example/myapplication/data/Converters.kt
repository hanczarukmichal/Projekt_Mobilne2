package com.example.myapplication.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromStatus(status: TaskStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStatus(value: String): TaskStatus {
        return try {
            TaskStatus.valueOf(value)
        } catch (e: Exception) {
            TaskStatus.PENDING // Domyślna wartość w razie błędu
        }
    }
}