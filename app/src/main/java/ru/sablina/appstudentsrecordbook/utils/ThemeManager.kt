package ru.sablina.appstudentsrecordbook.utils

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import ru.sablina.appstudentsrecordbook.R

object  ThemeManager {

    private const val THEME_BLUE = 0
    private const val THEME_DARK = 1
    private const val THEME_LIGHT = 2
    private const val PREF_THEME = "app_theme"

    fun applyTheme(context: Context) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        val theme = prefs.getInt(PREF_THEME, THEME_BLUE)

        when (theme) {
            THEME_BLUE -> (context as AppCompatActivity).setTheme(R.style.Theme_Blue)
            THEME_DARK -> (context as AppCompatActivity).setTheme(R.style.Theme_Dark)
            THEME_LIGHT -> (context as AppCompatActivity).setTheme(R.style.Theme_Light)
        }
    }
    fun saveTheme(context: Context, theme: Int) {
        val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        prefs.edit().putInt(PREF_THEME, theme).apply()
    }
}