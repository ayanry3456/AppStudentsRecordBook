package ru.sablina.appstudentsrecordbook

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.data.Subject
import ru.sablina.appstudentsrecordbook.databinding.ActivityAddSubjectBinding
import ru.sablina.appstudentsrecordbook.utils.ThemeManager

class AddSubjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddSubjectBinding
    private lateinit var dbHelper: DatabaseHelper

    private var currentUserId: Int = -1
    private var editingSubjectId: Int = -1   // -1 = новый предмет, иначе редактируем
    private var currentSemester: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityAddSubjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        currentUserId = prefs.getInt("current_user_id", -1)

        editingSubjectId = intent.getIntExtra("subject_id", -1)
        currentSemester = intent.getIntExtra("semester", 1)

        if (editingSubjectId != -1) {
            binding.tvTitle.text = "Редактирование дисциплины"
            binding.btnDelete.visibility = android.view.View.VISIBLE
            loadSubjectForEditing()
        } else {
            binding.tvTitle.text = "Добавление дисциплины"
            binding.btnDelete.visibility = android.view.View.GONE
        }

        binding.rgGradeType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbExam -> {
                    binding.llGrade.visibility = View.VISIBLE
                    binding.llCreditResult.visibility = View.GONE
                    binding.llPracticeResult.visibility = View.GONE
                }
                R.id.rbCredit -> {
                    binding.llGrade.visibility = View.GONE
                    binding.llCreditResult.visibility = View.VISIBLE
                    binding.llPracticeResult.visibility = View.GONE
                }
                R.id.rbPractice -> {
                    binding.llGrade.visibility = View.GONE
                    binding.llCreditResult.visibility = View.GONE
                    binding.llPracticeResult.visibility = View.VISIBLE
                }
            }
        }

        binding.btnSave.setOnClickListener {
            saveSubject()
        }

        binding.btnDelete.setOnClickListener {
            deleteSubject()
        }
    }

    private fun loadSubjectForEditing() {
        val allSubjects = dbHelper.getSubjects(currentUserId, 1) + dbHelper.getSubjects(currentUserId, 2)
        val subject = allSubjects.find { it.id == editingSubjectId }

        if (subject != null) {
            binding.etName.setText(subject.name)
            binding.etTeacher.setText(subject.teacher)
            currentSemester = subject.semester

            if (subject.gradeType == "экзамен") {
                binding.rbExam.isChecked = true
                when (subject.grade) {
                    "5" -> binding.grade5.isChecked = true
                    "4" -> binding.grade4.isChecked = true
                    "3" -> binding.grade3.isChecked = true
                    "2" -> binding.grade2.isChecked = true
                }
            } else {
                binding.rbCredit.isChecked = true
                when (subject.grade) {
                    "Зачтено" -> binding.creditPassed.isChecked = true
                    "Не зачтено" -> binding.creditFailed.isChecked = true
                }
            }
        }
    }

    private fun saveSubject() {
        val name = binding.etName.text.toString().trim()
        val teacher = binding.etTeacher.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(this, "Введите название дисциплины", Toast.LENGTH_SHORT).show()
            return
        }
        if (teacher.isEmpty()) {
            Toast.makeText(this, "Введите преподавателя", Toast.LENGTH_SHORT).show()
            return
        }

        val gradeType = when {
            binding.rbExam.isChecked -> "экзамен"
            binding.rbCredit.isChecked -> "зачёт"
            binding.rbPractice.isChecked -> "практика"
            else -> {
                Toast.makeText(this, "Выберите тип аттестации", Toast.LENGTH_SHORT).show()
                return
            }
        }

        var grade = ""

        when {
            gradeType == "экзамен" -> {
                grade = when {
                    binding.grade5.isChecked -> "5"
                    binding.grade4.isChecked -> "4"
                    binding.grade3.isChecked -> "3"
                    binding.grade2.isChecked -> "2"
                    else -> {
                        Toast.makeText(this, "Выберите оценку", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
            }
            gradeType == "зачёт" -> {
                grade = when {
                    binding.creditPassed.isChecked -> "Зачтено"
                    binding.creditFailed.isChecked -> "Не зачтено"
                    else -> {
                        Toast.makeText(this, "Выберите результат зачёта", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
            }
            gradeType == "практика" -> {
                grade = when {
                    binding.practiceGrade5.isChecked -> "5"
                    binding.practiceGrade4.isChecked -> "4"
                    binding.practiceGrade3.isChecked -> "3"
                    binding.practiceGrade2.isChecked -> "2"
                    binding.practicePassed.isChecked -> "Зачтено"
                    binding.practiceFailed.isChecked -> "Не зачтено"
                    else -> {
                        Toast.makeText(this, "Выберите результат практики", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
            }
        }

        val subject = Subject(
            id = if (editingSubjectId != -1) editingSubjectId else 0,
            userId = currentUserId,
            semester = currentSemester,
            name = name,
            teacher = teacher,
            gradeType = gradeType,
            grade = grade
        )

        val success = if (editingSubjectId != -1) {
            dbHelper.updateSubject(subject)
        } else {
            dbHelper.addSubject(subject)
        }

        if (success) {
            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Ошибка при сохранении", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteSubject() {
        AlertDialog.Builder(this)
            .setTitle("Удаление")
            .setMessage("Вы уверены, что хотите удалить этот предмет?")
            .setPositiveButton("Да") { _, _ ->
                val success = dbHelper.deleteSubject(editingSubjectId)
                if (success) {
                    Toast.makeText(this, "Предмет удалён", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Ошибка при удалении", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Нет", null)
            .show()
    }
}