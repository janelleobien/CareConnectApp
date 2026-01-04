package com.example.softeng

import android.content.Context
import android.content.res.Configuration

object TextScaleUtils {
    private const val PREF_NAME = "app_preferences"
    private const val KEY_TEXT_SCALE = "text_scale"
    private const val DEFAULT_SCALE = 1.0f

    fun saveTextScale(context: Context, scale: Float) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putFloat(KEY_TEXT_SCALE, scale).apply()
    }

    fun getTextScale(context: Context): Float {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_TEXT_SCALE, DEFAULT_SCALE)
    }

    fun applyTextScale(context: Context): Context {
        val scale = getTextScale(context)
        val configuration = context.resources.configuration
        configuration.fontScale = scale
        return context.createConfigurationContext(configuration)
    }
}
