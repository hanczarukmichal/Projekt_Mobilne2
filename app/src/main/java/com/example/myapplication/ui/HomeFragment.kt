package com.example.myapplication.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentHomeBinding
import com.example.myapplication.viewmodel.TaskViewModel
import com.example.myapplication.viewmodel.TaskViewModelFactory

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TaskViewModel by viewModels { TaskViewModelFactory(requireActivity().application) }
    private lateinit var adapter: TaskAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Inicjalizacja adaptera z dwoma funkcjami:
        // 1. Kliknięcie w element -> idź do szczegółów
        // 2. Kliknięcie w checkbox -> zaktualizuj status w bazie
        adapter = TaskAdapter(
            emptyList(),
            onTaskClick = { task ->
                val bundle = Bundle().apply { putInt("taskId", task.id) }
                findNavController().navigate(R.id.action_homeFragment_to_taskDetailFragment, bundle)
            },
            onTaskCompletionChanged = { task, isChecked ->
                viewModel.updateTaskStatus(task, isChecked)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        viewModel.activeTasks.observe(viewLifecycleOwner) { tasks ->
            adapter.updateData(tasks)
        }

        binding.fabAdd.setOnClickListener {
            showAddTaskDialog()
        }

        viewModel.loadWeather("Bialystok")
        viewModel.weather.observe(viewLifecycleOwner) { weather ->
            weather?.let {
                binding.textWeather.text = "Pogoda: ${it.name}: ${it.main.temp}°C, ${it.weather.firstOrNull()?.description}"
            }
        }
    }

    private fun showAddTaskDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Nowe Zadanie")

        val layout = LinearLayout(requireContext())
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val inputTitle = EditText(requireContext())
        inputTitle.hint = "Tytuł"
        layout.addView(inputTitle)

        val inputLoc = EditText(requireContext())
        inputLoc.hint = "Lokalizacja (np. Bialystok)"
        layout.addView(inputLoc)

        builder.setView(layout)

        builder.setPositiveButton("Dodaj") { _, _ ->
            val title = inputTitle.text.toString()
            val loc = inputLoc.text.toString()
            if (title.isNotEmpty()) {
                viewModel.addTask(title, "Opis domyślny", loc)
            }
        }
        builder.setNegativeButton("Anuluj", null)
        builder.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}