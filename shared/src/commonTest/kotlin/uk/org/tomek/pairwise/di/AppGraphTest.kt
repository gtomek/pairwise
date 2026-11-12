package uk.org.tomek.pairwise.di

import dev.zacsweers.metro.createGraph
import kotlin.test.Test
import kotlin.test.assertNotNull

class AppGraphTest {

    @Test
    fun graphCreatesViewModelFactory() {
        assertNotNull(createGraph<AppGraph>().metroViewModelFactory)
    }
}
