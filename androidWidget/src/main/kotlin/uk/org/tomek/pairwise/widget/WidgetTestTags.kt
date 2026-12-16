package uk.org.tomek.pairwise.widget

/** Stable selectors for the widget configuration UI tests. */
internal object WidgetTestTags {
    const val FROM_PICKER = "widget.config.from"
    const val TO_PICKER = "widget.config.to"
    const val SAVE = "widget.config.save"
    const val CANCEL = "widget.config.cancel"
    const val SURFACE_GLASS = "widget.config.surface.glass"
    const val SWAP = "widget.config.swap"
    const val SURFACE_SOLID = "widget.config.surface.solid"
    const val WEEK_CHANGE = "widget.config.showWeekChange"

    fun currency(code: String): String = "widget.config.currency.$code"
    fun theme(name: String): String = "widget.config.theme.${name.lowercase()}"
}
