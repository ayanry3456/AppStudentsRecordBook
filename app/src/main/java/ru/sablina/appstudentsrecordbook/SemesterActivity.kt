package ru.sablina.appstudentsrecordbook

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.databinding.ActivitySemesterBinding
import ru.sablina.appstudentsrecordbook.utils.ThemeManager

class SemesterActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySemesterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivitySemesterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSemester1.setOnClickListener {
            openSubjectsActivity(1)
        }

        binding.btnSemester2.setOnClickListener {
            openSubjectsActivity(2)
        }

        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun openSubjectsActivity(semester: Int) {
        val intent = Intent(this, SubjectsActivity::class.java)
        intent.putExtra("semester", semester)
        startActivity(intent)
    }
}