package com.example.softeng

import android.content.Context
import androidx.appcompat.app.AppCompatActivity

open class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(TextScaleUtils.applyTextScale(newBase))
    }

    override fun onResume() {
        super.onResume()
        val storedScale = TextScaleUtils.getTextScale(this)
        val currentScale = resources.configuration.fontScale
        // Check if the stored scale differs significantly from the current configuration
        if (Math.abs(storedScale - currentScale) > 0.01f) {
            recreate()
        }
    }
}
