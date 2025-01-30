package com.scraperrs.halagaty.utils.richtexteditor.components

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Handler
import android.text.Editable
import android.text.Html
import android.text.Spanned
import android.text.TextUtils
import android.text.TextWatcher
import android.text.util.Linkify
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import com.scraperrs.halagaty.R
import com.github.muhammadfurqan786.richtexteditor.EditorComponent
import com.github.muhammadfurqan786.richtexteditor.EditorCore
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorContent
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorControl
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorType
import com.scraperrs.halagaty.utils.richtexteditor.models.HtmlTag
import com.scraperrs.halagaty.utils.richtexteditor.models.Node
import com.scraperrs.halagaty.utils.richtexteditor.models.RenderType
import com.scraperrs.halagaty.utils.richtexteditor.models.TextSettings
import org.jsoup.nodes.Element
import java.util.Locale

class ListItemExtensions(editorCore: EditorCore) : EditorComponent(editorCore) {
    var editorCore: EditorCore = editorCore
    private var listItemTemplate: Int = R.layout.tmpl_list_item
    private var lineSpacing = -1f

    override fun getContent(view: View?): Node? {
        val node: Node = getNodeInstance(view)
        node.childs = ArrayList<Node>()
        val table = view as TableLayout
        val _rowCount = table.childCount
        for (j in 0 until _rowCount) {
            val row = table.getChildAt(j)
            val node1: Node = getNodeInstance(row)
            val li: EditText = row.findViewById<EditText>(R.id.txtText)
            val liTag: EditorControl = li.tag as EditorControl
            node1.contentStyles = liTag.editorTextStyles
            node1.content?.add(Html.toHtml(li.getText()))
            node1.textSettings = liTag.textSettings
            node1.content?.add(Html.toHtml(li.getText()))
            node.childs!!.add(node1)
        }
        return node
    }

    override fun getContentAsHTML(node: Node?, content: EditorContent?): String? {
        val count: Int = node?.childs!!.size
        var tmpl_parent: String? =
            componentsWrapper?.getHtmlExtensions()?.getTemplateHtml(node?.type)
        val childBlock = StringBuilder()
        for (i in 0 until count) {
            val html: String? =
                componentsWrapper?.getInputExtensions()!!.getInputHtml(node.childs!!.get(i))
            childBlock.append(html)
        }
        tmpl_parent = tmpl_parent?.replace("{{\$content}}", childBlock.toString())
        return tmpl_parent
    }

    override fun renderEditorFromState(node: Node?, content: EditorContent?) {
        if (content != null) {
            if (node != null) {
                onRenderfromEditorState(content, node)
            }
        }
    }

    override fun buildNodeFromHTML(element: Element?): Node? {
        val tag: HtmlTag = HtmlTag.valueOf(element?.tagName()!!.toLowerCase(Locale.ROOT))
        RenderList(tag === HtmlTag.ol, element)
        return null
    }

    override fun init(componentsWrapper: ComponentsWrapper?) {
        this.componentsWrapper = componentsWrapper
    }

    fun setListItemTemplate(drawable: Int) {
        this.listItemTemplate = drawable
    }

    fun insertList(Index: Int, isOrdered: Boolean, text: String?): TableLayout {
        val table = createTable()
        editorCore.parentView!!.addView(table, Index)
        table.tag = editorCore.createTag(if (isOrdered) EditorType.ol else EditorType.ul)
        addListItem(table, isOrdered, text)
        return table
    }

    fun createTable(): TableLayout {
        val table = TableLayout(editorCore.context)
        table.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.FILL_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        table.setPadding(30, 10, 10, 10)
        return table
    }


    fun addListItem(layout: TableLayout, isOrdered: Boolean, text: String?): View {
        val childLayout = (editorCore.getContext() as Activity).layoutInflater.inflate(
            this.listItemTemplate, null
        )
        val editText: CustomEditText = childLayout.findViewById<CustomEditText>(R.id.txtText)
        val _order = childLayout.findViewById<View>(R.id.lblOrder) as TextView
        _order.setTypeface(
            Typeface.create(
                componentsWrapper?.getInputExtensions()?.getFontFace(),
                Typeface.BOLD
            )
        )
        editText.setTypeface(
            Typeface.create(
                componentsWrapper?.getInputExtensions()?.getFontFace(),
                Typeface.NORMAL
            )
        )
        if (isOrdered) {
            val count = layout.childCount
            _order.text = (count + 1).toString() + "."
        }
        if (editorCore.renderType === RenderType.Editor) {
            componentsWrapper?.getInputExtensions()?.normalTextSize?.toFloat()?.let {
                editText.setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    it
                )
            }
            editText.setTextColor(
                Color.parseColor(
                    componentsWrapper?.getInputExtensions()?.defaultTextColor
                )
            )
            if (this.lineSpacing != -1f) componentsWrapper?.getInputExtensions()?.setLineSpacing(
                editText,
                this.lineSpacing
            )
            val tag: EditorControl =
                editorCore.createTag(if (isOrdered) EditorType.OL_LI else EditorType.UL_LI)
            tag.textSettings =
                TextSettings(componentsWrapper?.getInputExtensions()?.defaultTextColor.toString())
            editText.tag = tag
            childLayout.tag = tag
            editText.setTypeface(
                componentsWrapper?.getInputExtensions()
                    ?.getTypeface(InputExtensions.CONTENT, Typeface.NORMAL)
            )
            editorCore.activeView = editText
            if (text != null) {
                componentsWrapper?.getInputExtensions()?.setText(editText, text)
            }
            editText.setOnClickListener(View.OnClickListener { v ->
                editorCore.activeView = v
                //   toggleToolbarProperties(v,null);
            })
            editText.setOnFocusChangeListener { v, hasFocus ->
                if (hasFocus) {
                    editorCore.activeView = v
                }
            }
            editText.setOnKeyListener(View.OnKeyListener { v, keyCode, event ->
                editorCore.onKey(
                    v,
                    keyCode,
                    event,
                    editText
                )
            })

            editText.addTextChangedListener(object : TextWatcher {
                override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                    //                if (s.length() == 0) {
                    //                    deleteFocusedPrevious(editText);
                    //                }
                }

                override fun beforeTextChanged(
                    s: CharSequence, start: Int, count: Int,
                    after: Int
                ) {
                }

                override fun afterTextChanged(s: Editable) {
                    var text = Html.toHtml(editText.getText())
                    if (s.isNotEmpty()) {
                        if (s[s.length - 1] == '\n') {
                            text = text.replace("<br>".toRegex(), "")
                            val _row = editText.getParent() as TableRow
                            val _table = _row.parent as TableLayout
                            val type: EditorType? = editorCore.getControlType(_table)
                            if (s.length == 0 || s.toString() == "\n") {
                                val index: Int = editorCore.parentView!!.indexOfChild(_table)
                                _table.removeView(_row)
                                componentsWrapper?.getInputExtensions()
                                    ?.insertEditText(index + 1, "", "")
                            } else {
                                val `__`: Spanned = Html.fromHtml(text)
                                val toReplace: CharSequence =
                                    componentsWrapper?.getInputExtensions()!!
                                        .noTrailingwhiteLines(`__`)

                                if (toReplace.isNotEmpty()) {
                                    editText.setText(toReplace)
                                } else {
                                    editText.getText()?.clear()
                                }

                                val index = _table.indexOfChild(_row)
                                //  insertEditText(index + 1, "");
                                addListItem(_table, type === EditorType.ol, "")
                            }
                        }
                    }
                }
            })

            val handler = Handler()
            handler.postDelayed({
                editText.requestFocus()
                val mgr = editorCore.activity
                    .getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                mgr.showSoftInput(
                    editText,
                    InputMethodManager.SHOW_IMPLICIT
                )
                editText.setSelection(editText.getText()!!.length)
            }, 0)
        } else {
            val textView = childLayout.findViewById<TextView>(R.id.lblText)
            textView.setTypeface(
                componentsWrapper?.getInputExtensions()!!
                    .getTypeface(InputExtensions.CONTENT, Typeface.NORMAL)
            )

            /*
            It's a renderer, so instead of EditText,render TextView
             */
            if (!TextUtils.isEmpty(text)) {
                if (text != null) {
                    componentsWrapper?.getInputExtensions()!!.setText(textView, text)
                }
            }
            textView.setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                componentsWrapper?.getInputExtensions()!!.normalTextSize.toFloat()
            )
            if (this.lineSpacing != -1f) componentsWrapper?.getInputExtensions()!!.setLineSpacing(
                textView,
                this.lineSpacing
            )
            textView.visibility = View.VISIBLE
            Linkify.addLinks(textView, Linkify.ALL)
            editText.visibility = View.GONE
        }
        layout.addView(childLayout)
        return childLayout
    }

    fun convertListToNormalText(_table: TableLayout, startIndex: Int) {
        var tableChildCount = _table.childCount
        var i = startIndex
        while (i < tableChildCount) {
            val _childRow = _table.getChildAt(i)
            _table.removeView(_childRow)
            val text = getTextFromListItem(_childRow)
            val Index: Int = editorCore.parentView!!.indexOfChild(_table)
            componentsWrapper?.getInputExtensions()!!.insertEditText(Index + 1, "", text)
            i -= 1
            tableChildCount -= 1
            i++
        }

        //if item is the last in the table, remove the table from parent
        if (_table.childCount == 0) {
            editorCore.parentView!!.removeView(_table)
        }
    }

    fun convertListToOrdered(_table: TableLayout) {
        val type: EditorControl = editorCore.createTag(EditorType.ol)
        _table.tag = type
        for (i in 0 until _table.childCount) {
            val _childRow = _table.getChildAt(i)
            val editText = _childRow.findViewById<View>(R.id.txtText) as CustomEditText
            editText.setTag(editorCore.createTag(EditorType.OL_LI))
            _childRow.tag = editorCore.createTag(EditorType.OL_LI)
            val _bullet = _childRow.findViewById<View>(R.id.lblOrder) as TextView
            _bullet.text = (i + 1).toString() + "."
        }
    }


    fun convertListToUnordered(_table: TableLayout) {
        val type: EditorControl = editorCore.createTag(EditorType.ul)
        _table.tag = type
        for (i in 0 until _table.childCount) {
            val _childRow = _table.getChildAt(i)
            val _EditText = _childRow.findViewById<View>(R.id.txtText) as CustomEditText
            _EditText.setTag(editorCore.createTag(EditorType.UL_LI))
            _childRow.tag = editorCore.createTag(EditorType.UL_LI)
            val _bullet = _childRow.findViewById<View>(R.id.lblOrder) as TextView
            _bullet.text = "•"
        }
    }


    fun getTextFromListItem(row: View): String {
        val _text = row.findViewById<View>(R.id.txtText) as CustomEditText
        return _text.getText().toString()
    }

    fun insertlist(isOrdered: Boolean) {
        val activeView: View? = editorCore.activeView
        val currentFocus: EditorType? = editorCore.getControlType(activeView)
        if (currentFocus === EditorType.UL_LI && !isOrdered) {
            /* this means, current focus is on n unordered list item, since user clicked
                 on unordered list icon, loop through the parents childs and convert each list item into normal edittext
                 *
                 */
            val _row = activeView?.parent as TableRow
            val _table = _row.parent as TableLayout
            convertListToNormalText(_table, _table.indexOfChild(_row))

            /* this means, current focus is on n unordered list item, since user clicked
                 on unordered list icon, loop through the parents childs and convert each list item into normal edittext
                 *
                 */
        } else if (currentFocus === EditorType.UL_LI && isOrdered) {
            /*
                        * user clicked on ordered list item. since it's an unordered list, you need to loop through each and convert each
                        * item into an ordered list.
                        * */

            val _row = activeView?.parent as TableRow
            val _table = _row.parent as TableLayout
            convertListToOrdered(_table)
            /*
             * user clicked on ordered list item. since it's an unordered list, you need to loop through each and convert each
             * item into an ordered list.
             * */
        } else if (currentFocus === EditorType.OL_LI && isOrdered) {
            /*
             *
             * this means the item was an ordered list, you need to convert the item into a normal EditText
             *
             * */
            val _row = activeView?.parent as TableRow
            val _table = _row.parent as TableLayout
            convertListToNormalText(_table, _table.indexOfChild(_row))
            /*
             *
             * this means the item was an ordered list, you need to convert the item into a normal EditText
             *
             * */
        } else if (currentFocus === EditorType.OL_LI && !isOrdered) {
            /*
             *
             * this means the item was an ordered list, you need to convert the item into an unordered list
             *
             * */

            val _row = activeView?.parent as TableRow
            val _table = _row.parent as TableLayout
            convertListToUnordered(_table)
            /*
             *
             * this means the item was an ordered list, you need to convert the item into an unordered list
             *
             * */
        } else if (isOrdered) {
            /*
             *
             * it's a normal edit text, convert it into an ordered list. but first check index-1, if it's ordered, should follow the order no.
             * if it's unordered, convert all of em to ordered.
             *
             * */
            val index_of_activeView: Int =
                editorCore.parentView!!.indexOfChild(editorCore.activeView)
            val Index: Int? = editorCore.determineIndex(EditorType.OL_LI)
            //check if the active view has content
            val view: View = editorCore.parentView!!.getChildAt(Index!!)
            if (view != null) {
                val type: EditorType? =
                    editorCore.getControlType(view) //if then, get the type of that view, this behaviour is so, if that line has text,
                // it needs to be converted to list item
                if (type === EditorType.INPUT) {
                    val text: String = (view as CustomEditText).getText()
                        .toString() //get the text, if not null, replace it with list item
                    editorCore.parentView!!.removeView(view)

                    if (Index == 0) {
                        insertList(Index, isOrdered, text)
                    } else if (editorCore.getControlType(
                            editorCore.parentView!!.getChildAt(index_of_activeView - 1)
                        ) === EditorType.ol
                    ) {
                        val _table = editorCore.parentView!!
                            .getChildAt(index_of_activeView - 1) as TableLayout
                        addListItem(_table, isOrdered, text)
                    } else {
                        insertList(Index, isOrdered, text)
                    }
                } else {
                    insertList(Index, isOrdered, "") //otherwise
                }
            } else {
                insertList(Index, isOrdered, "")
            }
        } else {
            /*
             *
             * it's a normal edit text, convert it into an un-ordered list
             *
             * */

            val Index: Int? = editorCore.determineIndex(EditorType.UL_LI)
            //check if the active view has content
            val view: View = editorCore.parentView!!.getChildAt(Index!!)
            if (view != null) {
                val type: EditorType? =
                    editorCore.getControlType(view) //if then, get the type of that view, this behaviour is so, if that line has text,
                // it needs to be converted to list item
                if (type === EditorType.INPUT) {
                    val text: String = (view as EditText).getText()
                        .toString() //get the text, if not null, replace it with list item
                    editorCore.parentView!!.removeView(view)
                    insertList(Index, false, text)
                } else {
                    insertList(Index, false, "") //otherwise
                }
            } else {
                insertList(Index, false, "")
            }
        }
    }


    private fun rearrangeColumns(_table: TableLayout) {
        //TODO, make sure that if OL, all the items are ordered numerically
        for (i in 0 until _table.childCount) {
            val tableRow = _table.getChildAt(i) as TableRow
            val _bullet = tableRow.findViewById<View>(R.id.lblOrder) as TextView
            _bullet.text = (i + 1).toString() + "."
        }
    }


    fun validateAndRemoveLisNode(view: View, contentType: EditorControl) {
        /*
         *
         * If the person was on an active ul|li, move him to the previous node
         *
         */
        val _row = view.parent as TableRow
        val _table = _row.parent as TableLayout
        val indexOnList = _table.indexOfChild(_row)
        _table.removeView(_row)
        if (indexOnList > 0) {
            /**
             * check if the index of the deleted row is <0, if so, move the focus to the previous li
             */
            val focusrow = _table.getChildAt(indexOnList - 1) as TableRow
            val text: EditText = focusrow.findViewById<View>(R.id.txtText) as EditText
            /**
             * Rearrange the nodes
             */
            if (contentType.Type === EditorType.OL_LI) {
                rearrangeColumns(_table)
            }
            if (text.requestFocus()) {
                text.setSelection(text.getText().length)
            }
        } else {
            /**
             * The removed row was first on the list. delete the list, and set the focus to previous element on the editor
             */
            editorCore.removeParent(_table)
        }
    }

    fun setFocusToList(view: View, position: Int) {
        val tableLayout = view as TableLayout
        val count = tableLayout.childCount
        if (tableLayout.childCount > 0) {
            val tableRow =
                tableLayout.getChildAt(if (position == POSITION_START) 0 else count - 1) as TableRow
            if (tableRow != null) {
                val editText: EditText = tableRow.findViewById<View>(R.id.txtText) as EditText
                if (editText.requestFocus()) {
                    editText.setSelection(editText.getText().length)
                }
            }
        }
    }


    fun getIndexOnEditorByEditText(customEditText: CustomEditText): Int {
        val tableRow = customEditText.parent as TableRow
        val tableLayout = tableRow.parent as TableLayout
        val indexOnTable = tableLayout.indexOfChild(tableRow)
        return indexOnTable
    }

    fun setFocusToSpecific(customEditText: CustomEditText): CustomEditText? {
        val tableRow = customEditText.parent as TableRow
        val tableLayout = tableRow.parent as TableLayout
        val indexOnTable = tableLayout.indexOfChild(tableRow)
        if (indexOnTable == 0) {
            //what if index is 0, get the previous on edittext
        }
        val prevRow = tableLayout.getChildAt(indexOnTable - 1) as TableRow
        if (prevRow != null) {
            val editText = tableRow.findViewById<View>(R.id.txtText) as CustomEditText
            if (editText.requestFocus()) {
                editText.setSelection(editText.getText()!!.length)
            }
            return editText
        }
        return null
    }

    fun applyStyles(view: View, element: Element?) {
        val textView = if (editorCore.renderType === RenderType.Editor) {
            view.findViewById<TextView>(R.id.txtText)
        } else {
            view.findViewById<TextView>(R.id.lblText)
        }
        componentsWrapper?.getInputExtensions()!!.applyStyles(textView, element)
    }


    fun onRenderfromEditorState(_state: EditorContent, item: Node) {
        var _layout: TableLayout? = null
        var listItemView: View? = null
        for (i in 0 until item.childs!!.size) {
            if (i == 0) {
                _layout = insertList(
                    _state.nodes!!.indexOf(item),
                    item.type === EditorType.ol,
                    item.childs?.get(0)?.content?.get(0)
                )
            } else {
                listItemView = addListItem(
                    _layout!!,
                    item.type === EditorType.ol,
                    item.childs!![i].content?.get(0)
                )
            }

            if (i == 0) {
                listItemView = _layout
            }

            var tv = if (editorCore.renderType === RenderType.Renderer) {
                listItemView!!.findViewById<TextView>(R.id.lblText)
            } else {
                listItemView!!.findViewById<TextView>(R.id.txtText)
            }


            if (item.childs!![i].contentStyles != null) {
                for (style in item.childs!![i].contentStyles!!) {
                    tv.tag = editorCore.createTag(EditorType.UL_LI)
                    componentsWrapper?.getInputExtensions()?.UpdateTextStyle(style, tv)
                }
            }
            if (!TextUtils.isEmpty(item.childs!![i].textSettings?.textColor)) {
                tv.setTextColor(Color.parseColor(item.childs!![i].textSettings?.textColor))
            }
        }
    }

    fun RenderList(isOrdered: Boolean, element: Element) {
        if (element.children().size > 0) {
            var li: Element = element.child(0)
            var text: String = componentsWrapper?.getHtmlExtensions()!!.getHtmlSpan(li)
            val layout: TableLayout? = componentsWrapper?.getListItemExtensions()
                ?.insertList(editorCore.parentChildCount!!, isOrdered, text)
            for (i in 1 until element.children().size) {
                li = element.child(i)
                text = componentsWrapper?.getHtmlExtensions()!!.getHtmlSpan(li)
                val view: View? =
                    layout?.let {
                        componentsWrapper?.getListItemExtensions()!!
                            .addListItem(it, isOrdered, text)
                    }
                if (view != null) {
                    componentsWrapper?.getListItemExtensions()!!.applyStyles(view, li)
                }
            }
        }
    }

    fun setLineSpacing(lineSpacing: Float) {
        this.lineSpacing = lineSpacing
    }

    companion object {
        const val POSITION_START: Int = 0
        const val POSITION_END: Int = 1
    }
}
