package ru.sablina.appstudentsrecordbook

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.data.DatabaseHelper
import ru.sablina.appstudentsrecordbook.data.Subject
import ru.sablina.appstudentsrecordbook.databinding.ActivityStatsBinding
import ru.sablina.appstudentsrecordbook.utils.ThemeManager

class StatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStatsBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        binding = ActivityStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        loadStatistics()

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun loadStatistics() {
        val subjects1 = dbHelper.getAllSubjectsForSemester(1)
        val subjects2 = dbHelper.getAllSubjectsForSemester(2)

        val avg1 = calculateAverage(subjects1)
        val avg2 = calculateAverage(subjects2)
        val allSubjects = subjects1 + subjects2
        val totalAvg = calculateAverage(allSubjects)

        binding.tvSemester1Count.text = "Предметов: ${subjects1.size}"
        binding.tvSemester1Avg.text = "Средний балл: ${String.format("%.2f", avg1)}"

        binding.tvSemester2Count.text = "Предметов: ${subjects2.size}"
        binding.tvSemester2Avg.text = "Средний балл: ${String.format("%.2f", avg2)}"

        binding.tvTotalAvg.text = "Общий средний балл: ${String.format("%.2f", totalAvg)}"

        if (subjects1.isEmpty() && subjects2.isEmpty()) {
            binding.tvTotalAvg.text = "Нет данных. Добавьте предметы."
        }
    }

    private fun calculateAverage(subjects: List<Subject>): Double {
        if (subjects.isEmpty()) return 0.0

        val numericGrades = subjects.filter {
            it.grade == "5" || it.grade == "4" || it.grade == "3" || it.grade == "2"
        }

        if (numericGrades.isEmpty()) return 0.0

        val sum = numericGrades.sumOf { it.grade.toInt() }
        return sum.toDouble() / numericGrades.size
    }
}