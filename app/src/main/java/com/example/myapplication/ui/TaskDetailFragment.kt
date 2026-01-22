package com.example.myapplication.ui

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.myapplication.R
import com.example.myapplication.data.SubTask
import com.example.myapplication.viewmodel.TaskViewModel
import com.example.myapplication.viewmodel.TaskViewModelFactory

class TaskDetailFragment : Fragment() {

    private val viewModel: TaskViewModel by viewModels { TaskViewModelFactory(requireActivity().application) }
    private var taskId: Int = 0
    private lateinit var subTaskAdapter: SubTaskAdapter

    private var tempSubTaskForAction: SubTask? = null

    // USUNIĘTO: takePictureLauncher (aparat)

    // Zostawiamy Launcher galerii
    private val pickGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null && tempSubTaskForAction != null) {
            // Zapisujemy URI w bazie i kończymy zadanie.
            // Ważne: W prawdziwej aplikacji warto skopiować plik do prywatnego folderu appki,
            // ale na potrzeby projektu szkolnego użycie URI bezpośrednio często wystarcza (dopóki plik w galerii istnieje).
            viewModel.completeSubTask(tempSubTaskForAction!!, uri.toString())
            Toast.makeText(context, "Wybrano zdjęcie z galerii!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_task_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        taskId = arguments?.getInt("taskId") ?: 0

        val recyclerSubtasks = view.findViewById<RecyclerView>(R.id.recyclerSubtasks)
        val btnAdd = view.findViewById<Button>(R.id.btnAddSubtask)
        val inputSub = view.findViewById<EditText>(R.id.inputSubtask)
        val titleView = view.findViewById<TextView>(R.id.detailTaskTitle)

        // Setup Adaptera z 2 callbackami (Galeria i Gotowe)
        subTaskAdapter = SubTaskAdapter(
            onGalleryClick = { subTask ->
                tempSubTaskForAction = subTask
                pickGalleryLauncher.launch("image/*")
            },
            onDoneClick = { subTask ->
                // Zakończ bez zdjęcia
                viewModel.completeSubTask(subTask, null)
            }
        )

        recyclerSubtasks.layoutManager = LinearLayoutManager(context)
        recyclerSubtasks.adapter = subTaskAdapter

        viewModel.getTaskDetails(taskId).observe(viewLifecycleOwner) { taskWithSub ->
            taskWithSub?.let {
                titleView.text = it.task.title
                subTaskAdapter.submitList(it.subTasks)
            }
        }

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

    // USUNIĘTO: fun launchCamera()
}

// --- Zaktualizowany Adapter (bez aparatu) ---
class SubTaskAdapter(
    private val onGalleryClick: (SubTask) -> Unit,
    private val onDoneClick: (SubTask) -> Unit
) : RecyclerView.Adapter<SubTaskAdapter.Holder>() {

    private var list: List<SubTask> = emptyList()

    fun submitList(newList: List<SubTask>) {
        list = newList
        notifyDataSetChanged()
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val desc: TextView = view.findViewById(R.id.subTaskDesc)
        val actionContainer: View = view.findViewById(R.id.actionButtonsContainer)
        // USUNIĘTO: val btnCamera: Button
        val btnGallery: Button = view.findViewById(R.id.btnGallery)
        val btnDone: Button = view.findViewById(R.id.btnDone)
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
            holder.actionContainer.visibility = View.GONE
            holder.checkIcon.visibility = View.VISIBLE

            if (!item.photoPath.isNullOrEmpty()) {
                holder.img.visibility = View.VISIBLE
                holder.img.load(item.photoPath) {
                    crossfade(true)
                    placeholder(android.R.drawable.ic_menu_gallery)
                }
            } else {
                holder.img.visibility = View.GONE
            }
        } else {
            holder.actionContainer.visibility = View.VISIBLE
            holder.checkIcon.visibility = View.GONE
            holder.img.visibility = View.GONE

            // USUNIĘTO obsługę btnCamera
            holder.btnGallery.setOnClickListener { onGalleryClick(item) }
            holder.btnDone.setOnClickListener { onDoneClick(item) }
        }
    }

    override fun getItemCount() = list.size
}