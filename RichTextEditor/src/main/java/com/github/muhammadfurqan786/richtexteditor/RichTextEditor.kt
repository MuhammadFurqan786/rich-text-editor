package com.github.muhammadfurqan786.richtexteditor

import android.content.Context
import android.graphics.Bitmap
import android.text.Editable
import android.util.AttributeSet
import android.view.KeyEvent
import android.view.View
import com.scraperrs.halagaty.utils.richtexteditor.components.CustomEditText
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorContent
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorTextStyle
import com.scraperrs.halagaty.utils.richtexteditor.models.RenderType

class RichTextEditor(context: Context, attrs: AttributeSet) : EditorCore(context, attrs) {

    init {
        editorListener = null
    }

    var h1TextSize: Int
        get() = inputExtensions?.h1TextSize ?: 0
        set(value) {
            inputExtensions?.h1TextSize = value
        }

    var h2TextSize: Int
        get() = inputExtensions?.h2TextSize ?: 0
        set(value) {
            inputExtensions?.h2TextSize = value
        }

    var h3TextSize: Int
        get() = inputExtensions?.h3TextSize ?: 0
        set(value) {
            inputExtensions?.h3TextSize = value
        }

    var contentTypeface: Map<Int, String>?
        get() = inputExtensions?.contentTypeface
        set(value) {
            inputExtensions?.contentTypeface = value
        }

    var headingTypeface: Map<Int, String>?
        get() = inputExtensions?.headingTypeface
        set(value) {
            inputExtensions?.headingTypeface = value
        }

    val contentAsHTML: String
        get() = hTMLContent




    override fun getContentAsSerialized(state: EditorContent?): String? = super.getContentAsSerialized(state)

    override fun getContentDeserialized(EditorContentSerialized: String?): EditorContent =
        super.getContentDeserialized(EditorContentSerialized)

    fun getContentAsHTML(content: EditorContent): String = getHTMLContent(content)

    fun getContentAsHTML(editorContentAsSerialized: String?): String = getHTMLContent(editorContentAsSerialized)

    fun render(state: EditorContent) = super.renderEditor(state)

    fun render(htmlString: String) = renderEditorFromHtml(htmlString)

    fun render() {
        if (renderType == RenderType.Editor) {
            inputExtensions?.insertEditText(0, placeHolder, "")
        }
    }

    public override fun clearAllContents() {
        super.clearAllContents()
        if (renderType == RenderType.Editor) {
            inputExtensions?.insertEditText(0, placeHolder, "")
        }
    }

    fun setNormalTextSize(size: Int) {
        inputExtensions?.normalTextSize = size
    }

    fun setEditorTextColor(color: String) {
        inputExtensions?.defaultTextColor = color
    }

    fun updateTextStyle(style: EditorTextStyle?) {
        style?.let { inputExtensions?.UpdateTextStyle(it, null) }
    }

    fun updateTextColor(color: String) {
        inputExtensions?.updateTextColor(color, null)
    }

    fun insertLink(link: String ) {
        inputExtensions?.insertLink(link)
    }
    fun insertLink() {
        inputExtensions!!.insertLink()
    }


    fun appendText(text: Editable?) {
        inputExtensions?.appendText(text)
    }

    fun setDividerLayout(layout: Int) {
        dividerExtensions?.setDividerLayout(layout)
    }

    fun insertDivider() {
        dividerExtensions?.insertDivider(-1)
    }

    fun setEditorImageLayout(layout: Int) {
        imageExtensions?.setEditorImageLayout(layout)
    }

    fun openImagePicker() {
        imageExtensions?.openImageGallery()
    }

    fun insertImage(bitmap: Bitmap?) {
        imageExtensions?.insertImage(bitmap, "", -1, null, true)
    }

    fun onImageUploadComplete(url: String, imageId: String?) {
        imageExtensions?.onPostUpload(url, imageId)
    }

    fun onImageUploadFailed(imageId: String?) {
        imageExtensions?.onPostUpload("", imageId)
    }

    fun setListItemLayout(layout: Int) {
        listItemExtensions?.setListItemTemplate(layout)
    }

    fun insertList(isOrdered: Boolean) {
        listItemExtensions?.insertlist(isOrdered)
    }

    override fun onKey(v: View?, keyCode: Int, event: KeyEvent?, editText: CustomEditText): Boolean {
        val onKeyHandled = super.onKey(v, keyCode, event, editText)
        if (parentChildCount == 0) render()
        return onKeyHandled
    }

    fun setLineSpacing(lineSpacing: Float) {
        inputExtensions?.setLineSpacing(lineSpacing)
    }

    fun setListItemLineSpacing(lineSpacing: Float) {
        listItemExtensions?.setLineSpacing(lineSpacing)
    }

    fun insertMacro(name: String, view: View, settings: Map<String, Any>?) {
        macroExtensions?.insertMacro(name, view, settings, -1)
    }
}
