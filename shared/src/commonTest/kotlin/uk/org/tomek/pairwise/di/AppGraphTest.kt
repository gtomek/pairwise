package uk.org.tomek.pairwise.di

import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertNotNull
import uk.org.tomek.pairwise.persistence.InMemoryKeyValueStore

class AppGraphTest {

    @Test
    fun graphCreatesViewModelFactory() {
        val graph = createGraphFactory<AppGraph.Factory>().create(InMemoryKeyValueStore())

        assertNotNull(graph.metroViewModelFactory)
    }
}
