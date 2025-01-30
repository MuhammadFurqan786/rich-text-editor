package com.scraperrs.halagaty.utils.richtexteditor.utilities

import android.content.Context
import android.view.ViewGroup
import android.widget.LinearLayout
import com.scraperrs.halagaty.utils.richtexteditor.models.HtmlTag


class HtmlParser(private val context: Context) {
    var parentView: LinearLayout = LinearLayout(this.context)

    init {
        val params: LinearLayout.LayoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        parentView.setLayoutParams(params)
    }


    companion object {
        fun matchesTag(test: String?): Boolean {
            for (tag in HtmlTag.entries) {
                if (tag.name == test) {
                    return true
                }
            }
            return false
        }
    }
}

