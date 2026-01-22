package com.example.myapplication.ui

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.Task
import com.example.myapplication.data.TaskStatus
import com.example.myapplication.databinding.ItemTaskBinding
import android.graphics.Color

class TaskAdapter(
    private var tasks: List<Task>,
    private val onTaskClick: (Task) -> Unit,
    private val onTaskCompletionChanged: (Task, Boolean) -> Unit // Nowy callback
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.binding.textTitle.text = task.title
        holder.binding.textLocation.text = task.location

        // Ustawienie statusu checkboxa bez wywoływania listenera
        holder.binding.checkboxComplete.setOnCheckedChangeListener(null)
        val isDone = task.status == TaskStatus.DONE
        holder.binding.checkboxComplete.isChecked = isDone

        // Zmiana napisów i kolorów w zależności od statusu
        if (isDone) {
            holder.binding.textStatus.text = "Zrobione"
            holder.binding.textStatus.setTextColor(Color.GREEN)
        } else {
            holder.binding.textStatus.text = "Do zrobienia"
            holder.binding.textStatus.setTextColor(Color.parseColor("#FF9800")) // Pomarańczowy
        }

        // Listener kliknięcia w element (szczegóły)
        holder.itemView.setOnClickListener { onTaskClick(task) }

        // Listener zmiany statusu (CheckBox)
        holder.binding.checkboxComplete.setOnCheckedChangeListener { _, isChecked ->
            onTaskCompletionChanged(task, isChecked)
        }

        // Mapa
        holder.binding.btnMap.setOnClickListener {
            val query = Uri.encode(task.location)
            val uri = Uri.parse("geo:0,0?q=$query")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.google.android.apps.maps")
            try {
                holder.itemView.context.startActivity(intent)
            } catch (e: Exception) {
                // Obsługa braku map
            }
        }
    }

    override fun getItemCount() = tasks.size

    fun updateData(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}