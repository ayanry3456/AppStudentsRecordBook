package ru.sablina.appstudentsrecordbook

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.databinding.ActivitySettingsBinding
import ru.sablina.appstudentsrecordbook.utils.ThemeManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupThemeSpinner()
        val versionName = try {
            packageManager.getPackageInfo(packageName, 0).versionName
        } catch (e: Exception) {
            "1.0"
        }
        binding.tvAppVersion.text = "Версия $versionName"
        binding.tvSdkVersion.text = "Android ${Build.VERSION.SDK_INT}"
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Кнопка "Выйти из аккаунта"
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun setupThemeSpinner() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val currentTheme = prefs.getInt("app_theme", 0)

        val themes = arrayOf("Синяя (стандартная)", "Тёмная", "Светлая")

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, themes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.spinnerTheme.adapter = adapter
        binding.spinnerTheme.setSelection(currentTheme)

        binding.spinnerTheme.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                if (position != currentTheme) {
                    ThemeManager.saveTheme(this@SettingsActivity, position)
                    Toast.makeText(this@SettingsActivity, "Тема изменится при следующем открытии", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Выход из аккаунта")
            .setMessage("Вы уверены, что хотите выйти? Все данные останутся сохранёнными.")
            .setPositiveButton("Выйти") { _, _ ->
                logout()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun logout() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        prefs.edit().remove("current_user_id").apply()

        Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}