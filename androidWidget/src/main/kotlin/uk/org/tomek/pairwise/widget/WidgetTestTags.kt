package uk.org.tomek.pairwise.widget

/** Stable selectors for the widget configuration UI tests. */
internal object WidgetTestTags {
    const val FROM_PICKER = "widget.config.from"
    const val TO_PICKER = "widget.config.to"
    const val SAVE = "widget.config.save"
    const val CANCEL = "widget.config.cancel"

    fun currency(code: String): String = "widget.config.currency.$code"
}
