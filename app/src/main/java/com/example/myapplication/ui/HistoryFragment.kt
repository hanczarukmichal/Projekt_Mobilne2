package com.example.myapplication.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController // Ważny import do nawigacji
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentHomeBinding
import com.example.myapplication.viewmodel.TaskViewModel
import com.example.myapplication.viewmodel.TaskViewModelFactory

class HistoryFragment : Fragment() {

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

        // Ukrywamy przycisk dodawania i pogodę w historii
        binding.fabAdd.visibility = View.GONE
        binding.textWeather.visibility = View.GONE

        // Konfiguracja Adaptera (BEZ usuwania)
        adapter = TaskAdapter(
            emptyList(),

            // 1. Co robić jak klikniesz w zadanie (Idź do szczegółów)
            onTaskClick = { task ->
                val bundle = Bundle().apply { putInt("taskId", task.id) }
                // Tutaj używamy akcji, którą dodaliśmy w kroku 1
                findNavController().navigate(R.id.action_historyFragment_to_taskDetailFragment, bundle)
            },

            // 2. Co robić jak zmienisz checkbox (Przywróć do zadań)
            onTaskCompletionChanged = { task, isChecked ->
                viewModel.updateTaskStatus(task, isChecked)
            }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        // Obserwowanie zadań z historii
        viewModel.historyTasks.observe(viewLifecycleOwner) { tasks ->
            adapter.updateData(tasks)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}