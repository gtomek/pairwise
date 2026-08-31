package uk.org.tomek.talary.domain.repository

import uk.org.tomek.talary.domain.model.Greeting

interface GreetingRepository {
    suspend fun getGreeting(target: String): Greeting
}
