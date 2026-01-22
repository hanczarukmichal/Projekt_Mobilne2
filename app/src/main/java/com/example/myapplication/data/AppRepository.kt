package com.example.myapplication.data

import androidx.lifecycle.LiveData

class AppRepository(private val appDao: AppDao) {

    // --- Zadania (Tasks) ---
    val allTasks: LiveData<List<Task>> = appDao.getAllTasks()

    suspend fun insertTask(task: Task) {
        appDao.insertTask(task)
    }

    suspend fun deleteTask(task: Task) {
        appDao.deleteTask(task)
    }

    suspend fun updateTask(task: Task) {
        appDao.updateTask(task)
    }

    // --- Szczegóły (Podzadania) ---
    fun getTaskWithSubtasks(taskId: Int): LiveData<TaskWithSubtasks> {
        return appDao.getTaskWithSubtasks(taskId)
    }

    suspend fun insertSubTask(subTask: SubTask) {
        appDao.insertSubTask(subTask)
    }

    suspend fun updateSubTask(subTask: SubTask) {
        appDao.updateSubTask(subTask)
    }
}