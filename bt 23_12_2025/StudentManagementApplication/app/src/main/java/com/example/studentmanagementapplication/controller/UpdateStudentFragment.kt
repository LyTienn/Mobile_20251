package com.example.studentmanagementapplication.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.studentmanagementapplication.databinding.FragmentUpdateStudentBinding
import com.example.studentmanagementapplication.viewmodel.StudentViewModel

class UpdateStudentFragment : Fragment() {
    private lateinit var binding: FragmentUpdateStudentBinding
    private val viewModel: StudentViewModel by activityViewModels()
    private var originalId: String = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentUpdateStudentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.selectedStudent.observe(viewLifecycleOwner) { student ->
            if (student != null) {
                originalId = student.id
                binding.student = student.copy()
            }
        }

        binding.btnUpdate.setOnClickListener {
            val updatedStudent = binding.student
            if (updatedStudent != null) {
                viewModel.updateStudent(originalId, updatedStudent)
                Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }

        binding.btnDelete.setOnClickListener {
            viewModel.selectedStudent.value?.let {
                viewModel.deleteStudent(it)
                findNavController().popBackStack()
            }
        }

        binding.btnCancel.setOnClickListener { findNavController().popBackStack() }
    }
}