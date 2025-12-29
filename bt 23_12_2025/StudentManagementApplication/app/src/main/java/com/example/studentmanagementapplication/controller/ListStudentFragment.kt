package com.example.studentmanagementapplication.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentmanagementapplication.R
import com.example.studentmanagementapplication.adapter.StudentAdapter
import com.example.studentmanagementapplication.databinding.FragmentListStudentBinding
import com.example.studentmanagementapplication.viewmodel.StudentViewModel

class ListStudentFragment : Fragment() {
    private lateinit var binding: FragmentListStudentBinding
    private val viewModel: StudentViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentListStudentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = StudentAdapter(emptyList()) { selectedStudent ->
            viewModel.selectStudent(selectedStudent)
            findNavController().navigate(R.id.action_list_to_update)
        }

        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        viewModel.studentList.observe(viewLifecycleOwner) { list ->
            adapter.updateData(list)
        }

        binding.fabAdd.setOnClickListener {
            findNavController().navigate(R.id.action_list_to_add)
        }
    }
}