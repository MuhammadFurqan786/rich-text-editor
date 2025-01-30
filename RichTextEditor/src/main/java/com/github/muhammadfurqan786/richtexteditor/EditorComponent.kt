package com.github.muhammadfurqan786.richtexteditor

import android.view.View
import com.scraperrs.halagaty.utils.richtexteditor.components.ComponentsWrapper
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorContent
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorType
import com.scraperrs.halagaty.utils.richtexteditor.models.Node
import org.jsoup.nodes.Element

abstract class EditorComponent(private val editorCore: EditorCore) {
    protected var componentsWrapper: ComponentsWrapper? = null
    abstract fun getContent(view: View?): Node?
    abstract fun getContentAsHTML(node: Node?, content: EditorContent?): String?
    abstract fun renderEditorFromState(node: Node?, content: EditorContent?)
    abstract fun buildNodeFromHTML(element: Element?): Node?
    abstract fun init(componentsWrapper: ComponentsWrapper?)

    protected fun getNodeInstance(view: View?): Node {
        val node: Node = Node()
        val type: EditorType? = editorCore.getControlType(view)
        node.type = type
        node.content = ArrayList<String>()
        return node
    }

    protected fun getNodeInstance(type: EditorType): Node {
        val node: Node = Node()
        node.type = type
        node.content = ArrayList<String>()
        return node
    }
}