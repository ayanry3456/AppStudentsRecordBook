package ru.sablina.appstudentsrecordbook

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.data.Subject
import ru.sablina.appstudentsrecordbook.databinding.ActivityGradeBinding
import android.view.View

class GradeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGradeBinding
    private lateinit var dbHelper: DatabaseHelper
    private var currentUserId: Int = -1
    private var currentSemester: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGradeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        currentUserId = prefs.getInt("current_user_id", -1)

        // Получаем семестр из Intent (по умолчанию 1)
        currentSemester = intent.getIntExtra("semester", 1)

        // Обработчик переключения типа аттестации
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
            saveGrade()
        }

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun saveGrade() {
        val subjectName = binding.etSubjectName.text.toString().trim()
        val teacherName = binding.etTeacher.text.toString().trim()

        if (subjectName.isEmpty()) {
            Toast.makeText(this, "Введите название предмета", Toast.LENGTH_SHORT).show()
            return
        }
        if (teacherName.isEmpty()) {
            Toast.makeText(this, "Введите ФИО преподавателя", Toast.LENGTH_SHORT).show()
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

        val grade = when {
            binding.rbExam.isChecked -> {
                when {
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
            binding.rbCredit.isChecked -> {
                when {
                    binding.creditPassed.isChecked -> "Зачтено"
                    binding.creditFailed.isChecked -> "Не зачтено"
                    else -> {
                        Toast.makeText(this, "Выберите результат зачёта", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
            }
            else -> { // практика
                when {
                    binding.practiceGrade5.isChecked -> "5"
                    binding.practiceGrade4.isChecked -> "4"
                    binding.practiceGrade3.isChecked -> "3"
                    binding.practiceGrade2.isChecked -> "2"
                    else -> {
                        Toast.makeText(this, "Выберите оценку за практику", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
            }
        }

        val subject = Subject(
            name = subjectName,
            teacher = teacherName,
            semester = currentSemester,
            gradeType = gradeType,
            grade = grade
        )

        val success = dbHelper.addSubject(subject)

        if (success) {
            Toast.makeText(this, "Оценка сохранена!", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Ошибка при сохранении", Toast.LENGTH_SHORT).show()
        }
    }
}