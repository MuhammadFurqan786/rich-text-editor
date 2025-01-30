package com.github.muhammadfurqan786.richtexteditor

import android.content.Context
import android.content.res.Resources
import android.view.View
import android.widget.LinearLayout
import com.google.gson.Gson
import com.scraperrs.halagaty.utils.richtexteditor.models.RenderType

class EditorSettings(var context: Context) {
    var placeHolder: String? = null
    var autoFocus: Boolean = true
    var serialRenderInProgress: Boolean = false
    var parentView: LinearLayout? = null
    var renderType: RenderType? = null
    var resources: Resources = context.resources
    var activeView: View? = null
    var gson: Gson = Gson()
    var stateFresh: Boolean = true

    companion object {
        fun init(context: Context, editorCore: EditorCore?): EditorSettings {
            val editorSettings = EditorSettings(context)
            editorSettings.parentView = editorCore
            return editorSettings
        }
    }
}