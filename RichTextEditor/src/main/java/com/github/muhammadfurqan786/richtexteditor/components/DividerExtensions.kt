package com.scraperrs.halagaty.utils.richtexteditor.components

import android.app.Activity
import android.content.Context
import android.view.MotionEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.scraperrs.halagaty.R
import com.github.muhammadfurqan786.richtexteditor.EditorComponent
import com.github.muhammadfurqan786.richtexteditor.EditorCore
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorContent
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorType
import com.scraperrs.halagaty.utils.richtexteditor.models.Node
import com.scraperrs.halagaty.utils.richtexteditor.models.RenderType
import org.jsoup.nodes.Element


class DividerExtensions(editorCore: EditorCore) : EditorComponent(editorCore) {
    private var dividerLayout: Int = R.layout.tmpl_divider_layout
    var editorCore: EditorCore = editorCore

    override fun getContent(view: View?): Node {
        val node: Node = this.getNodeInstance(view)
        return node
    }

    override fun getContentAsHTML(node: Node?, content: EditorContent?): String? {
        return componentsWrapper?.getHtmlExtensions()?.getTemplateHtml(EditorType.hr)
    }

    override fun renderEditorFromState(node: Node?, content: EditorContent?) {
        if (content != null) {
            content.nodes?.let { insertDivider(it.indexOf(node)) }
        }
    }

    override fun buildNodeFromHTML(element: Element?): Node? {
        val count: Int = editorCore.childCount
        insertDivider(count)
        return null
    }

    override fun init(componentsWrapper: ComponentsWrapper?) {
        this.componentsWrapper = componentsWrapper
    }

    fun setDividerLayout(layout: Int) {
        this.dividerLayout = layout
    }

    fun insertDivider(index: Int) {
        var index = index
        val view =
            (editorCore.context as Activity).layoutInflater.inflate(this.dividerLayout, null)
        view.tag = editorCore.createTag(EditorType.hr)
        if (index == -1) {
            index = editorCore.determineIndex(EditorType.hr)!!
        }
        if (index == 0) {
            Toast.makeText(
                editorCore.getContext(),
                "divider cannot be inserted on line zero",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        editorCore.parentView?.addView(view, index)

        if (editorCore.renderType === RenderType.Editor) {
            if (editorCore.getControlType(
                    editorCore.parentView?.getChildAt(index + 1)
                ) === EditorType.INPUT
            ) {
                val customEditText = editorCore.getChildAt(index + 1) as CustomEditText
                componentsWrapper?.getInputExtensions()?.removeFocus(customEditText)
            }
            view.setOnTouchListener(object : View.OnTouchListener {
                override fun onTouch(view: View, event: MotionEvent): Boolean {
                    if (event.action == MotionEvent.ACTION_UP) {
                        val paddingTop = view.paddingTop
                        val paddingBottom = view.paddingBottom
                        val height = view.height
                        if (event.getY() < paddingTop) {
                            editorCore.___onViewTouched(
                                0,
                                editorCore.parentView!!.indexOfChild(view)
                            )
                        } else if (event.getY() > height - paddingBottom) {
                            editorCore.___onViewTouched(
                                1,
                                editorCore.parentView!!.indexOfChild(view)
                            )
                        }
                        return false
                    }
                    return true
                }
            })

            val focus: View? = editorCore.activity.currentFocus
            if (focus != null) {
                val imm = editorCore.activity
                    .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(view.windowToken, 0)

                if (focus is CustomEditText) {
                    val editText = focus as CustomEditText
                    editText.clearFocus()
                    editorCore.parentView?.requestFocus()
                }
            }
        }
    }

    fun deleteHr(indexOfDeleteItem: Int): Boolean {
        val view: View = editorCore.parentView!!.getChildAt(indexOfDeleteItem)
        if (view == null || editorCore.getControlType(view) === EditorType.hr) {
            editorCore.parentView!!.removeView(view)
            return true
        }
        return false
    }

    fun removeAllDividersBetweenDeletedAndFocusNext(indexOfDeleteItem: Int, nextFocusIndex: Int) {
        for (i in nextFocusIndex until indexOfDeleteItem) {
            if (editorCore.getControlType(
                    editorCore.parentView!!.getChildAt(i)
                ) === EditorType.hr
            ) {
                editorCore.parentView!!.removeViewAt(i)
            }
        }
    }
}