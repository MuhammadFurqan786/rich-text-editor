package com.scraperrs.halagaty.utils.richtexteditor.components

class ComponentsWrapper(
    inputExtensions: InputExtensions?,
    dividerExtensions: DividerExtensions?,
    htmlExtensions: HTMLExtensions?,
    imageExtensions: ImageExtensions?,
    listItemExtensions: ListItemExtensions?,
    mapExtensions: MapExtensions?,
    macroExtensions: MacroExtensions?
) {
    private val inputExtensions: InputExtensions? = inputExtensions
    private val dividerExtensions: DividerExtensions? = dividerExtensions
    private val htmlExtensions: HTMLExtensions? = htmlExtensions
    private val imageExtensions: ImageExtensions? = imageExtensions
    private val listItemExtensions: ListItemExtensions? = listItemExtensions
    private val mapExtensions: MapExtensions? = mapExtensions
    private val macroExtensions: MacroExtensions? = macroExtensions

    fun getInputExtensions(): InputExtensions? {
        return inputExtensions
    }

    fun getDividerExtensions(): DividerExtensions? {
        return dividerExtensions
    }

    fun getHtmlExtensions(): HTMLExtensions? {
        return htmlExtensions
    }

    fun getImageExtensions(): ImageExtensions? {
        return imageExtensions
    }

    fun getListItemExtensions(): ListItemExtensions? {
        return listItemExtensions
    }

    fun getMapExtensions(): MapExtensions? {
        return mapExtensions
    }

    fun getMacroExtensions(): MacroExtensions? {
        return macroExtensions
    }

    class Builder {
        private var _inputExtensions: InputExtensions? = null
        private var _dividerExtensions: DividerExtensions? = null
        private var _htmlExtensions: HTMLExtensions? = null
        private var _imageExtensions: ImageExtensions? = null
        private var _listItemExtensions: ListItemExtensions? = null
        private var _mapExtensions: MapExtensions? = null
        private var _macroExtensions: MacroExtensions? = null

        fun inputExtensions(inputExtensions: InputExtensions?): Builder {
            this._inputExtensions = inputExtensions
            return this
        }

        fun htmlExtensions(htmlExtensions: HTMLExtensions?): Builder {
            this._htmlExtensions = htmlExtensions
            return this
        }

        fun listItemExtensions(listItemExtensions: ListItemExtensions?): Builder {
            this._listItemExtensions = listItemExtensions
            return this
        }

        fun mapExtensions(mapExtensions: MapExtensions?): Builder {
            this._mapExtensions = mapExtensions
            return this
        }

        fun imageExtensions(imageExtensions: ImageExtensions?): Builder {
            this._imageExtensions = imageExtensions
            return this
        }

        fun macroExtensions(macroExtensions: MacroExtensions?): Builder {
            this._macroExtensions = macroExtensions
            return this
        }

        fun dividerExtensions(dividerExtensions: DividerExtensions?): Builder {
            this._dividerExtensions = dividerExtensions
            return this
        }

        fun build(): ComponentsWrapper {
            return ComponentsWrapper(
                this._inputExtensions,
                this._dividerExtensions,
                this._htmlExtensions,
                this._imageExtensions,
                this._listItemExtensions,
                this._mapExtensions,
                this._macroExtensions
            )
        }
    }
}
