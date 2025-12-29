package com.example.studentmanagementapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.studentmanagementapplication.database.StudentDatabaseHelper
import com.example.studentmanagementapplication.model.Student

class StudentViewModel(application: Application) : AndroidViewModel(application) {
    private val dbHelper = StudentDatabaseHelper(application)

    private val _studentList = MutableLiveData<MutableList<Student>>()
    val studentList: LiveData<MutableList<Student>> get() = _studentList

    private val _selectedStudent = MutableLiveData<Student?>()
    val selectedStudent: LiveData<Student?> get() = _selectedStudent

    init {
        loadDataFromDatabase()
    }

    private fun loadDataFromDatabase() {
        _studentList.value = dbHelper.getAllStudents()
    }

    fun selectStudent(student: Student) {
        _selectedStudent.value = student
    }

    fun addStudent(student: Student) {
        dbHelper.addStudent(student)
        loadDataFromDatabase() // Refresh the list after adding
    }

    fun updateStudent(originalId: String, updatedStudent: Student) {
        dbHelper.updateStudent(originalId, updatedStudent)
        loadDataFromDatabase() // Refresh the list after editing

        // Update selectedStudent
        _selectedStudent.value = updatedStudent
    }

    fun deleteStudent(student: Student) {
        dbHelper.deleteStudent(student.id)
        loadDataFromDatabase() // Refresh the list after deleting
    }
}
