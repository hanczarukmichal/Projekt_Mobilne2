// app/src/main/java/com/example/myapplication/data/AppDao.kt
package com.example.myapplication.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface AppDao {
    // --- Nowe metody filtrujące ---
    @Query("SELECT * FROM tasks WHERE status != 'DONE'") // PENDING lub IN_PROGRESS
    fun getActiveTasks(): LiveData<List<Task>>

    @Query("SELECT * FROM tasks WHERE status = 'DONE'") // Tylko zakończone
    fun getCompletedTasks(): LiveData<List<Task>>

    // --- Reszta bez zmian ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Transaction
    @Query("SELECT * FROM tasks WHERE id = :taskId")
    fun getTaskWithSubtasks(taskId: Int): LiveData<TaskWithSubtasks>

    @Insert
    suspend fun insertSubTask(subTask: SubTask)

    @Update
    suspend fun updateSubTask(subTask: SubTask)

    // Stare getAllTasks można zostawić lub usunąć, jeśli nie używasz
    @Query("SELECT * FROM tasks")
    fun getAllTasks(): LiveData<List<Task>>
}