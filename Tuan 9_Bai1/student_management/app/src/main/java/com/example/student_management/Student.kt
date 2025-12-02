package com.example.student_management

data class Student (
    var name: String,
    val studentId: String,
    var phone: String = "",
    var address: String = ""
)