package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.myapplication.data.*
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).appDao()

    val activeTasks: LiveData<List<Task>> = dao.getActiveTasks()
    val historyTasks: LiveData<List<Task>> = dao.getCompletedTasks()

    // Pogoda (bez zmian)
    private val _weather = MutableLiveData<WeatherResponse?>()
    val weather: LiveData<WeatherResponse?> get() = _weather

    fun addTask(title: String, desc: String, location: String) = viewModelScope.launch {
        dao.insertTask(Task(title = title, description = desc, location = location))
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        dao.deleteTask(task)
    }

    // NOWA FUNKCJA: Zmiana statusu głównego zadania
    fun updateTaskStatus(task: Task, isDone: Boolean) = viewModelScope.launch {
        val newStatus = if (isDone) TaskStatus.DONE else TaskStatus.PENDING
        // Kopiujemy zadanie z nowym statusem
        dao.updateTask(task.copy(status = newStatus))
    }

    // --- Podzadania (bez zmian) ---
    fun getTaskDetails(taskId: Int): LiveData<TaskWithSubtasks> {
        return dao.getTaskWithSubtasks(taskId)
    }

    fun addSubTask(parentId: Int, description: String) = viewModelScope.launch {
        dao.insertSubTask(SubTask(parentTaskId = parentId, description = description))
    }

    fun completeSubTaskWithPhoto(subTask: SubTask, photoPath: String) = viewModelScope.launch {
        dao.updateSubTask(subTask.copy(isCompleted = true, photoPath = photoPath))
    }

    // Z poprzedniej wersji (opcjonalne zdjęcie)
    fun completeSubTask(subTask: SubTask, photoPath: String?) = viewModelScope.launch {
        dao.updateSubTask(subTask.copy(isCompleted = true, photoPath = photoPath))
    }

    fun loadWeather(city: String) = viewModelScope.launch {
        try {
            val response = RetrofitInstance.api.getCurrentWeather(city, "metric", "caa433b19adf678e77b5fe083ab5651e")
            if (response.isSuccessful) {
                _weather.postValue(response.body())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}