package ru.sablina.appstudentsrecordbook.data

data class Subject(
    var id: Int = 0,
    var name: String,
    var teacher: String,
    var semester: Int,
    var gradeType: String,
    var grade: String
)