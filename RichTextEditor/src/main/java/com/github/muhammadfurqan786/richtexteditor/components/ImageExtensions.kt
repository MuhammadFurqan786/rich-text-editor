package com.scraperrs.halagaty.utils.richtexteditor.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import android.text.Editable
import android.text.Html
import android.text.TextUtils
import android.text.util.Linkify
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.Nullable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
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
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Timer
import java.util.TimerTask
import java.util.UUID


class ImageExtensions(editorCore: EditorCore) : EditorComponent(editorCore) {
    private val editorCore: EditorCore = editorCore
    private var editorImageLayout: Int = R.layout.tmpl_image_view
    var requestListener: RequestListener<Drawable?>? = null
    var requestOptions: RequestOptions? = null
    var transition: DrawableTransitionOptions? = null

    @DrawableRes
    var placeholder: Int = -1

    @DrawableRes
    var errorBackground: Int = -1

    override fun getContent(view: View?): Node {
        val node: Node = getNodeInstance(view)
        val imgTag: EditorControl = view?.tag as EditorControl
        if (!TextUtils.isEmpty(imgTag.path)) {
            node.content?.add(imgTag.path!!)

            /**
             * for subtitle
             */
            val textView: EditText? = view.findViewById<EditText>(R.id.desc)
            val subTitleNode: Node = getNodeInstance(textView)
            val descTag: EditorControl = textView?.tag as EditorControl
            subTitleNode.contentStyles = descTag.editorTextStyles
            subTitleNode.textSettings = descTag.textSettings
            val desc: Editable = textView.getText()
            subTitleNode.content?.add(Html.toHtml(desc))
            node.childs = ArrayList<Node>()
            node.childs!!.add(subTitleNode)
        }
        return node
    }

    override fun getContentAsHTML(node: Node?, content: EditorContent?): String? {
        val subHtml: String? =
            componentsWrapper?.getInputExtensions()!!.getInputHtml(node?.childs!![0])
        var html: String = componentsWrapper!!.getHtmlExtensions()?.getTemplateHtml(node.type!!).toString()
        html = html.replace("{{\$url}}", node.content!![0])
        html = html.replace("{{\$img-sub}}", subHtml.toString())
        return html
    }

    override fun renderEditorFromState(node: Node?, content: EditorContent?) {
        val path: String = node?.content!![0]
        if (editorCore.renderType === RenderType.Renderer) {
            loadImage(path, node.childs?.get(0)!!)
        } else {
            val layout = insertImage(
                null,
                path,
                editorCore.childCount,
                node.childs?.get(0)?.content?.get(0),
                false
            )
            componentsWrapper?.getInputExtensions()?.applyTextSettings(
                node.childs!!.get(0),
                layout.findViewById<View>(R.id.desc) as TextView
            )
        }
    }

    override fun buildNodeFromHTML(element: Element?): Node? {
        val tag: HtmlTag = HtmlTag.valueOf(element?.tagName()!!.toLowerCase(Locale.ROOT))
        if (tag === HtmlTag.div) {
            val dataTag: String = element.attr("data-tag")
            if (dataTag == "img") {
                val img: Element = element.child(0)
                val descTag: Element = element.child(1)
                val src: String = img.attr("src")
                loadImage(src, descTag)
            }
        } else {
            val src: String = element.attr("src")
            if (element.children().size > 0) {
                val descTag: Element = element.child(1)
                loadImage(src, descTag)
            } else {
                loadImageRemote(src, null)
            }
        }
        return null
    }

    override fun init(componentsWrapper: ComponentsWrapper?) {
        this.componentsWrapper = componentsWrapper
    }

    fun setEditorImageLayout(drawable: Int) {
        this.editorImageLayout = drawable
    }

    fun openImageGallery() {
        val intent = Intent()
        intent.setType("image/*")
        intent.setAction(Intent.ACTION_GET_CONTENT)
        (editorCore.context as Activity).startActivityForResult(
            Intent.createChooser(
                intent,
                "Select an image"
            ), editorCore.PICK_IMAGE_REQUEST
        )
    }

    fun insertImage(
        image: Bitmap?,
        url: String,
        index: Int,
        subTitle: String?,
        appendTextline: Boolean
    ): View {
        var index = index
        var hasUploaded = false
        if (!TextUtils.isEmpty(url)) hasUploaded = true

        // Render(getStateFromString());
        val childLayout = (editorCore.getContext() as Activity).layoutInflater.inflate(
            this.editorImageLayout, null
        )
        val imageView = childLayout.findViewById<ImageView>(R.id.imageView)
        val lblStatus = childLayout.findViewById<TextView>(R.id.lblStatus)
        val desc: CustomEditText = childLayout.findViewById<CustomEditText>(R.id.desc)
        if (!TextUtils.isEmpty(url)) {
            loadImageUsingLib(url, imageView)
        } else {
            imageView.setImageBitmap(image)
        }
        val uuid = generateUUID()
        if (index == -1) {
            index = editorCore.determineIndex(EditorType.img)!!
        }
        showNextInputHint(index)
        editorCore.parentView?.addView(childLayout, index)

        //      _Views.add(childLayout);

        // set the imageId,so we can recognize later after upload
        childLayout.tag = createImageTag(if (hasUploaded) url else uuid)
        desc.tag = createSubTitleTag()


        desc.setOnFocusChangeListener { v, hasFocus ->
            if (!hasFocus) {
                desc.clearFocus()
            } else {
                editorCore.activeView =desc
            }
        }

        if (editorCore.isLastRow(childLayout) && appendTextline) {
            componentsWrapper?.getInputExtensions()?.insertEditText(index + 1, null, "")
        }
        if (!TextUtils.isEmpty(subTitle)) componentsWrapper?.getInputExtensions()
            ?.setText(desc, subTitle!!)
        if (editorCore.renderType === RenderType.Editor) {
            BindEvents(childLayout)
            if (!hasUploaded) {
                lblStatus.visibility = View.VISIBLE
                childLayout.findViewById<View>(R.id.progress).visibility =
                    View.VISIBLE
                editorCore.editorListener?.onUpload(image, uuid)
            }
        } else {
            desc.setEnabled(false)
            lblStatus.visibility = View.GONE
        }

        return childLayout
    }

    private fun showNextInputHint(index: Int) {
        val view: View = editorCore.parentView!!.getChildAt(index)
        val type: EditorType? = editorCore.getControlType(view)
        if (type !== EditorType.INPUT) return
        val tv = view as TextView
        tv.setHint(editorCore.placeHolder)
        Linkify.addLinks(tv, Linkify.ALL)
    }

    private fun hideInputHint(index: Int) {
        val view: View = editorCore.parentView!!.getChildAt(index)
        val type: EditorType? = editorCore.getControlType(view)
        if (type !== EditorType.INPUT) return

        var hint: String? = editorCore.placeHolder
        if (index > 0) {
            val prevView: View = editorCore.parentView!!.getChildAt(index - 1)
            val prevType: EditorType? = editorCore.getControlType(prevView)
            if (prevType === EditorType.INPUT) hint = null
        }
        val tv = view as TextView
        tv.hint = hint
    }

    fun generateUUID(): String {
        val df: DateFormat = SimpleDateFormat("yyyyMMddHHmmss")
        val sdt = df.format(Date(System.currentTimeMillis()))
        val x = UUID.randomUUID()
        val y = x.toString().split("-".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        return y[y.size - 1] + sdt
    }

    fun createSubTitleTag(): EditorControl {
        val subTag: EditorControl = editorCore.createTag(EditorType.IMG_SUB)
        subTag.textSettings = TextSettings("#5E5E5E")
        return subTag
    }

    fun createImageTag(path: String): EditorControl {
        val control: EditorControl = editorCore.createTag(EditorType.img)
        control.path = path
        return control
    }

    /*
      /used by the renderer to render the image from the Node
    */
    fun loadImage(_path: String, node: Node) {
        val desc: String = node.content!![0]
        val childLayout = loadImageRemote(_path, desc)
        val text: CustomEditText = childLayout.findViewById<CustomEditText>(R.id.desc)
        if (!TextUtils.isEmpty(desc)) {
            componentsWrapper?.getInputExtensions()?.applyTextSettings(node, text)
        }
    }

    fun loadImage(_path: String, node: Element?) {
        var desc: String? = null
        if (node != null) {
            desc = node.html()
        }
        val childLayout = loadImageRemote(_path, desc)
        val text: CustomEditText = childLayout.findViewById<CustomEditText>(R.id.desc)
        if (node != null) {
            componentsWrapper?.getInputExtensions()?.applyStyles(text, node)
        }
    }

    fun loadImageRemote(_path: String, desc: String?): View {
        val childLayout = (editorCore.getContext() as Activity).layoutInflater.inflate(
            this.editorImageLayout, null
        )
        val imageView = childLayout.findViewById<ImageView>(R.id.imageView)
        val text: CustomEditText = childLayout.findViewById<CustomEditText>(R.id.desc)

        childLayout.tag = createImageTag(_path)
        text.setTag(createSubTitleTag())
        if (!TextUtils.isEmpty(desc)) {
            if (desc != null) {
                componentsWrapper?.getInputExtensions()?.setText(text, desc)
            }
        }
        text.setEnabled(editorCore.renderType === RenderType.Editor)
        loadImageUsingLib(_path, imageView)
        editorCore.parentView?.addView(childLayout)

        if (editorCore.renderType === RenderType.Editor) {
            BindEvents(childLayout)
        }

        return childLayout
    }


    @SuppressLint("CheckResult")
    fun loadImageUsingLib(path: String?, imageView: ImageView) {
        if (requestListener == null) {
            requestListener = object : RequestListener<Drawable?> {
                override fun onLoadFailed(
                    @Nullable e: GlideException?,
                    model: Any?,
                    target: Target<Drawable?>,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable?>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    return false
                }
            }
        }


        if (placeholder == -1) {
            placeholder = R.drawable.image_placeholder
        }

        if (errorBackground == -1) {
            errorBackground = R.drawable.error_background
        }

        if (requestOptions == null) {
            requestOptions = RequestOptions()
        }

        requestOptions!!.placeholder(placeholder)
        requestOptions!!.error(errorBackground)

        if (transition == null) {
            transition = DrawableTransitionOptions.withCrossFade().crossFade(1000)
        }
        Glide.with(imageView.context)
            .load(path)
            .transition(transition!!)
            .fitCenter()
            .diskCacheStrategy(DiskCacheStrategy.ALL) //No disk cache
            .listener(requestListener)
            .apply(requestOptions!!)
            .into(imageView)
    }


    fun findImageById(imageId: String?): View? {
        for (i in 0 until editorCore.parentChildCount!!) {
            val view: View = editorCore.parentView!!.getChildAt(i)
            val control: EditorControl? = editorCore.getControlTag(view)
            if (!TextUtils.isEmpty(control?.path) && control?.path.equals(imageId)) return view
        }
        return null
    }

    fun onPostUpload(url: String, imageId: String?) {
        val view = findImageById(imageId)
        if (view == null) {
            Log.e("onPostUpload", "View not found for imageId: $imageId")
            return
        }

        val lblStatus = view.findViewById<View>(R.id.lblStatus) as? TextView
        if (lblStatus == null) {
            Log.e("onPostUpload", "TextView with R.id.lblStatus not found in the view.")
            return
        }

        lblStatus.text = if (!TextUtils.isEmpty(url)) "Upload complete" else "Upload failed"

        if (!TextUtils.isEmpty(url)) {
            val control: EditorControl = editorCore.createTag(EditorType.img)
            control.path = url
            view.tag = control

            // Hide status label after a delay
            val timerTask: TimerTask = object : TimerTask() {
                override fun run() {
                    (editorCore.context as Activity).runOnUiThread {
                        lblStatus.visibility = View.GONE
                    }
                }
            }
            Timer().schedule(timerTask, 3000)
        }

        view.findViewById<View>(R.id.progress)?.visibility = View.GONE
    }



    private fun BindEvents(layout: View) {
        val imageView = layout.findViewById<ImageView>(R.id.imageView)
        val btn_remove = layout.findViewById<View>(R.id.btn_remove)

        btn_remove.setOnClickListener {
            val index: Int = editorCore.parentView!!.indexOfChild(layout)
            editorCore.parentView?.removeView(layout)
            hideInputHint(index)
            componentsWrapper?.getInputExtensions()?.setFocusToPrevious(index)
        }

        layout.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                if (event.action == MotionEvent.ACTION_UP) {
                    val paddingTop = view.paddingTop
                    val paddingBottom = view.paddingBottom
                    val height = view.height
                    if (event.getY() < paddingTop) {
                        editorCore.___onViewTouched(
                            0,
                            editorCore.parentView!!.indexOfChild(layout)
                        )
                    } else if (event.y > height - paddingBottom) {
                        editorCore.___onViewTouched(
                            1,
                            editorCore.parentView!!.indexOfChild(layout)
                        )
                    } else {
                    }
                    return false
                }
                return true //hmmmm....
            }
        })

        imageView.setOnClickListener { btn_remove.visibility = View.VISIBLE }
        imageView.setOnFocusChangeListener { v, hasFocus ->
            btn_remove.visibility =
                if (hasFocus) View.VISIBLE else View.GONE
        }
    }
}