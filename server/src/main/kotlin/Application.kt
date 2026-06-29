package com.example

import com.example.stats.MainStats
import com.example.threads.FractalThreadPool
import io.ktor.http.*
import io.ktor.serialization.jackson.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.CORS
import java.awt.image.BufferedImage
import java.util.concurrent.Future

fun main(args: Array<String>) {
    val username = args.firstOrNull { it.startsWith("--name=") }
        ?.substringAfter("=")
        ?.takeIf { it.isNotEmpty() }
        ?: "anonymous"
    
    MainStats.updateUsername(username)
    println("Starting application with user: $username")
    
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    val cores = Runtime.getRuntime().availableProcessors()
    val threadCount = (cores * 2) + 1

    val threadPool = FractalThreadPool<BufferedImage>(threadCount)
    val futures = mutableListOf<Future<BufferedImage>>()

    install(ContentNegotiation) { jackson() }

    // Configuration CORS
    install(CORS) {
        allowHost("*")
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Options)
    }

    configureRouting(threadPool, futures)
}
