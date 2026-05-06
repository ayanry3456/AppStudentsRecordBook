package ru.sablina.appstudentsrecordbook

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ru.sablina.appstudentsrecordbook.adapter.SubjectsAdapter
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.data.Subject
import ru.sablina.appstudentsrecordbook.databinding.ActivitySubjectsBinding
import ru.sablina.appstudentsrecordbook.utils.ThemeManager

class SubjectsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubjectsBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: SubjectsAdapter

    private var currentUserId: Int = -1
    private var currentSemester: Int = 1
    private var subjectsList: List<Subject> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivitySubjectsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentSemester = intent.getIntExtra("semester", 1)
        binding.tvSemesterTitle.text = "${currentSemester} семестр"
        dbHelper = DatabaseHelper(this)

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        currentUserId = prefs.getInt("current_user_id", -1)

        if (currentUserId == -1) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }
        setupRecyclerView()
        loadSubjects()
        setupButtons()
    }

    override fun onResume() {
        super.onResume()
        loadSubjects()
    }

    private fun setupRecyclerView() {

        adapter = SubjectsAdapter(emptyList()) { subject ->
            val intent = Intent(this, AddSubjectActivity::class.java)
            intent.putExtra("subject_id", subject.id)
            startActivity(intent)
        }
        binding.rvSubjects.layoutManager = LinearLayoutManager(this)
        binding.rvSubjects.adapter = adapter
    }

    private fun loadSubjects() {
        subjectsList = dbHelper.getSubjects(currentUserId, currentSemester)
        adapter.updateList(subjectsList)
        if (subjectsList.isEmpty()) {
            Toast.makeText(this, "Пока нет дисциплин, добавьте первую", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAdd.setOnClickListener {
            val intent = Intent(this, AddSubjectActivity::class.java)
            intent.putExtra("semester", currentSemester)  // Передаём текущий семестр
            startActivity(intent)
        }

        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }
    }
}