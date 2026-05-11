package ru.sablina.appstudentsrecordbook

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ru.sablina.appstudentsrecordbook.adapter.SubjectsAdapter
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.databinding.ActivitySubjectsBinding
import ru.sablina.appstudentsrecordbook.utils.ThemeManager

class SubjectsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySubjectsBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: SubjectsAdapter
    private lateinit var userRole: String

    private var currentUserId: Int = -1
    private var currentSemester: Int = 1
    private var selectedSubjectId: Int = -1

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

        userRole = dbHelper.getUserRole(currentUserId)

        if (userRole == "teacher") {
            adapter = SubjectsAdapter(emptyList()) { subject ->
                val intent = Intent(this, AddSubjectActivity::class.java)
                intent.putExtra("subject_id", subject.id)
                startActivity(intent)
            }
        } else {
            adapter = SubjectsAdapter(emptyList()) { _ ->
            }
        }

        binding.rvSubjects.layoutManager = LinearLayoutManager(this)
        binding.rvSubjects.adapter = adapter

        loadSubjects()
        setupButtonsVisibility()

        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnAdd.setOnClickListener {
            val intent = Intent(this, AddSubjectActivity::class.java)
            intent.putExtra("semester", currentSemester)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadSubjects()
        selectedSubjectId = -1
    }

    private fun loadSubjects() {
        val subjects = dbHelper.getAllSubjectsForSemester(currentSemester)
        adapter.updateList(subjects)

        if (subjects.isEmpty()) {
            Toast.makeText(this, "Пока нет дисциплин, добавьте первую", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupButtonsVisibility() {
        if (userRole == "teacher") {
            binding.btnAdd.visibility = View.VISIBLE
        } else {
            binding.btnAdd.visibility = View.GONE
        }
    }

    private fun showDeleteConfirmationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Удаление предмета")
            .setMessage("Вы уверены, что хотите удалить этот предмет?")
            .setPositiveButton("Удалить") { _, _ ->
                deleteSelectedSubject()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun deleteSelectedSubject() {
        val success = dbHelper.deleteSubject(selectedSubjectId)
        if (success) {
            Toast.makeText(this, "Предмет удалён", Toast.LENGTH_SHORT).show()
            selectedSubjectId = -1
            loadSubjects()
        } else {
            Toast.makeText(this, "Ошибка при удалении", Toast.LENGTH_SHORT).show()
        }
    }

    fun setSelectedSubject(subjectId: Int) {
        selectedSubjectId = subjectId
    }
}