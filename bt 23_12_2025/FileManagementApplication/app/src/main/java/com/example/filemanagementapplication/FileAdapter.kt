package com.example.filemanagementapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.filemanagementapplication.databinding.ItemFileBinding

import java.io.File

class FileAdapter(
    private var files: List<File>,
    private val onItemClick: (File) -> Unit,
    private val onItemLongClick: (File, Int) -> Unit
) : RecyclerView.Adapter<FileAdapter.FileViewHolder>() {

    fun updateData(newFiles: List<File>) {
        files = newFiles
        notifyDataSetChanged()
    }

    inner class FileViewHolder(val binding: ItemFileBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            itemView.setOnCreateContextMenuListener { menu, v, menuInfo ->
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val binding = ItemFileBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FileViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val file = files[position]
        holder.binding.tvFileName.text = file.name

        if (file.isDirectory) {
            holder.binding.imgIcon.setImageResource(android.R.drawable.ic_menu_more)
        } else {
            holder.binding.imgIcon.setImageResource(android.R.drawable.ic_menu_agenda)
        }

        holder.itemView.setOnClickListener { onItemClick(file) }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(file, position)
            false
        }
    }

    override fun getItemCount(): Int = files.size
}