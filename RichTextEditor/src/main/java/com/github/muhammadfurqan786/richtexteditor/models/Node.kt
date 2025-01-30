package com.scraperrs.halagaty.utils.richtexteditor.models

class Node {
    var type: EditorType? = null
    var content: ArrayList<String>? = null
    var contentStyles: List<EditorTextStyle>? = null
    var textSettings: TextSettings? = null
    var childs: ArrayList<Node>? = null
    var macroSettings: Map<String, Any>? = null
}
