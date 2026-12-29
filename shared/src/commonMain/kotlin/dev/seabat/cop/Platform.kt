package dev.seabat.cop

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
