package com.example.student_management

object StudentRepo {
    val students: MutableList<Student> = mutableListOf(
        Student("Hàn Mặc Tử", "20210001", "0901000001", "Hà Nội"),
        Student("Tư Mã Ý", "20210055", "0902000055", "TP. HCM"),
        Student("Triệu Lộ Tư", "20205012", "0903505012", "Đà Nẵng"),
        Student("Lưu Bị", "20221234", "0904121234", "Cần Thơ"),
        Student("Trương Phi", "20194567", "0905945678", "Hải Phòng")
    )

    fun getById(studentId: String): Student? = students.find { it.studentId == studentId }

    fun add(student: Student) {
        students.add(student)
    }
}