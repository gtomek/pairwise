package uk.org.tomek.pairwise.time

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

/** Supplies the current date/time to view models so date-dependent behavior is testable. */
interface TimeProvider {

    fun today(): LocalDate

    fun nowMillis(): Long
}

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class SystemTimeProvider : TimeProvider {

    override fun today(): LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault())

    override fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
}
