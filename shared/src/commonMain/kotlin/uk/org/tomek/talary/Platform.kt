package uk.org.tomek.talary

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform