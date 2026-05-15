package ru.sablina.appstudentsrecordbook

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.data.Subject
import ru.sablina.appstudentsrecordbook.databinding.ActivityAddSubjectBinding

class AddSubjectActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddSubjectBinding
    private lateinit var dbHelper: DatabaseHelper

    private var editingSubjectId: Int = -1
    private var currentSemester: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddSubjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        editingSubjectId = intent.getIntExtra("subject_id", -1)
        currentSemester = intent.getIntExtra("semester", 1)

        if (editingSubjectId != -1) {
            loadSubjectForEditing()
            binding.tvTitle.text = "Редактирование дисциплины"
            binding.btnDelete.visibility = View.VISIBLE
        } else {
            binding.tvTitle.text = "Добавление дисциплины"
            binding.btnDelete.visibility = View.GONE
        }

        // Обработчик переключения типа аттестации
        binding.rgGradeType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbExam -> {
                    binding.llGrade.visibility = View.VISIBLE
                    binding.llCreditResult.visibility = View.GONE
                    binding.llPracticeResult.visibility = View.GONE
                    binding.llCourseWorkResult.visibility = View.GONE
                }
                R.id.rbCredit -> {
                    binding.llGrade.visibility = View.GONE
                    binding.llCreditResult.visibility = View.VISIBLE
                    binding.llPracticeResult.visibility = View.GONE
                    binding.llCourseWorkResult.visibility = View.GONE
                }
                R.id.rbPractice -> {
                    binding.llGrade.visibility = View.GONE
                    binding.llCreditResult.visibility = View.GONE
                    binding.llPracticeResult.visibility = View.VISIBLE
                    binding.llCourseWorkResult.visibility = View.GONE
                }
                R.id.rbCourseWork -> {
                    binding.llGrade.visibility = View.GONE
                    binding.llCreditResult.visibility = View.GONE
                    binding.llPracticeResult.visibility = View.GONE
                    binding.llCourseWorkResult.visibility = View.VISIBLE
                }
            }
        }

        binding.btnSave.setOnClickListener {
            saveSubject()
        }

        binding.btnDelete.setOnClickListener {
            deleteSubject()
        }
        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadSubjectForEditing() {
        val subject = dbHelper.getSubjectById(editingSubjectId)
        if (subject != null) {
            binding.etName.setText(subject.name)
            binding.etTeacher.setText(subject.teacher)
            currentSemester = subject.semester

            when (subject.gradeType) {
                "экзамен" -> {
                    binding.rbExam.isChecked = true
                    when (subject.grade) {
                        "5" -> binding.grade5.isChecked = true
                        "4" -> binding.grade4.isChecked = true
                        "3" -> binding.grade3.isChecked = true
                        "2" -> binding.grade2.isChecked = true
                    }
                }
                "зачёт" -> {
                    binding.rbCredit.isChecked = true
                    when (subject.grade) {
                        "Зачтено" -> binding.creditPassed.isChecked = true
                        "Не зачтено" -> binding.creditFailed.isChecked = true
                    }
                }
                "практика" -> {
                    binding.rbPractice.isChecked = true
                    when (subject.grade) {
                        "5" -> binding.practiceGrade5.isChecked = true
                        "4" -> binding.practiceGrade4.isChecked = true
                        "3" -> binding.practiceGrade3.isChecked = true
                        "2" -> binding.practiceGrade2.isChecked = true
                    }
                }
                "курсовой проект" -> {
                    binding.rbCourseWork.isChecked = true
                    when (subject.grade) {
                        "5" -> binding.courseWorkGrade5.isChecked = true
                        "4" -> binding.courseWorkGrade4.isChecked = true
                        "3" -> binding.courseWorkGrade3.isChecked = true
                        "2" -> binding.courseWorkGrade2.isChecked = true
                    }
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
            binding.rbCourseWork.isChecked -> "курсовой проект"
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
            binding.rbPractice.isChecked -> {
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
            else -> {
                when {
                    binding.courseWorkGrade5.isChecked -> "5"
                    binding.courseWorkGrade4.isChecked -> "4"
                    binding.courseWorkGrade3.isChecked -> "3"
                    binding.courseWorkGrade2.isChecked -> "2"
                    else -> {
                        Toast.makeText(this, "Выберите оценку за курсовой проект", Toast.LENGTH_SHORT).show()
                        return
                    }
                }
            }
        }

        val subject = Subject(
            id = if (editingSubjectId != -1) editingSubjectId else 0,
            name = name,
            teacher = teacher,
            semester = currentSemester,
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