package ru.sablina.appstudentsrecordbook

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.utils.ThemeManager
import android.content.Intent
import android.content.SharedPreferences
import android.widget.Toast
import ru.sablina.appstudentsrecordbook.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)

        val savedUserId = prefs.getInt("current_user_id", -1)
        if (savedUserId != -1) {
            startActivity(Intent(this, SemesterActivity::class.java))
            finish()
            return
        }

        binding.btnLogin.setOnClickListener {
            val login = binding.etLogin.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (login.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введите логин и пароль", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val passwordHash = password

            val userId = dbHelper.loginUser(login, passwordHash)

            if (userId != -1) {
                prefs.edit().putInt("current_user_id", userId).apply()
                startActivity(Intent(this, SemesterActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}