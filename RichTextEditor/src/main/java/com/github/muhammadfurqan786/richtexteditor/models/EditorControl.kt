package com.scraperrs.halagaty.utils.richtexteditor.models

class EditorControl {
    var Type: EditorType? = null
    var path: String? = null
    var Cords: String? = null
    var textSettings: TextSettings? = null
    var editorTextStyles: List<EditorTextStyle>? = null
    var macroSettings: Map<String, Any>? = null
    var macroName: String? = null
}
