package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.myapplication.data.*
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).appDao()

    // Lista wszystkich zadań głównych
    val allTasks: LiveData<List<Task>> = dao.getAllTasks()

    // Pogoda
    private val _weather = MutableLiveData<WeatherResponse?>()
    val weather: LiveData<WeatherResponse?> get() = _weather

    // --- Funkcje Zadań ---
    fun addTask(title: String, desc: String, location: String) = viewModelScope.launch {
        dao.insertTask(Task(title = title, description = desc, location = location))
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        dao.deleteTask(task)
    }

    // --- Funkcje Podzadań ---
    fun getTaskDetails(taskId: Int): LiveData<TaskWithSubtasks> {
        return dao.getTaskWithSubtasks(taskId)
    }

    fun addSubTask(parentId: Int, description: String) = viewModelScope.launch {
        dao.insertSubTask(SubTask(parentTaskId = parentId, description = description))
    }

    fun completeSubTaskWithPhoto(subTask: SubTask, photoPath: String) = viewModelScope.launch {
        // Oznaczamy jako zrobione i zapisujemy ścieżkę do zdjęcia
        dao.updateSubTask(subTask.copy(isCompleted = true, photoPath = photoPath))
    }

    // --- Pogoda ---
    fun loadWeather(city: String) = viewModelScope.launch {
        try {
            // Użyj swojego API Key tutaj.
            // Poprawka: Dodano .body() aby wyciągnąć dane z odpowiedzi Retrofita
            val response = RetrofitInstance.api.getCurrentWeather(city, "metric", "caa433b19adf678e77b5fe083ab5651e") // Wstaw tutaj swój klucz
            if (response.isSuccessful) {
                _weather.postValue(response.body())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

// USUNIĘTO KLASĘ TaskViewModelFactory, PONIEWAŻ MASZ JĄ JUŻ W OSOBNYM PLIKU
// To naprawia błąd "Redeclaration"