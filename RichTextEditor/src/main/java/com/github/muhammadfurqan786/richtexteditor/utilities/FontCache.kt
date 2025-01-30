package com.scraperrs.halagaty.utils.richtexteditor.utilities

import android.content.Context
import android.graphics.Typeface
import java.util.Hashtable


object FontCache {
    private val fontCache = Hashtable<String, Typeface?>()

    fun get(name: String, context: Context): Typeface? {
        var tf = fontCache[name]
        if (tf == null) {
            try {
                tf = Typeface.createFromAsset(context.assets, name)
            } catch (e: Exception) {
                return null
            }
            fontCache[name] = tf
        }
        return tf
    }
}
