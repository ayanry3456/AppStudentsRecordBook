package ru.sablina.appstudentsrecordbook.data

data class User(
    var id: Int = 0,
    var login: String,
    var passwordHash: String,
    var role: String,
    var fullName: String,
    var groupName: String
)