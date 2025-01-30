package com.github.muhammadfurqan786.richtexteditor

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.content.res.TypedArray
import android.graphics.Rect
import android.preference.PreferenceManager
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import com.scraperrs.halagaty.utils.richtexteditor.components.ComponentsWrapper
import com.scraperrs.halagaty.utils.richtexteditor.components.CustomEditText
import com.scraperrs.halagaty.utils.richtexteditor.components.DividerExtensions
import com.scraperrs.halagaty.utils.richtexteditor.components.HTMLExtensions
import com.scraperrs.halagaty.utils.richtexteditor.components.ImageExtensions
import com.scraperrs.halagaty.utils.richtexteditor.components.InputExtensions
import com.scraperrs.halagaty.utils.richtexteditor.components.ListItemExtensions
import com.scraperrs.halagaty.utils.richtexteditor.components.MacroExtensions
import com.scraperrs.halagaty.utils.richtexteditor.components.MapExtensions
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorContent
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorControl
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorTextStyle
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorType
import com.scraperrs.halagaty.utils.richtexteditor.models.HtmlTag
import com.scraperrs.halagaty.utils.richtexteditor.models.Node
import com.scraperrs.halagaty.utils.richtexteditor.models.Op
import com.scraperrs.halagaty.utils.richtexteditor.models.RenderType
import com.scraperrs.halagaty.utils.richtexteditor.utilities.Utilities
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.util.Locale


open class EditorCore(_context: Context, attrs: AttributeSet) :
    LinearLayout(_context, attrs), View.OnTouchListener {
    open var editorListener: EditorListener? = null
    private val MAP_MARKER_REQUEST = 20
    val PICK_IMAGE_REQUEST: Int = 1
    var inputExtensions: InputExtensions? = null
    var imageExtensions: ImageExtensions? = null
    var listItemExtensions: ListItemExtensions? = null
    var dividerExtensions: DividerExtensions? = null
    private var htmlExtensions: HTMLExtensions? = null
    private var mapExtensions: MapExtensions? = null
    var macroExtensions: MacroExtensions? = null
    private val editorSettings: EditorSettings = EditorSettings.init(_context, this)
    private var componentsWrapper: ComponentsWrapper? = null


    init {
        this.orientation = LinearLayout.VERTICAL
        initialize(attrs)
        onPostInit()
    }

    private fun onPostInit() {
        if (renderType === RenderType.Editor) {
            setOnTouchListener(this)
        }
    }

    private fun initialize(attrs: AttributeSet) {
        loadStateFromAttrs(attrs)
        inputExtensions = InputExtensions(this)
        imageExtensions = ImageExtensions(this)
        listItemExtensions = ListItemExtensions(this)
        dividerExtensions = DividerExtensions(this)
        mapExtensions = MapExtensions(this)
        htmlExtensions = HTMLExtensions(this)
        macroExtensions = MacroExtensions(this)
        componentsWrapper = ComponentsWrapper.Builder()
            .inputExtensions(inputExtensions)
            .htmlExtensions(htmlExtensions)
            .dividerExtensions(dividerExtensions)
            .imageExtensions(imageExtensions)
            .listItemExtensions(listItemExtensions)
            .macroExtensions(macroExtensions)
            .mapExtensions(mapExtensions)
            .build()
        macroExtensions!!.init(componentsWrapper)
        dividerExtensions!!.init(componentsWrapper)
        inputExtensions!!.init(componentsWrapper)
        imageExtensions!!.init(componentsWrapper)
        listItemExtensions!!.init(componentsWrapper!!)
        mapExtensions!!.init(componentsWrapper)
    }


    fun ___onViewTouched(hotspot: Int, viewPosition: Int) {
        if (hotspot == 0) {
            if (!inputExtensions?.isInputTextAtPosition(viewPosition - 1)!!) {
                inputExtensions?.insertEditText(viewPosition, null, "")
            } else {
                Log.d(TAG, "not adding another edittext since already an edittext on the top")
            }
        } else if (hotspot == 1) {
            if (!inputExtensions?.isInputTextAtPosition(viewPosition + 1)!!) {
                inputExtensions?.insertEditText(viewPosition + 1, null, "")
            } else {
                Log.d(TAG, "not adding another edittext since already an edittext below")
            }
        }
    }

    fun ___onViewTouched(view: View?, motionEvent: MotionEvent) {
        var position = -1
        for (i in 0 until getChildCount()) {
            val withinBound = isViewInBounds(getChildAt(i), motionEvent.x, motionEvent.y)
            if (withinBound) {
                position = i
            }
        }

        if (position == -1) {
            var doInsert = true
            if (getControlType(getChildAt(getChildCount() - 1)) === EditorType.INPUT) {
                val editText: CustomEditText = getChildAt(getChildCount() - 1) as CustomEditText
                if (TextUtils.isEmpty(editText.getText())) {
                    doInsert = false
                }
            }
            if (doInsert) inputExtensions?.insertEditText(getChildCount(), null, "")
        }
    }

    private fun isViewInBounds(view: View, x: Float, y: Float): Boolean {
        val outRect = Rect(view.left, view.top, view.right, view.bottom)

        if (outRect.contains(x.toInt(), y.toInt())) {
            return true
        }
        return false
    }


    //region Getters_and_Setters
    /**
     *
     *
     * Exposed
     */
    val activity: Activity
        /**
         * returns activity
         *
         * @return
         */
        get() = editorSettings.context as Activity

    val parentView: LinearLayout?
        /**
         * used to get the editor node
         *
         * @return
         */
        get() = editorSettings.parentView

    val parentChildCount: Int?
        /**
         * Get number of childs in the editor
         *
         * @return
         */
        get() = editorSettings.parentView?.childCount

    val renderType: RenderType?
        /**
         * returns whether editor is set as Editor or Rendeder
         *
         * @return
         */
        get() = editorSettings.renderType



    var activeView: View?
        /**
         * The current active view on the editor
         *
         * @return
         */
        get() = editorSettings.activeView
        set(view) {
            editorSettings.activeView = view
        }


    /*
     *
     * Getters and setters for  extensions
     *
     */



    protected open val contentAsSerialized: String?
        get() {
            val state: EditorContent? = content
            return serializeContent(state)
        }

    protected open fun getContentAsSerialized(state: EditorContent?): String? {
        return serializeContent(state)
    }

    protected open fun getContentDeserialized(EditorContentSerialized: String?): EditorContent {
        val Deserialized: EditorContent = editorSettings.gson.fromJson<EditorContent>(
            EditorContentSerialized,
            EditorContent::class.java
        )
        return Deserialized
    }

    protected fun serializeContent(_state: EditorContent?): String {
        val serialized = editorSettings.gson.toJson(_state)
        return serialized
    }


    protected open val content: EditorContent?
        get() {
            if (editorSettings.renderType === RenderType.Renderer) {
                Utilities.toastItOut(
                    this.getContext(),
                    "This option only available in editor mode"
                )
                return null
            }

            val childCount =
                editorSettings.parentView?.childCount
            val editorState: EditorContent = EditorContent()
            val list: MutableList<Node> = ArrayList<Node>()
            for (i in 0 until childCount!!) {
                val view =
                    editorSettings.parentView?.getChildAt(i)
                var node: Node? = view?.let { getNodeInstance(it) }
                if (node != null) {
                    when (node.type) {
                        EditorType.INPUT -> {
                            node = inputExtensions!!.getContent(view)
                            list.add(node)
                        }

                        EditorType.img -> {
                            node = imageExtensions!!.getContent(view)
                            list.add(node)
                        }

                        EditorType.hr -> {
                            node = dividerExtensions!!.getContent(view)
                            list.add(node)
                        }

                        EditorType.ul,  EditorType.ol -> {
                            node = view?.let { listItemExtensions!!.getContent(it) }
                            if (node != null) {
                                list.add(node)
                            }
                        }

                        EditorType.map -> {
                            node = mapExtensions!!.getContent(view)
                            list.add(node)
                        }

                        EditorType.macro -> {
                            node = macroExtensions!!.getContent(view)
                            list.add(node)
                        }

                        else -> {}
                    }
                }
            }
            editorState.nodes = list
            return editorState
        }


    protected fun renderEditor(_state: EditorContent) {
        editorSettings.parentView?.removeAllViews()
        editorSettings.serialRenderInProgress = true
        for (item in _state.nodes!!) {
            when (item.type) {
                EditorType.INPUT -> inputExtensions?.renderEditorFromState(item, _state)
                EditorType. hr -> dividerExtensions?.renderEditorFromState(item, _state)
                EditorType.img -> imageExtensions?.renderEditorFromState(item, _state)
                EditorType.ul,  EditorType.ol -> listItemExtensions?.renderEditorFromState(item, _state)
                EditorType.map -> mapExtensions?.renderEditorFromState(item, _state)
                EditorType.macro -> macroExtensions?.renderEditorFromState(item, _state)
                else -> {}
            }
        }
        editorSettings.serialRenderInProgress = false
    }

    protected fun parseHtml(htmlString: String) {
        val doc = Jsoup.parse(htmlString)
        for (element in doc.body().children()) {
            if (!HTMLExtensions.matchesTag(element.tagName().lowercase(Locale.getDefault()))) {
                val tag = element.attr("data-tag")
                if (tag != "macro") {
                    continue
                }
            }
            buildNodeFromHTML(element)
        }
    }

    private fun buildNodeFromHTML(element: Element) {
        var text: String

        val macroTag = element.attr("data-tag")
        if (macroTag == "macro") {
            macroExtensions!!.buildNodeFromHTML(element)
            return
        }

        val tag: HtmlTag = HtmlTag.valueOf(element.tagName().lowercase(Locale.getDefault()))
        val count: Int = parentView!!.getChildCount()

        if ("br" == tag.name || "<br>" == element.html()
                .replace("\\s+".toRegex(), "") || "<br/>" == element.html()
                .replace("\\s+".toRegex(), "")
        ) {
            inputExtensions?.insertEditText(count, null, "")
            return
        } else if ("hr" == tag.name || "<hr>" == element.html()
                .replace("\\s+".toRegex(), "") || "<hr/>" == element.html()
                .replace("\\s+".toRegex(), "")
        ) {
            dividerExtensions?.buildNodeFromHTML(element)
            return
        }

        when (tag) {
            HtmlTag.h1, HtmlTag.h2, HtmlTag.h3, HtmlTag.p, HtmlTag.blockquote -> inputExtensions?.buildNodeFromHTML(element)
            HtmlTag.ul, HtmlTag.ol -> listItemExtensions?.buildNodeFromHTML(element)
            HtmlTag.img -> imageExtensions?.buildNodeFromHTML(element)
            HtmlTag.div -> {
                val dataTag = element.attr("data-tag")
                if (dataTag == "img") {
                    imageExtensions?.buildNodeFromHTML(element)
                } else {
                    inputExtensions?.buildNodeFromHTML(element)
                }
            }

            else -> {}
        }
    }

    protected val hTMLContent: String
        get() {
            val content: EditorContent? = content
            return getHTMLContent(content!!)
        }

    protected fun getHTMLContent(content: EditorContent): String {
        val htmlBlock = StringBuilder()
        var html: String
        for (item in content.nodes!!) {
            when (item.type) {
                EditorType.INPUT -> {
                    html = inputExtensions?.getContentAsHTML(item, content).toString()
                    htmlBlock.append(html)
                }

                EditorType.img -> {
                    val imgHtml: String = imageExtensions?.getContentAsHTML(item, content).toString()
                    htmlBlock.append(imgHtml)
                }

                EditorType.hr -> htmlBlock.append(dividerExtensions!!.getContentAsHTML(item, content))
                EditorType.map -> {
                    val htmlMap: String = mapExtensions!!.getContentAsHTML(item, content)
                    htmlBlock.append(htmlMap)
                }

                EditorType.ul,  EditorType.ol -> htmlBlock.append(listItemExtensions?.getContentAsHTML(item, content))
                EditorType.macro -> htmlBlock.append(macroExtensions?.getContentAsHTML(item, content))
                else -> {}
            }
        }
        return htmlBlock.toString()
    }

    protected fun getHTMLContent(editorContentAsSerialized: String?): String {
        val content: EditorContent = getContentDeserialized(editorContentAsSerialized)
        return getHTMLContent(content)
    }


    protected fun renderEditorFromHtml(content: String) {
        editorSettings.serialRenderInProgress = true
        parseHtml(content)
        editorSettings.serialRenderInProgress = false
    }

    protected open fun clearAllContents() {
        editorSettings.parentView?.removeAllViews()
    }


    private fun loadStateFromAttrs(attributeSet: AttributeSet?) {
        if (attributeSet == null) {
            return  // quick exit
        }

        var a: TypedArray? = null
        try {
            a = context.obtainStyledAttributes(attributeSet, R.styleable.editor)
            editorSettings.placeHolder = a.getString(R.styleable.editor_placeholder)
            editorSettings.autoFocus = a.getBoolean(R.styleable.editor_auto_focus, true)
            val renderType: String? = a.getString(R.styleable.editor_render_type)
            if (TextUtils.isEmpty(renderType)) {
                editorSettings.renderType = RenderType.Editor
            } else {
                editorSettings.renderType =
                    if (renderType?.lowercase(Locale.getDefault()) == "renderer") RenderType.Renderer else RenderType.Editor
            }
        } finally {
            if (a != null) {
                a.recycle() // ensure this is always called
            }
        }
    }

    /**
     * determine target index for the next insert,
     *
     * @param type
     * @return
     */
    fun determineIndex(type: EditorType): Int? {
        val size = editorSettings.parentView?.childCount
        if (editorSettings.renderType === RenderType.Renderer) return size
        val _view = editorSettings.activeView ?: return size
        val currentIndex = editorSettings.parentView?.indexOfChild(_view)
        val tag: EditorType? = getControlType(_view)
        if (tag === EditorType.INPUT) {
            val length: Int = (editorSettings.activeView as EditText).getText().length
            return if (length > 0) {
                if (type === EditorType.UL_LI || type === EditorType.OL_LI) currentIndex else currentIndex
            } else {
                currentIndex
            }
        } else if (tag === EditorType.UL_LI || tag === EditorType.OL_LI) {
            val _text: EditText = _view.findViewById<EditText>(R.id.txtText)
            if (_text.getText().length > 0) {
            }
            return size
        } else {
            return size
        }
    }

    fun containsStyle(_Styles: List<EditorTextStyle?>, style: EditorTextStyle): Boolean {
        for (item in _Styles) {
            if (item === style) {
                return true
            }
            continue
        }
        return false
    }

    fun updateTagStyle(controlTag: EditorControl, style: EditorTextStyle, _op: Op): EditorControl {
        val styles: MutableList<EditorTextStyle> = controlTag.editorTextStyles as MutableList<EditorTextStyle>
        if (_op === Op.Delete) {
            val index = styles.indexOf(style)
            if (index != -1) {
                styles.removeAt(index)
                controlTag.editorTextStyles = styles
            }
        } else {
            val index = styles.indexOf(style)
            if (index == -1) {
                styles.add(style)
            }
        }
        return controlTag
    }

    fun getControlType(_view: View?): EditorType? {
        if (_view == null) return null

        val _control: EditorControl = _view.tag as EditorControl
        return _control.Type
    }

    fun getControlTag(view: View?): EditorControl? {
        if (view == null) return null
        val control: EditorControl = view.tag as EditorControl
        return control
    }

    fun createTag(type: EditorType): EditorControl {
        val control: EditorControl = EditorControl()
        control.Type = type
        control.editorTextStyles = ArrayList<EditorTextStyle>()
        when (type) {
            EditorType.hr, EditorType.img, EditorType.INPUT, EditorType.ul, EditorType.UL_LI -> {}
            else -> {}
        }
        return control
    }

    fun deleteFocusedPrevious(view: EditText?) {
        // Null check for parentView and view
        val parentView = editorSettings.parentView ?: return
        val index = parentView.indexOfChild(view) ?: return
        if (index == 0) return

        // Check if view and its parent are valid
        val parent = view?.parent as? View
        val contentType = parent?.tag as? EditorControl

        /*
         * If the person was on an active ul|li, move them to the previous node
         */
        if (contentType != null && (contentType.Type == EditorType.OL_LI || contentType.Type == EditorType.UL_LI)) {
            listItemExtensions?.validateAndRemoveLisNode(view, contentType)
            return
        }

        // Safely get the previous child
        val toFocus = parentView.getChildAt(index - 1) ?: return
        val control = toFocus.tag as? EditorControl

        /*
         * If its an image or map, do not delete edittext, as there is nothing to focus on after the image
         */
        if (control?.Type == EditorType.ol || control?.Type == EditorType.ul) {
            /*
             * Previous node on the editor is a list, set focus to its inside
             */
            parentView.removeView(view)
            listItemExtensions?.setFocusToList(toFocus, ListItemExtensions.POSITION_END)
        } else {
            removeParent(view)
        }
    }



    fun removeParent(view: View?): Int {
        val indexOfDeleteItem = editorSettings.parentView?.indexOfChild(view)
        var nextItem: View? = null
        var nextFocusIndex = -1
        //remove hr if its on top of the delete field
        editorSettings.parentView?.removeView(view)
        Log.d("indexOfDeleteItem", "indexOfDeleteItem : $indexOfDeleteItem")
        for (i in 0 until indexOfDeleteItem!!) {
            if (getControlType(editorSettings.parentView?.getChildAt(i)) === EditorType.INPUT) {
                nextItem = editorSettings.parentView?.getChildAt(i)
                nextFocusIndex = i
                continue
            }
        }

        dividerExtensions?.removeAllDividersBetweenDeletedAndFocusNext(
            indexOfDeleteItem,
            nextFocusIndex
        )


        if (nextItem != null) {
            val text: CustomEditText = nextItem as CustomEditText
            if (text.requestFocus()) {
                text.getText()?.let { text.setSelection(it.length) }
            }
            editorSettings.activeView = nextItem
        }
        return indexOfDeleteItem
    }


    fun getStateFromString(content: String?): EditorContent {
        var content = content
        if (content == null) {
            content = getValue("editorState", "")
        }
        val deserialized: EditorContent = editorSettings.gson.fromJson<EditorContent>(
            content,
            EditorContent::class.java
        )
        return deserialized
    }

    private fun getValue(Key: String, defaultVal: String): String? {
        val _Preferences: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(this.context)
        return _Preferences.getString(Key, defaultVal)
    }

    protected fun putValue(Key: String?, Value: String?) {
        val _Preferences: SharedPreferences =
            PreferenceManager.getDefaultSharedPreferences(this.context)
        val editor: SharedPreferences.Editor = _Preferences.edit()
        editor.putString(Key, Value)
        editor.apply()
    }


    private fun getNodeInstance(view: View): Node {
        val node: Node = Node()
        val type: EditorType? = getControlType(view)
        node.type = type
        node.content = ArrayList<String>()
        return node
    }


    fun isLastRow(view: View?): Boolean {
        val index = editorSettings.parentView?.indexOfChild(view)
        val length = editorSettings.parentView?.childCount
        return length!! - 1 == index
    }


    open fun onKey(v: View?, keyCode: Int, event: KeyEvent?, editText: CustomEditText): Boolean {
        if (keyCode != KeyEvent.KEYCODE_DEL) {
            return false
        }
        if (inputExtensions!!.isEditTextEmpty(editText)) {
            deleteFocusedPrevious(editText)
            val controlCount = parentChildCount
            if (controlCount == 1) return checkLastControl()
            return false
        }
        val length: Int = editText.getText()?.length ?: 0
        val selectionStart: Int = editText.selectionStart

        val editorType: EditorType? = getControlType(editorSettings.activeView)
        val nextFocus: CustomEditText
        if (selectionStart == 0 && length > 0) {
            if ((editorType === EditorType.UL_LI || editorType === EditorType.OL_LI)) {
                //now that we are inside the edittext, focus inside it
                val index: Int = listItemExtensions!!.getIndexOnEditorByEditText(editText)
                if (index == 0) {
                    deleteFocusedPrevious(editText)
                }
            } else {
                val index: Int? = parentView?.indexOfChild(editText)
                if (index == 0) return false
                nextFocus = index?.let { inputExtensions?.getEditTextPrevious(it) }!!

                if (nextFocus != null) {
                    deleteFocusedPrevious(editText)
                    nextFocus.setText(
                        nextFocus.getText().toString() + editText.getText().toString()
                    )
                    nextFocus.getText()?.let { nextFocus.setSelection(it.length) }
                }
            }
        }
        return false
    }

    private fun checkLastControl(): Boolean {
        val control: EditorControl = getControlTag(parentView?.getChildAt(0)) ?: return false
        when (control.Type) {
            EditorType.ul, EditorType.ol -> editorSettings.parentView?.removeAllViews()
            else -> {}
        }

        return false
    }

    var isStateFresh: Boolean
        get() = editorSettings.stateFresh
        set(stateFresh) {
            editorSettings.stateFresh = stateFresh
        }

    var isSerialRenderInProgress: Boolean
        get() = editorSettings.serialRenderInProgress
        set(serialRenderInProgress) {
            editorSettings.serialRenderInProgress = serialRenderInProgress
        }


    val placeHolder: String
        get() = editorSettings.placeHolder.toString()

    val autoFucus: Boolean
        get() = editorSettings.autoFocus

    override fun onTouch(view: View, motionEvent: MotionEvent): Boolean {
        ___onViewTouched(view, motionEvent)
        return false
    }

    companion object {
        const val TAG: String = "EDITOR"
    }
}
