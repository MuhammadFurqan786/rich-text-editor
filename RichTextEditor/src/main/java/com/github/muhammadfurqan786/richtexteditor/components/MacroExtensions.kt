package com.scraperrs.halagaty.utils.richtexteditor.components

import android.app.Activity
import android.graphics.Color
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.scraperrs.halagaty.R
import com.github.muhammadfurqan786.richtexteditor.EditorComponent
import com.github.muhammadfurqan786.richtexteditor.EditorCore
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorContent
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorControl
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorType
import com.scraperrs.halagaty.utils.richtexteditor.models.Node
import com.scraperrs.halagaty.utils.richtexteditor.models.RenderType
import com.scraperrs.halagaty.utils.richtexteditor.utilities.Utilities
import org.jsoup.nodes.Element
import java.util.Locale

class MacroExtensions(private val editorCore: EditorCore) : EditorComponent(editorCore) {

    fun insertMacro(name: String, view: View, settings: Map<String, Any>? = null, index: Int = -1) {
        val frameLayout = FrameLayout(editorCore.context).apply {
            addView(view)
        }

        val overlay = createOverlay(frameLayout)
        frameLayout.addView(overlay)

        val control = editorCore.createTag(EditorType.macro).apply {
            macroSettings = settings
            macroName = name
        }

        val insertionIndex = if (index == -1) editorCore.determineIndex(EditorType.macro) else index
        frameLayout.tag = control
        if (insertionIndex != null) {
            editorCore.parentView?.addView(frameLayout, insertionIndex)
        }

        if (editorCore.renderType == RenderType.Renderer) return

        view.setOnTouchListener { _, event ->
            handleTouchEvents(event, view, overlay, frameLayout)
        }

        frameLayout.setOnFocusChangeListener { _, hasFocus ->
            overlay.visibility = if (hasFocus) View.VISIBLE else View.GONE
        }
    }

    private fun createOverlay(frameLayout: FrameLayout): FrameLayout {
        val overlay = FrameLayout(frameLayout.context).apply {
            visibility = View.GONE
            setPadding(0, 0, 20, 0)
            setBackgroundColor(Color.argb(50, 0, 0, 0))
        }

        val closeButton = ImageView(overlay.context).apply {
            layoutParams = FrameLayout.LayoutParams(
                Utilities.dpToPx(context, 40f),
                Utilities.dpToPx(context, 40f)
            ).apply {
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
            }
            setImageResource(R.drawable.ic_close_white_36dp)
            setOnClickListener { editorCore.parentView?.removeView(frameLayout) }
        }

        overlay.addView(closeButton)
        return overlay
    }

    private fun handleTouchEvents(event: MotionEvent, view: View, overlay: View, frameLayout: FrameLayout): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            val paddingTop = view.paddingTop
            val paddingBottom = view.paddingBottom
            val height = view.height

            when {
                event.y < paddingTop -> editorCore.parentView?.let { editorCore.___onViewTouched(0, it.indexOfChild(frameLayout)) }
                event.y > height - paddingBottom -> editorCore.parentView?.let { editorCore.___onViewTouched(1, it.indexOfChild(frameLayout)) }
                else -> overlay.visibility = if (overlay.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
            return false
        }
        return true
    }

    override fun getContent(view: View?): Node {
        val node = getNodeInstance(view)
        val macroTag = view?.tag as? EditorControl
        macroTag?.macroName?.let { node.content?.add(it) }
        node.macroSettings = macroTag?.macroSettings
        return node
    }

    override fun getContentAsHTML(node: Node?, content: EditorContent?): String? {
        return node?.content?.firstOrNull()?.let { macroName ->
            node.macroSettings?.let { macroSettings ->
                getAsHtml(macroName, macroSettings)
            }
        }
    }

    private fun getAsHtml(name: String, macroSettings: Map<String, Any>): String {
        val template = "<${"$"}tag data-tag=\"macro\" ${"$"}settings></${"$"}tag>"
            .replace("${"$"}tag", name)
        val dataTags = macroSettings.entries.joinToString(" ") { (key, value) ->
            val dataKey = if (key.startsWith("data-")) key else "data-$key"
            "$dataKey=\"$value\""
        }
        return template.replace("${"$"}settings", dataTags)
    }

    override fun renderEditorFromState(node: Node?, content: EditorContent?) {
        val index = editorCore.childCount
        val view = editorCore.editorListener?.onRenderMacro(node?.content?.get(0), node?.macroSettings, index)
            ?: node?.content?.get(0)?.let { macroName ->
                node.macroSettings?.let { macroSettings ->
                    getEmptyMacro(macroName, macroSettings)
                }
            }

        view?.let { insertMacro(node?.content?.get(0) ?: "", it, node?.macroSettings, index) }
    }

    private fun getEmptyMacro(name: String, macroSettings: Map<String, Any>): View {
        val layout = (editorCore.context as Activity).layoutInflater.inflate(R.layout.default_macro, null)
        layout.findViewById<TextView>(R.id.txtMessage).text = "Unhandled macro \"$name\""
        return layout
    }

    override fun buildNodeFromHTML(element: Element?): Node? {
        val tag = element?.tagName()?.lowercase(Locale.ROOT) ?: return null
        val node = getNodeInstance(EditorType.macro).apply {
            content?.add(tag)
            macroSettings = element.attributes().asList().associate { it.key to it.value }
        }

        val index = editorCore.childCount
        val view = editorCore.editorListener?.onRenderMacro(tag, node.macroSettings, index)
            ?: node.content?.get(0)?.let { macroName ->
                node.macroSettings?.let { macroSettings ->
                    getEmptyMacro(macroName, macroSettings)
                }
            }

        view?.let { insertMacro(tag, it, node.macroSettings, index) }
        return null
    }

    override fun init(componentsWrapper: ComponentsWrapper?) {
        this.componentsWrapper = componentsWrapper
    }
}
