package com.app.calcnoteai

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform