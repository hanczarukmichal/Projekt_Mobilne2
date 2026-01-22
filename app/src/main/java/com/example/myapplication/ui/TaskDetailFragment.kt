package com.example.myapplication.ui

import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.myapplication.R
import com.example.myapplication.data.SubTask
import com.example.myapplication.viewmodel.TaskViewModel
import com.example.myapplication.viewmodel.TaskViewModelFactory
import java.io.File

class TaskDetailFragment : Fragment() {

    private val viewModel: TaskViewModel by viewModels { TaskViewModelFactory(requireActivity().application) }
    private var taskId: Int = 0
    private lateinit var subTaskAdapter: SubTaskAdapter

    // Zmienne do obsługi aparatu
    private var currentPhotoUri: Uri? = null
    private var tempSubTaskForPhoto: SubTask? = null

    // Launcher aparatu - co robić po zrobieniu zdjęcia
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && currentPhotoUri != null && tempSubTaskForPhoto != null) {
            // Zapisz ścieżkę zdjęcia w bazie i oznacz jako zrobione
            viewModel.completeSubTaskWithPhoto(tempSubTaskForPhoto!!, currentPhotoUri.toString())
            Toast.makeText(context, "Zdjęcie zapisane!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Anulowano robienie zdjęcia", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        // Ładowanie layoutu
        return inflater.inflate(R.layout.fragment_task_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Pobranie ID zadania przekazanego z HomeFragment
        taskId = arguments?.getInt("taskId") ?: 0

        val recyclerSubtasks = view.findViewById<RecyclerView>(R.id.recyclerSubtasks)
        val btnAdd = view.findViewById<Button>(R.id.btnAddSubtask)
        val inputSub = view.findViewById<EditText>(R.id.inputSubtask)
        val titleView = view.findViewById<TextView>(R.id.detailTaskTitle)

        // Setup Adaptera
        subTaskAdapter = SubTaskAdapter { subTask ->
            // Akcja po kliknięciu "Zrób zdjęcie"
            tempSubTaskForPhoto = subTask
            launchCamera()
        }
        recyclerSubtasks.layoutManager = LinearLayoutManager(context)
        recyclerSubtasks.adapter = subTaskAdapter

        // Obserwowanie konkretnego zadania i jego podzadań
        viewModel.getTaskDetails(taskId).observe(viewLifecycleOwner) { taskWithSub ->
            taskWithSub?.let {
                titleView.text = it.task.title
                subTaskAdapter.submitList(it.subTasks)
            }
        }

        // Dodawanie nowego podzadania
        btnAdd.setOnClickListener {
            val desc = inputSub.text.toString()
            if (desc.isNotEmpty()) {
                viewModel.addSubTask(taskId, desc)
                inputSub.text.clear()
            } else {
                Toast.makeText(context, "Wpisz treść zadania", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun launchCamera() {
        try {
            // Tworzenie tymczasowego pliku na zdjęcie
            val photoFile = File.createTempFile(
                "IMG_${System.currentTimeMillis()}_",
                ".jpg",
                requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            )

            // Pobieranie URI przez FileProvider (wymagane w nowym Androidzie)
            currentPhotoUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                photoFile
            )

            // Uruchomienie aparatu
            takePictureLauncher.launch(currentPhotoUri)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Błąd aparatu: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

// --- Adapter dla listy podzadań (w tym samym pliku dla wygody) ---
class SubTaskAdapter(private val onPhotoClick: (SubTask) -> Unit) : RecyclerView.Adapter<SubTaskAdapter.Holder>() {
    private var list: List<SubTask> = emptyList()

    fun submitList(newList: List<SubTask>) {
        list = newList
        notifyDataSetChanged()
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val desc: TextView = view.findViewById(R.id.subTaskDesc)
        val btnPhoto: Button = view.findViewById(R.id.btnSubTaskDone)
        val img: ImageView = view.findViewById(R.id.subTaskImage)
        val checkIcon: ImageView = view.findViewById(R.id.checkIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_subtask, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val item = list[position]
        holder.desc.text = item.description

        if (item.isCompleted) {
            // Jeśli zrobione: ukryj przycisk, pokaż zdjęcie i "ptaszka"
            holder.btnPhoto.visibility = View.GONE
            holder.img.visibility = View.VISIBLE
            holder.checkIcon.visibility = View.VISIBLE

            // Ładowanie zdjęcia biblioteką Coil
            holder.img.load(item.photoPath) {
                crossfade(true)
                placeholder(android.R.drawable.ic_menu_gallery)
            }
        } else {
            // Jeśli niezrobione: pokaż przycisk
            holder.btnPhoto.visibility = View.VISIBLE
            holder.img.visibility = View.GONE
            holder.checkIcon.visibility = View.GONE

            holder.btnPhoto.setOnClickListener { onPhotoClick(item) }
        }
    }

    override fun getItemCount() = list.size
}