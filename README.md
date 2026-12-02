# RichTextEditor

A WYSIWYG rich-text editor view for Android, packaged as a library module with
a sample app alongside it.

## What it does

Produces and renders HTML from user input inside a native Android view:

- Bold, italic, underline, strikethrough
- Headings and paragraph styles
- Ordered and unordered lists
- Blockquotes and horizontal rules
- Inline images, loaded through Glide
- Two-way HTML — render existing HTML into the editor and read it back out

## Structure

```
RichTextEditor/    the library module
  EditorCore          view hierarchy and input handling
  EditorControl       the formatting toolbar
  HtmlParser          HTML in, component tree out
  HTMLExtensions      component tree out, HTML back
  EditorListener      callbacks for state and image uploads
app/               sample app showing the editor in use
```

## Use it

Add the module to `settings.gradle.kts`, then:

```kotlin
val editor = findViewById<RichTextEditor>(R.id.editor)
editor.render(existingHtml)

// later
val html = editor.getContentAsHTML()
```

Image insertion is delegated to the host app through `EditorListener`, so
uploads go wherever your backend lives rather than being baked into the view.

## Status

Working, used as a component rather than a published artifact — add it as a
local module. Not on Maven Central.

## Licence

MIT
