package com.scraperrs.halagaty.utils.richtexteditor.components

import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.text.Editable
import android.text.Html
import android.text.InputType
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.TextWatcher
import android.text.util.Linkify
import android.util.Log
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.view.ContextThemeWrapper
import androidx.core.content.ContextCompat
import com.scraperrs.halagaty.R
import com.github.muhammadfurqan786.richtexteditor.EditorComponent
import com.github.muhammadfurqan786.richtexteditor.EditorCore
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorContent
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorControl
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorTextStyle
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorType
import com.scraperrs.halagaty.utils.richtexteditor.models.HtmlTag
import com.scraperrs.halagaty.utils.richtexteditor.models.Node
import com.scraperrs.halagaty.utils.richtexteditor.models.Op
import com.scraperrs.halagaty.utils.richtexteditor.models.RenderType
import com.scraperrs.halagaty.utils.richtexteditor.models.TextSetting
import com.scraperrs.halagaty.utils.richtexteditor.models.TextSettings
import com.scraperrs.halagaty.utils.richtexteditor.utilities.FontCache
import com.scraperrs.halagaty.utils.richtexteditor.utilities.Utilities
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.select.Elements
import java.util.Locale
import java.util.regex.Pattern

class InputExtensions(editorCore: EditorCore) : EditorComponent(editorCore) {
    var defaultTextColor: String = "#000000"
    var h1TextSize: Int = 23
    var h2TextSize: Int = 20
    var h3TextSize: Int = 18
    var normalTextSize: Int = 16
    private var fontFace: Int = R.string.fontFamily__serif
    var editorCore: EditorCore = editorCore

    @JvmField
    var contentTypeface: Map<Int, String>? = null

    @JvmField
    var headingTypeface: Map<Int, String>? = null
    private var lineSpacing = -1f


    fun getFontFace(): String {
        return editorCore.context.resources.getString(fontFace)
    }

    fun setFontFace(fontFace: Int) {
        this.fontFace = fontFace
    }


    override fun getContent(view: View?): Node {
        val node: Node = this.getNodeInstance(view)
        val _text: EditText = view as EditText
        val tag: EditorControl = view.tag as EditorControl
        node.contentStyles = tag.editorTextStyles
        node.content?.add(Html.toHtml(_text.getText()))
        node.textSettings = tag.textSettings
        return node
    }

    override fun getContentAsHTML(node: Node?, content: EditorContent?): String? {
        val html = getInputHtml(node!!)
        return html
    }

    override fun renderEditorFromState(node: Node?, content: EditorContent?) {
        val text: String = node?.content!![0]
        val view = insertEditText(editorCore.childCount, editorCore.placeHolder, text)
        if (node != null) {
            applyTextSettings(node, view)
        }
    }

    override fun buildNodeFromHTML(element: Element?): Node? {
        val text: String
        val count: Int
        val tv: TextView
        val tag: HtmlTag? = element?.tagName()?.toLowerCase()?.let { HtmlTag.valueOf(it) }
        when (tag) {
            HtmlTag.h1, HtmlTag.h2, HtmlTag.h3 -> RenderHeader(tag, element)
            HtmlTag.p, HtmlTag.div -> {
                text = element.html().toString()
                count = editorCore.parentView!!.childCount
                tv = insertEditText(count, null, text)
                applyStyles(tv, element)
            }

            HtmlTag.blockquote -> {
                text = element?.html().toString()
                count = editorCore.parentView!!.childCount
                tv = insertEditText(count, null, text)
                UpdateTextStyle(EditorTextStyle.BLOCKQUOTE, tv)
                applyStyles(tv, element)
            }

            else -> {}
        }
        return null
    }

    override fun init(componentsWrapper: ComponentsWrapper?) {
        this.componentsWrapper = componentsWrapper
    }

    fun GetSanitizedHtml(text: CharSequence): CharSequence {
        val `__`: Spanned = Html.fromHtml(text.toString())
        val toReplace = noTrailingwhiteLines(`__`)
        return toReplace
    }

    fun setText(textView: TextView, text: CharSequence) {
        val toReplace = GetSanitizedHtml(text)
        textView.text = toReplace
    }


    private fun getNewTextView(text: CharSequence): TextView {
        val textView =
            TextView(ContextThemeWrapper(editorCore.context, R.style.WysiwygEditText))
        addEditableStyling(textView)
        val params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        textView.layoutParams = params
        if (!TextUtils.isEmpty(text)) {
            val `__`: Spanned = Html.fromHtml(text.toString())
            val toReplace = noTrailingwhiteLines(`__`)
            textView.text = toReplace
            Linkify.addLinks(textView, Linkify.ALL)
        }

        if (this.lineSpacing != -1f) {
            setLineSpacing(textView, this.lineSpacing)
        }
        return textView
    }

    fun setLineSpacing(textView: TextView, lineHeight: Float) {
        val fontHeight = textView.paint.getFontMetricsInt(null)
        textView.setLineSpacing(
            (Utilities.dpToPx(editorCore.getContext(), lineHeight) - fontHeight).toFloat(),
            1f
        )
    }

    fun getNewEditTextInst(hint: String?, text: CharSequence?): CustomEditText {
        val editText =
            CustomEditText(ContextThemeWrapper(editorCore.context, R.style.WysiwygEditText))
        addEditableStyling(editText)
        editText.setLayoutParams(
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )
        if (hint != null) {
            editText.setHint(hint)
        }
        if (text != null) {
            setText(editText, text)
        }

        /**
         * create tag for the editor
         */
        val editorTag: EditorControl = editorCore.createTag(EditorType.INPUT)
        editorTag.textSettings = TextSettings(this.defaultTextColor)
        editText.setTag(editorTag)
        editText.setBackgroundDrawable(
            ContextCompat.getDrawable(
                editorCore.context,
                R.drawable.invisible_edit_text
            )
        )
        editText.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
            editorCore.onKey(
                v,
                keyCode,
                event,
                editText
            )
        })
        editText.setOnFocusChangeListener(object : View.OnFocusChangeListener {
            override fun onFocusChange(v: View, hasFocus: Boolean) {
                if (!hasFocus) {
                    editText.clearFocus()
                } else {
                    editorCore.activeView = v
                }
            }
        })
        editText.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
            }

            override fun beforeTextChanged(
                s: CharSequence, start: Int, count: Int,
                after: Int
            ) {
            }

            override fun afterTextChanged(s: Editable) {
                var text = Html.toHtml(editText.getText())
                val tag: Any? = editText.getTag(R.id.control_tag)
                if (s.length == 0 && tag != null) editText.setHint(tag.toString())
                if (s.length > 0) {
                    /*
                     * if user had pressed enter, replace it with br
                     */
                    for (i in 0 until s.length) {
                        if (s.get(i) == '\n') {
                            val subChars: CharSequence = s.subSequence(0, i)
                            val ssb = SpannableStringBuilder(subChars)
                            text = Html.toHtml(ssb)
                            if (text.length > 0) setText(editText, text)


                            if (i + 1 == s.length) {
                                s.clear()
                            }

                            val index: Int = editorCore.parentView!!.indexOfChild(editText)
                            /* if the index was 0, set the placeholder to empty, behaviour happens when the user just press enter
                             */
                            if (index == 0) {
                                editText.setHint(null)
                                editText.setTag(R.id.control_tag, hint)
                            }
                            val position = index + 1
                            var newText: CharSequence? = null
                            val editable = SpannableStringBuilder()
                            val lastIndex: Int = s.length
                            val nextIndex = i + 1
                            if (nextIndex < lastIndex) {
                                newText = s.subSequence(nextIndex, lastIndex)
                                for (j in 0 until newText.length) {
                                    editable.append(newText[j])
                                    if (newText[j] == '\n') {
                                        editable.append('\n')
                                    }
                                }
                            }
                            insertEditText(position, hint, editable)
                            break
                        }
                    }
                }
                if (editorCore.editorListener != null) {
                    editorCore.editorListener!!.onTextChanged(editText, s)
                }
            }
        })
        if (this.lineSpacing != -1f) {
            setLineSpacing(editText, this.lineSpacing)
        }
        return editText
    }

    private fun isLastText(index: Int): Boolean {
        if (index == 0) return false
        val view: View = editorCore.parentView!!.getChildAt(index - 1)
        val type: EditorType? = editorCore.getControlType(view)
        return type === EditorType.INPUT
    }

    private fun addEditableStyling(editText: TextView) {
        editText.setTypeface(getTypeface(CONTENT, Typeface.NORMAL))
        editText.isFocusableInTouchMode = true
        editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, normalTextSize.toFloat())
        editText.setTextColor(Color.parseColor(this.defaultTextColor))
        editText.setPadding(0, 30, 0, 30)
    }


    fun insertEditText(position: Int, hint: String?, text: CharSequence): TextView {
        val nextHint: String? = if (isLastText(position)) null else editorCore.placeHolder
        if (editorCore.renderType === RenderType.Editor) {
            /**
             * when user press enter from first line without keyin anything, need to remove the placeholder from that line 0...
             */

            if (position == 1) {
                val view: View = editorCore.parentView!!.getChildAt(0)
                val type: EditorType? = editorCore.getControlType(view)
                if (type === EditorType.INPUT) {
                    val textView = view as TextView
                    if (TextUtils.isEmpty(textView.text)) {
                        textView.hint = null
                    }
                }
            }

            val view = getNewEditTextInst(nextHint, text)
            editorCore.parentView!!.addView(view, position)
            editorCore.activeView = view
            val handler = Handler()
            handler.postDelayed({ setFocus(view) }, 0)
            editorCore.activeView = view
            return view
        } else {
            val view = getNewTextView(text)
            view.tag = editorCore.createTag(EditorType.INPUT)
            editorCore.parentView!!.addView(view)
            return view
        }
    }


    private fun reWriteTags(tag: EditorControl, styleToAdd: EditorTextStyle): EditorControl {
        var tag: EditorControl = tag
        val tags: Array<EditorTextStyle> = arrayOf<EditorTextStyle>(
            EditorTextStyle.H1,
            EditorTextStyle.H2,
            EditorTextStyle.H3,
            EditorTextStyle.NORMAL
        )
        for (style in tags) tag = editorCore.updateTagStyle(tag, style, Op.Delete)
        tag = editorCore.updateTagStyle(tag, styleToAdd, Op.Insert)
        return tag
    }

    fun isEditorTextStyleHeaders(editorTextStyle: EditorTextStyle): Boolean {
        return editorTextStyle === EditorTextStyle.H1 || editorTextStyle === EditorTextStyle.H2 || editorTextStyle === EditorTextStyle.H3
    }

    fun isEditorTextStyleContentStyles(editorTextStyle: EditorTextStyle): Boolean {
        return editorTextStyle === EditorTextStyle.BOLD || editorTextStyle === EditorTextStyle.BOLDITALIC || editorTextStyle === EditorTextStyle.ITALIC
    }


    fun getTextStyleFromStyle(editorTextStyle: EditorTextStyle): Int {
        if (editorTextStyle === EditorTextStyle.H1) return h1TextSize
        if (editorTextStyle === EditorTextStyle.H2) return h2TextSize
        if (editorTextStyle === EditorTextStyle.H3) return h3TextSize
        return normalTextSize
    }

    private fun updateTextStyle(editText: TextView?, editorTextStyle: EditorTextStyle) {
        var editText = editText
        val tag: EditorControl
        if (editText == null) {
            editText = editorCore.activeView as EditText
        }
        val editorControl: EditorControl? = editorCore.getControlTag(editText)
        if (isEditorTextStyleHeaders(editorTextStyle)) {
            if (editorCore.containsStyle(editorControl?.editorTextStyles!!, editorTextStyle)) {
                editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, normalTextSize.toFloat())
                editText.setTypeface(getTypeface(CONTENT, Typeface.NORMAL))
                tag = reWriteTags(editorControl, EditorTextStyle.NORMAL)
            } else {
                editText.setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    getTextStyleFromStyle(editorTextStyle).toFloat()
                )
                editText.setTypeface(getTypeface(HEADING, Typeface.BOLD))
                tag = reWriteTags(editorControl, editorTextStyle)
            }
            editText.tag = tag
        }
    }

    private fun containsHeaderTextStyle(tag: EditorControl): Boolean {
        for (item in tag.editorTextStyles!!) {
            if (isEditorTextStyleHeaders(item)) {
                return true
            }
            continue
        }
        return false
    }


    fun boldifyText(tag: EditorControl, editText: TextView, textMode: Int) {
        var tag: EditorControl = tag
        if (editorCore.containsStyle(tag.editorTextStyles!!, EditorTextStyle.BOLD)) {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLD, Op.Delete)
            editText.setTypeface(getTypeface(textMode, Typeface.NORMAL))
        } else if (editorCore.containsStyle(tag.editorTextStyles!!, EditorTextStyle.BOLDITALIC)) {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLDITALIC, Op.Delete)
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.ITALIC, Op.Insert)
            editText.setTypeface(getTypeface(textMode, Typeface.ITALIC))
        } else if (editorCore.containsStyle(tag.editorTextStyles!!, EditorTextStyle.ITALIC)) {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLDITALIC, Op.Insert)
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.ITALIC, Op.Delete)
            editText.setTypeface(getTypeface(textMode, Typeface.BOLD_ITALIC))
        } else {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLD, Op.Insert)
            editText.setTypeface(getTypeface(textMode, Typeface.BOLD))
        }
        editText.tag = tag
    }

    fun italicizeText(tag: EditorControl, editText: TextView, textMode: Int) {
        var tag: EditorControl = tag
        if (editorCore.containsStyle(tag.editorTextStyles!!, EditorTextStyle.ITALIC)) {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.ITALIC, Op.Delete)
            editText.setTypeface(getTypeface(textMode, Typeface.NORMAL))
        } else if (editorCore.containsStyle(tag.editorTextStyles!!, EditorTextStyle.BOLDITALIC)) {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLDITALIC, Op.Delete)
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLD, Op.Insert)
            editText.setTypeface(getTypeface(textMode, Typeface.BOLD))
        } else if (editorCore.containsStyle(tag.editorTextStyles!!, EditorTextStyle.BOLD)) {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLDITALIC, Op.Insert)
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.BOLD, Op.Delete)
            editText.setTypeface(getTypeface(textMode, Typeface.BOLD_ITALIC))
        } else {
            tag = editorCore.updateTagStyle(tag, EditorTextStyle.ITALIC, Op.Insert)
            editText.setTypeface(getTypeface(textMode, Typeface.ITALIC))
        }
        editText.tag = tag
    }

    fun UpdateTextStyle(style: EditorTextStyle, editText: TextView?) {
        /** String type = getControlType(getActiveView()); */
        var editText = editText
        try {
            if (editText == null) {
                editText = editorCore.activeView as EditText
            }
            var tag: EditorControl? = editorCore.getControlTag(editText)

            val pBottom = editText.paddingBottom
            val pRight = editText.paddingRight
            val pTop = editText.paddingTop



            if (isEditorTextStyleHeaders(style)) {
                updateTextStyle(editText, style)
                return
            }
            if (isEditorTextStyleContentStyles(style)) {
                val containsHeadertextStyle = tag?.let { containsHeaderTextStyle(it) }
                if (style === EditorTextStyle.BOLD) {
                    if (tag != null) {
                        boldifyText(
                            tag,
                            editText,
                            if (containsHeadertextStyle == true) HEADING else CONTENT
                        )
                    }
                } else if (style === EditorTextStyle.ITALIC) {
                    if (tag != null) {
                        italicizeText(
                            tag,
                            editText,
                            if (containsHeadertextStyle == true) HEADING else CONTENT
                        )
                    }
                }
                return
            }
            if (style === EditorTextStyle.INDENT) {
                if (editorCore.containsStyle(tag?.editorTextStyles!!, EditorTextStyle.INDENT)) {
                    tag = editorCore.updateTagStyle(tag, EditorTextStyle.INDENT, Op.Delete)
                    editText.setPadding(0, pTop, pRight, pBottom)
                    editText.tag = tag
                } else {
                    tag = editorCore.updateTagStyle(tag, EditorTextStyle.INDENT, Op.Insert)
                    editText.setPadding(30, pTop, pRight, pBottom)
                    editText.tag = tag
                }
            } else if (style === EditorTextStyle.OUTDENT) {
                if (editorCore.containsStyle(tag?.editorTextStyles!!, EditorTextStyle.INDENT)) {
                    tag = editorCore.updateTagStyle(tag, EditorTextStyle.INDENT, Op.Delete)
                    editText.setPadding(0, pTop, pRight, pBottom)
                    editText.tag = tag
                }
            } else if (style === EditorTextStyle.BLOCKQUOTE) {
                val params: LinearLayout.LayoutParams =
                    editText.layoutParams as LinearLayout.LayoutParams
                if (editorCore.containsStyle(tag?.editorTextStyles!!, EditorTextStyle.BLOCKQUOTE)) {
                    tag = editorCore.updateTagStyle(tag, EditorTextStyle.BLOCKQUOTE, Op.Delete)
                    editText.setPadding(0, pTop, pRight, pBottom)
                    editText.setBackgroundDrawable(
                        ContextCompat.getDrawable(
                            editorCore.context, R.drawable.invisible_edit_text
                        )
                    )
                    params.setMargins(
                        0,
                        0,
                        0,
                        editorCore.context.resources
                            .getDimension(R.dimen.edittext_margin_bottom).toInt()
                    )
                } else {
                    val marginExtra: Float = editorCore.getContext().getResources()
                        .getDimension(R.dimen.edittext_margin_bottom) * 1.5f
                    tag = editorCore.updateTagStyle(tag, EditorTextStyle.BLOCKQUOTE, Op.Insert)
                    editText.setPadding(30, pTop, 30, pBottom)
                    editText.setBackgroundDrawable(editText.context.resources.getDrawable(R.drawable.block_quote_background))
                    params.setMargins(0, marginExtra.toInt(), 0, marginExtra.toInt())
                }
                editText.tag = tag
            }
        } catch (e: Exception) {
        }
    }


    fun insertLink() {
        val inputAlert: AlertDialog.Builder = AlertDialog.Builder(editorCore.context)
        inputAlert.setTitle("Add a Link")
        val userInput: EditText = EditText(editorCore.getContext())
        //dont forget to add some margins on the left and right to match the title
        userInput.setHint("type the URL here")
        userInput.setInputType(InputType.TYPE_TEXT_VARIATION_WEB_EDIT_TEXT)
        inputAlert.setView(userInput)
        inputAlert.setPositiveButton("Insert", object : DialogInterface.OnClickListener {
            override fun onClick(dialog: DialogInterface, which: Int) {
                val userInputValue: String = userInput.getText().toString()
                insertLink(userInputValue)
            }
        })
        inputAlert.setNegativeButton("Cancel", object : DialogInterface.OnClickListener {
            override fun onClick(dialog: DialogInterface, which: Int) {
                dialog.dismiss()
            }
        })
        val alertDialog: AlertDialog = inputAlert.create()
        alertDialog.show()
    }

    fun appendText(text: Editable?) {
    }

    fun insertLink(uri: String) {
        val editorType: EditorType? = editorCore.getControlType(editorCore.activeView)
        val editText: EditText = editorCore.activeView as EditText
        if (editorType === EditorType.INPUT || editorType === EditorType.UL_LI) {
            var text = Html.toHtml(editText.getText())
            if (TextUtils.isEmpty(text)) text = "<p dir=\"ltr\"></p>"
            text = trimLineEnding(text)
            val _doc: Document = Jsoup.parse(text)
            val x: Elements = _doc.select("p")
            val existing: String = x.get(0).html()
            x.get(0).html("$existing <a href='$uri'>$uri</a>")
            val toTrim: Spanned = Html.fromHtml(x.toString())
            val trimmed = noTrailingwhiteLines(toTrim)
            editText.setText(trimmed) //
            editText.setSelection(editText.getText().length)
        }
    }

    fun noTrailingwhiteLines(text: CharSequence): CharSequence {
        var text = text
        if (text.length == 0) return text
        while (text[text.length - 1] == '\n') {
            text = text.subSequence(0, text.length - 1)
        }
        return text
    }

    fun noLeadingwhiteLines(text: CharSequence): CharSequence {
        var text = text
        if (text.length == 0) return text
        while (text[0] == '\n') {
            text = text.subSequence(1, text.length)
        }
        return text
    }

    fun isEditTextEmpty(editText: EditText): Boolean {
        return editText.getText().toString().trim { it <= ' ' }.length == 0
    }

    private fun trimLineEnding(s: String): String {
        if (s[s.length - 1] == '\n') {
            val formatted = s.toString().substring(0, s.length - 1)
            return formatted
        }
        return s
    }

    /**
     * returns the appropriate typeface
     *
     * @param mode  => whether heading (0) or content(1)
     * @param style => NORMAL, BOLD, BOLDITALIC, ITALIC
     * @return typeface
     */
    fun getTypeface(mode: Int, style: Int): Typeface? {
        if (mode == HEADING && headingTypeface == null) {
            return Typeface.create(getFontFace(), style)
        } else if (mode == CONTENT && contentTypeface == null) {
            return Typeface.create(getFontFace(), style)
        }
        require(!(mode == HEADING && !headingTypeface!!.containsKey(style))) { "the provided fonts for heading is missing the varient for this style. Please checkout the documentation on adding custom fonts." }
        require(!(mode == CONTENT && !contentTypeface!!.containsKey(style))) { "the provided fonts for content is missing the varient for this style. Please checkout the documentation on adding custom fonts." }
        return if (mode == HEADING) {
            FontCache.get(headingTypeface!![style]!!, editorCore.context)
        } else {
            FontCache.get(contentTypeface!![style]!!, editorCore.context)
        }
    }

    fun setFocus(view: CustomEditText) {
        if (editorCore.isStateFresh && !editorCore.autoFucus) {
            editorCore.isStateFresh = false
            return
        }
        view.requestFocus()
        val mgr = editorCore.activity
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        mgr.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT)
        view.setSelection(view.getText()!!.length)
        editorCore.activeView = view
    }


    fun getEditTextPrevious(startIndex: Int): CustomEditText? {
        var customEditText: CustomEditText? = null
        for (i in 0 until startIndex) {
            val view: View = editorCore.parentView!!.getChildAt(i)
            val editorType: EditorType? = editorCore.getControlType(view)
            if (editorType === EditorType.hr || editorType === EditorType.img || editorType === EditorType.map) continue
            if (editorType === EditorType.INPUT) {
                customEditText = view as CustomEditText
                continue
            }
            if (editorType === EditorType.ol || editorType === EditorType.ul) {
                componentsWrapper?.getListItemExtensions()
                    ?.setFocusToList(view, ListItemExtensions.POSITION_START)
                editorCore.activeView = view
            }
        }
        return customEditText
    }

    fun setFocusToPrevious(startIndex: Int) {
        for (i in startIndex downTo 1) {
            val view: View = editorCore.parentView!!.getChildAt(i)
            val editorType: EditorType? = editorCore.getControlType(view)
            if (editorType === EditorType.hr || editorType === EditorType.img || editorType === EditorType.map) continue
            if (editorType === EditorType.INPUT) {
                setFocus(view as CustomEditText)
                break
            }
            if (editorType === EditorType.ol || editorType === EditorType.ul) {
                componentsWrapper?.getListItemExtensions()
                    ?.setFocusToList(view, ListItemExtensions.POSITION_START)
                editorCore.activeView = view
            }
        }
    }

    fun isInputTextAtPosition(position: Int): Boolean {
        return editorCore.getControlType(
            editorCore.parentView!!.getChildAt(position)
        ) === EditorType.INPUT
    }


    fun updateTextColor(color: String, editText: TextView?) {
        var color = color
        var editText = editText
        try {
            if (color.contains("rgb")) {
                val c = Pattern.compile("rgb *\\( *([0-9]+), *([0-9]+), *([0-9]+) *\\)")
                val m = c.matcher(color)
                if (m.matches()) {
                    val r = m.group(1)?.toInt()
                    val g = m.group(2)?.toInt()
                    val b = m.group(3)?.toInt()
                    color = String.format(Locale.getDefault(), "#%02X%02X%02X", r, g, b)
                }
            }

            if (editText == null) {
                editText = editorCore.activeView as EditText
            }
            val tag: EditorControl? = editorCore.getControlTag(editText)
            if (tag != null) {
                if (tag.textSettings == null) tag.textSettings = TextSettings(color)
                else tag.textSettings!!.textColor = color
            }
            editText.tag = tag
            editText.setTextColor(Color.parseColor(color))
        } catch (ex: Exception) {
            Log.e("INPUT_EDITOR", ex.message!!)
        }
    }

    fun applyStyles(editText: TextView?, element: Element?) {
        val styles: Map<String, String> =
            componentsWrapper?.getHtmlExtensions()!!.getStyleMap(element!!)
        if (styles.containsKey("color")) {
            updateTextColor(styles["color"]!!, editText)
        }
    }

    fun getInputHtml(item: Node): String? {
        var isParagraph = true
        var tmpl: String? = componentsWrapper?.getHtmlExtensions()?.getTemplateHtml(item.type!!)
        //  CharSequence content= android.text.Html.fromHtml(item.content.get(0)).toString();
        //  CharSequence trimmed= editorCore.getInputExtensions().noTrailingwhiteLines(content);
        val trimmed: String = Jsoup.parse(item.content?.get(0)).body().select("p").html()
        val styles: MutableMap<Enum<*>, String> = HashMap()
        if ((item.contentStyles?.size ?: 0) > 0) {
            for (style in item.contentStyles!!) {
                when (style) {
                    EditorTextStyle.BOLD ->
                        tmpl = tmpl?.replace("{{\$content}}", "<b>{{\$content}}</b>")

                    EditorTextStyle.BOLDITALIC -> tmpl =
                        tmpl?.replace("{{\$content}}", "<b><i>{{\$content}}</i></b>")

                    EditorTextStyle.ITALIC -> tmpl =
                        tmpl?.replace("{{\$content}}", "<i>{{\$content}}</i>")

                    EditorTextStyle.INDENT -> styles[style] = "margin-left:25px"
                    EditorTextStyle.OUTDENT -> styles[style] = "margin-left:0"
                    EditorTextStyle.H1 -> {
                        tmpl = tmpl?.replace("{{\$tag}}", "h1")
                        isParagraph = false
                    }

                    EditorTextStyle.H2 -> {
                        tmpl = tmpl?.replace("{{\$tag}}", "h2")
                        isParagraph = false
                    }

                    EditorTextStyle.H3 -> {
                        tmpl = tmpl?.replace("{{\$tag}}", "h3")
                        isParagraph = false
                    }

                    EditorTextStyle.BLOCKQUOTE -> {
                        tmpl = tmpl?.replace("{{\$tag}}", "blockquote")
                        isParagraph = false
                    }

                    EditorTextStyle.NORMAL -> {
                        tmpl = tmpl?.replace("{{\$tag}}", "p")
                        isParagraph = true
                    }

                    else -> {}
                }
            }
        }

        styles[TextSetting.TEXT_COLOR] = "color:" + item.textSettings?.textColor

        if (item.type === EditorType.OL_LI || item.type === EditorType.UL_LI) {
            tmpl = tmpl?.replace("{{\$tag}}", "span")
        } else if (isParagraph) {
            tmpl = tmpl?.replace("{{\$tag}}", "p")
        }
        tmpl = tmpl?.replace("{{\$content}}", trimmed)
        tmpl = tmpl?.replace(" {{\$style}}", createStyleTag(styles))
        return tmpl
    }

    private fun createStyleTag(styles: Map<Enum<*>, String>): String {
        var tmpl = " style=\"{{builder}}\""
        val builder = StringBuilder()
        for ((_, value) in styles) {
            builder.append(value).append(";")
        }
        tmpl = tmpl.replace("{{builder}}", builder.toString())
        return tmpl
    }

    fun applyTextSettings(node: Node, view: TextView?) {
        if (node.contentStyles != null) {
            for (style in node.contentStyles!!) {
                UpdateTextStyle(style, view)
            }

            if (!TextUtils.isEmpty(node.textSettings?.textColor)) {
                updateTextColor(node.textSettings!!.textColor, view)
            }
        }
    }

    fun RenderHeader(tag: HtmlTag, element: Element?) {
        val count: Int = editorCore.parentView!!.getChildCount()
        val text: String = componentsWrapper?.getHtmlExtensions()!!.getHtmlSpan(element!!)
        val editText = insertEditText(count, null, text)
        val style: EditorTextStyle =
            if (tag === HtmlTag.h1) EditorTextStyle.H1 else if (tag === HtmlTag.h2) EditorTextStyle.H2 else EditorTextStyle.H3
        UpdateTextStyle(style, editText)
        applyStyles(editText, element)
    }

    fun removeFocus(editText: CustomEditText) {
        editText.clearFocus()
        val imm = editorCore.activity
            .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(editText.windowToken, 0)
        editorCore.parentView!!.removeView(editText)
    }

    fun setLineSpacing(lineSpacing: Float) {
        this.lineSpacing = lineSpacing
    }

    companion object {
        const val HEADING: Int = 0
        const val CONTENT: Int = 1
    }
}
