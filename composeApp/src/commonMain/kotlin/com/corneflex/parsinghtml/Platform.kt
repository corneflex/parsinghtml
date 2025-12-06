package com.corneflex.parsinghtml

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform