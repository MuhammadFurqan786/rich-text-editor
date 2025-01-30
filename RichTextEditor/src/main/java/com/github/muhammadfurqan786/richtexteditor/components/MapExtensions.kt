package com.scraperrs.halagaty.utils.richtexteditor.components

import android.app.Activity
import android.text.Editable
import android.view.View
import android.widget.ImageView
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


class MapExtensions(editorCore: EditorCore) : EditorComponent(editorCore) {
    var editorCore: EditorCore = editorCore
    private var mapExtensionTemplate: Int = R.layout.tmpl_image_view

    override fun getContent(view: View?): Node {
        val node: Node = getNodeInstance(view)

        // Safely retrieve the mapTag using safe cast
        val mapTag = (view?.tag as? EditorControl) ?: return node  // Return the node if tag is not of type EditorControl

        // Safely retrieve desc using CustomEditText
        val desc: Editable? = (view.findViewById<View>(R.id.desc) as? CustomEditText)?.getText()

        // Ensure content is not null and add elements to it
        node.content?.apply {
            mapTag.Cords?.let { add(it) } // Assuming Cords is a valid property of EditorControl
            add(desc?.takeIf { it.isNotEmpty() }?.toString() ?: "")  // Only add non-empty desc, else add an empty string
        }

        return node
    }


    override fun getContentAsHTML(node: Node?, content: EditorContent?): String {
        val templateHtml = componentsWrapper?.getHtmlExtensions()?.getTemplateHtml(node?.type)
            ?: return ""  // Return empty string if templateHtml is null

        val cordsUri = node?.content?.getOrNull(0)
            ?.let { componentsWrapper?.getMapExtensions()?.getCordsAsUri(it) }
            ?: ""  // Default to empty string if cordsUri is null

        val desc =
            node?.content?.getOrNull(1) ?: ""  // Default to empty string if description is null

        return templateHtml
            .replace("{{\$content}}", cordsUri.toString())
            .replace("{{\$desc}}", desc)
    }


    override fun renderEditorFromState(node: Node?, content: EditorContent?) {
        if (node != null) {
            node.content?.let { insertMap(it[0], it[1], true) }
        }
    }

    override fun buildNodeFromHTML(element: Element?): Node? {
        return null
    }

    override fun init(componentsWrapper: ComponentsWrapper?) {
        this.componentsWrapper = componentsWrapper
    }

    fun setMapViewTemplate(drawable: Int) {
        this.mapExtensionTemplate = drawable
    }


    fun getMapStaticImgUri(cords: String, width: Int): String {
        val builder = StringBuilder()
        builder.append("http://maps.google.com/maps/api/staticmap?")
        builder.append("size=" + width.toString() + "x400&zoom=15&sensor=true&markers=" + cords)
        return builder.toString()
    }

    fun insertMap(cords: String, desc: String?, insertEditText: Boolean) {
        // Split coordinates (lat, lng) safely and trim any whitespace
        val coordinates = cords.split(",").map { it.trim() }
        val lat = coordinates.getOrNull(0) ?: return  // If no lat, return early
        val lng = coordinates.getOrNull(1) ?: return  // If no lng, return early

        // Get screen width for map image size
        val size: IntArray = Utilities.getScreenDimension(editorCore.getContext())
        val width = size[0]

        // Inflate the map template
        val childLayout = (editorCore.getContext() as Activity).layoutInflater.inflate(
            this.mapExtensionTemplate, null
        )

        // Load map image into ImageView
        val imageView = childLayout.findViewById<ImageView>(R.id.imageView)
        componentsWrapper?.getImageExtensions()?.loadImageUsingLib(
            getMapStaticImgUri("$lat,$lng", width),
            imageView
        )

        // Handle description: Set text and disable if in renderer mode
        val editText: CustomEditText = childLayout.findViewById(R.id.desc)
        if (editorCore.renderType == RenderType.Renderer) {
            editText.setText(desc)
            editText.isEnabled = false
        }

        // Set up remove button
        val btn = childLayout.findViewById<View>(R.id.btn_remove)
        imageView.setOnClickListener { btn.visibility = View.VISIBLE }
        imageView.onFocusChangeListener = View.OnFocusChangeListener { _, hasFocus ->
            btn.visibility = if (hasFocus) View.VISIBLE else View.INVISIBLE
        }
        btn.setOnClickListener {
            editorCore.parentView?.removeView(childLayout)
        }

        // Create and tag the editor control for the map
        val control: EditorControl = editorCore.createTag(EditorType.map)
        control.Cords = cords
        childLayout.tag = control

        // Determine the correct index to insert the map
        val index: Int? = editorCore.determineIndex(EditorType.map)
        if (index != null) {
            editorCore.parentView?.addView(childLayout, index)
        }

        // Insert edit text if requested
        if (insertEditText) {
            if (index != null) {
                componentsWrapper?.getInputExtensions()?.insertEditText(index + 1, null, "")
            }
        }
    }


    fun loadMapActivity() {
        // Intent intent=new Intent(this.editorCore.getContext(), MapsActivity.class);
        // ((Activity) this.editorCore.getContext()).startActivityForResult(intent, 123);
    }

    fun getCordsAsUri(s: String): CharSequence {
        return getMapStaticImgUri(s, 800)
    }
}
