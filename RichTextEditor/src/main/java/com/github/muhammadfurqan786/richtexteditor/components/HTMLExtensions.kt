package com.scraperrs.halagaty.utils.richtexteditor.components


import com.github.muhammadfurqan786.richtexteditor.EditorCore
import com.scraperrs.halagaty.utils.richtexteditor.models.EditorType
import com.scraperrs.halagaty.utils.richtexteditor.models.HtmlTag
import org.jsoup.nodes.Element
import org.jsoup.parser.Tag


class HTMLExtensions(var editorCore: EditorCore) {


    fun getStyleMap(element: Element): Map<String, String> {
        val keymaps: MutableMap<String, String> = HashMap()
        if (!element.hasAttr("style")) {
            return keymaps
        }
        val styleStr: String =
            element.attr("style") // => margin-top:10px;color:#fcc;border-bottom:1px solid #ccc; background-color: #333; text-align:center
        val keys = styleStr.split(":".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        var split: Array<String>
        if (keys.size > 1) {
            for (i in keys.indices) {
                if (i % 2 != 0) {
                    split =
                        keys[i].split(";".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                    if (split.size == 1) break
                    keymaps[split[1].trim { it <= ' ' }] =
                        keys[i + 1].split(";".toRegex()).dropLastWhile { it.isEmpty() }
                            .toTypedArray()[0]
                            .trim { it <= ' ' }
                } else {
                    split =
                        keys[i].split(";".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
                    if (i + 1 == keys.size) break
                    keymaps[keys[i].split(";".toRegex()).dropLastWhile { it.isEmpty() }
                        .toTypedArray()[split.size - 1].trim { it <= ' ' }] =
                        keys[i + 1].split(";".toRegex()).dropLastWhile { it.isEmpty() }
                            .toTypedArray()[0]
                            .trim { it <= ' ' }
                }
            }
        }
        return keymaps
    }

    fun getHtmlSpan(element: Element): String {
        val el: Element = Element(Tag.valueOf("span"), "")
        el.attributes().put("style", element.attr("style"))
        el.html(element.html())
        return el.toString()
    }

    private fun hasChildren(element: Element): Boolean {
        return element.allElements.size > 0
    }


    fun getTemplateHtml(child: EditorType?): String? {
        var template: String? = null
        when (child) {
            EditorType.INPUT -> template =
                "<{{\$tag}} data-tag=\"input\" {{\$style}}>{{\$content}}</{{\$tag}}>"

            EditorType.hr -> template = "<hr data-tag=\"hr\"/>"
            EditorType.img -> template = "<div data-tag=\"img\"><img src=\"{{\$url}}\" />{{\$img-sub}}</div>"
            EditorType.IMG_SUB -> template =
                "<{{\$tag}} data-tag=\"img-sub\" {{\$style}} class=\"editor-image-subtitle\">{{\$content}}</{{\$tag}}>"

            EditorType.map -> template =
                "<div data-tag=\"map\"><img src=\"{{\$content}}\" /><span text-align:'center' {{\$style}}>{{\$desc}}</span></div>"

            EditorType.ol -> template = "<ol data-tag=\"ol\">{{\$content}}</ol>"
            EditorType.ul -> template = "<ul data-tag=\"ul\">{{\$content}}</ul>"
            EditorType.OL_LI, EditorType.UL_LI -> {
                val dataTag =
                    if (child === EditorType.OL_LI) "data-tag=\"list-item-ol\"" else "data-tag=\"list-item-ul\""
                template = "<li $dataTag><{{\$tag}} {{\$style}}>{{\$content}}</{{\$tag}}></li>"
            }

            else -> {}
        }
        return template
    }

    companion object {
        @JvmStatic
        fun matchesTag(test: String?): Boolean {
            for (tag in HtmlTag.values()) {
                if (tag.name == test) {
                    return true
                }
            }
            return false
        }
    }
}