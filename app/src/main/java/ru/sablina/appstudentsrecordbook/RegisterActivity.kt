package ru.sablina.appstudentsrecordbook

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.databinding.ActivityRegisterBinding
import ru.sablina.appstudentsrecordbook.utils.ThemeManager

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.btnRegisterSubmit.setOnClickListener {
            val login = binding.etRegisterLogin.text.toString().trim()
            val password = binding.etRegisterPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            val isStudent = binding.rbStudent.isChecked

            if (login.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 4) {
                Toast.makeText(this, "Пароль должен быть не менее 4 символов", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val role = if (isStudent) "student" else "teacher"
            val passwordHash = password

            val success = dbHelper.registerUser(
                login = login,
                passwordHash = passwordHash,
                role = role,
                fullName = "",
                groupName = ""
            )

            if (success) {
                val roleText = if (role == "teacher") "Преподаватель" else "Студент"
                Toast.makeText(this, "$roleText успешно зарегистрирован!", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Пользователь с таким логином уже существует", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnBackToLogin.setOnClickListener {
            finish()
        }
    }
}