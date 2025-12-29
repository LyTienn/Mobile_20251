package com.example.studentmanagementapplication.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.studentmanagementapplication.databinding.FragmentAddStudentBinding
import com.example.studentmanagementapplication.model.Student
import com.example.studentmanagementapplication.viewmodel.StudentViewModel

class AddStudentFragment : Fragment() {
    private lateinit var binding: FragmentAddStudentBinding
    private val viewModel: StudentViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = FragmentAddStudentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.student = Student()

        binding.btnSave.setOnClickListener {
            val newStudent = binding.student
            if (newStudent != null && newStudent.id.isNotEmpty() && newStudent.name.isNotEmpty()) {
                viewModel.addStudent(newStudent)
                Toast.makeText(context, "Đã thêm sinh viên", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            } else {
                Toast.makeText(context, "Vui lòng nhập đủ thông tin", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCancel.setOnClickListener { findNavController().popBackStack() }
    }
}