package ru.sablina.appstudentsrecordbook.data

data class Grade(
    var id: Int = 0,
    var studentId: Int,
    var subjectId: Int,
    var grade: String,
    var gradeType: String
)