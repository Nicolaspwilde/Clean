package com.example.pomodorotimerfornothing

import android.content.Context
import android.util.Log

/**
 * Service to control Nothing Phone Glyph lights
 * Works on Nothing Phone 2 and 2a
 */
class NothingGlyphService(private val context: Context) {
    companion object {
        private const val TAG = "NothingGlyphService"
        private const val NOTHING_GLYPH_PACKAGE = "com.nothing.glyph"
    }
    
    private var glyphInterface: Any? = null
    
    init {
        try {
            // Try to get Nothing Glyph service via reflection
            val glyphManagerClass = Class.forName("com.nothing.glyph.GlyphManager")
            val getInstanceMethod = glyphManagerClass.getMethod("getInstance", Context::class.java)
            glyphInterface = getInstanceMethod.invoke(null, context)
        } catch (e: Exception) {
            Log.d(TAG, "Nothing Phone Glyph API not available: ${e.message}")
        }
    }
    
    fun isAvailable(): Boolean = glyphInterface != null
    
    fun setProgress(progress: Float) {
        if (!isAvailable()) return
        
        try {
            // Set glyph progress (0.0 to 1.0)
            val setProgressMethod = glyphInterface?.javaClass?.getMethod("setProgress", Float::class.java)
            setProgressMethod?.invoke(glyphInterface, progress.coerceIn(0f, 1f))
        } catch (e: Exception) {
            Log.d(TAG, "Failed to set glyph progress: ${e.message}")
        }
    }
    
    fun stop() {
        if (!isAvailable()) return
        
        try {
            val stopMethod = glyphInterface?.javaClass?.getMethod("stop")
            stopMethod?.invoke(glyphInterface)
        } catch (e: Exception) {
            Log.d(TAG, "Failed to stop glyph: ${e.message}")
        }
    }
}

