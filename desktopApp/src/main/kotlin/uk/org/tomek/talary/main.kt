package uk.org.tomek.talary

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Talary",
    ) {
        App()
    }
}