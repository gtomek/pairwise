package uk.org.tomek.pairwise.di

import dev.zacsweers.metro.createGraphFactory
import uk.org.tomek.pairwise.persistence.InMemoryKeyValueStore
import kotlin.test.Test
import kotlin.test.assertNotNull

class AppGraphTest {

    @Test
    fun graphCreatesViewModelFactory() {
        val graph = createGraphFactory<AppGraph.Factory>().create(InMemoryKeyValueStore())

        assertNotNull(graph.metroViewModelFactory)
    }
}
