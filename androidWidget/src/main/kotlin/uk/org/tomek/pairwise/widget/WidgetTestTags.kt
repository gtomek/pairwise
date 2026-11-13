package uk.org.tomek.pairwise.widget

/** Stable selectors for the widget configuration UI tests. */
internal object WidgetTestTags {
    const val FromPicker = "widget.config.from"
    const val ToPicker = "widget.config.to"
    const val Save = "widget.config.save"
    const val Cancel = "widget.config.cancel"

    fun currency(code: String): String = "widget.config.currency.$code"
}
