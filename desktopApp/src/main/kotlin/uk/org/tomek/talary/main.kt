package uk.org.tomek.talary

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import uk.org.tomek.talary.di.initKoin

fun main() {
    initKoin()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Talary",
        ) {
            App()
        }
    }
}
