package ru.sablina.appstudentsrecordbook.data

    data class Subject(
        var id: Int = 0,
        var userId: Int,
        var semester: Int,
        var name: String,
        var teacher: String,
        var gradeType: String,
        var grade: String
    )