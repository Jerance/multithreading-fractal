package com.example

import com.example.enums.FractalType
import com.example.enums.ThreadPoolType
import com.example.generators.FractalGenerator
import com.example.generators.FractalGeneratorManager
import com.example.stats.MainStats
import com.example.threads.ExecutorServiceAdapter
import com.example.threads.ThreadExecutor
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.Future
import javax.imageio.ImageIO

fun Application.configureRouting(
        threadPool: ThreadExecutor<BufferedImage>,
        futures: MutableList<Future<BufferedImage>>
) {
    val nativeFutures = mutableListOf<Future<BufferedImage>>()
    val cores = Runtime.getRuntime().availableProcessors()
    val nativeThreadCount = (cores * 2) + 1
    val nativeThreadPool = Executors.newFixedThreadPool(nativeThreadCount)

    val threadPoolNativeAdapter = ExecutorServiceAdapter<BufferedImage>(nativeThreadPool)

    val generatorFactory = FractalGeneratorManager(threadPool, futures)
    val generatorFactoryNative = FractalGeneratorManager(threadPoolNativeAdapter, nativeFutures)

    routing {
        /*
         * Health check endpoint
         * */
        get("/") { call.respondText("OK") }

        /*
         * Endpoint for generating Mandelbrot fractals
         * Supports different computation types (ROW, PIXEL, GRID)
         * Returns the generated fractal as a JPEG image
         */
        get("/mandelbrot/{type}/{zoom}/{panX}/{panY}/{maxIterations}") {
            val type = call.parameters["type"] ?: "pixel"
            val zoom = call.parameters["zoom"]?.toDoubleOrNull() ?: 1.0
            val panX = call.parameters["panX"]?.toDoubleOrNull() ?: 0.0
            val panY = call.parameters["panY"]?.toDoubleOrNull() ?: 0.0
            val maxIterations = call.parameters["maxIterations"]?.toIntOrNull() ?: 1000

            //? We put the rest in queryParameters to avoid too long url
            val size = call.request.queryParameters["size"]?.toIntOrNull() ?: 1000
            val isJulia = call.request.queryParameters["isJulia"]?.toBoolean() ?: false
            val juliaRe = call.request.queryParameters["juliaRe"]?.toDoubleOrNull() ?: 0.355
            val juliaIm = call.request.queryParameters["juliaIm"]?.toDoubleOrNull() ?: 0.355
        
            try {
                val fractalType = enumValueOf<FractalType>(type.uppercase())
                val generator = generatorFactory.createGenerator(fractalType)

                generator.updateSize(size)
        
                val finalImage = generator.generate(
                        fractalType,
                        zoom,
                        panX,
                        panY,
                        maxIterations,
                        isJulia = isJulia,
                        juliaRe = juliaRe,
                        juliaIm = juliaIm
                )

                println("finalImage: $finalImage")
        
                val outputStream = ByteArrayOutputStream()
                ImageIO.write(finalImage, "jpg", outputStream)
                val base64Image = java.util.Base64.getEncoder().encodeToString(outputStream.toByteArray())
        
                call.response.header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                call.respond(mapOf("imageData" to "data:image/jpeg;base64,$base64Image"))
            } catch (e: Exception) {
                call.respondText("Error generating fractal: ${e.message}", status = HttpStatusCode.InternalServerError)
            }
        }
        get("/stats") {
            call.response.header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
            call.respondText(MainStats.getStatistics())
        }

        get("/generate-stats") {
            MainStats.clearTestResults()

            val testConfigs =
                    listOf(
                            Triple(200, FractalType.PIXEL, ThreadPoolType.NATIVE),
                            Triple(200, FractalType.PIXEL, ThreadPoolType.CUSTOM),
                            Triple(200, FractalType.ROW, ThreadPoolType.NATIVE),
                            Triple(200, FractalType.ROW, ThreadPoolType.CUSTOM),
                            Triple(200, FractalType.GRID, ThreadPoolType.NATIVE),
                            Triple(200, FractalType.GRID, ThreadPoolType.CUSTOM),
                            Triple(1000, FractalType.PIXEL, ThreadPoolType.NATIVE),
                            Triple(1000, FractalType.PIXEL, ThreadPoolType.CUSTOM),
                            Triple(1000, FractalType.ROW, ThreadPoolType.NATIVE),
                            Triple(1000, FractalType.ROW, ThreadPoolType.CUSTOM),
                            Triple(1000, FractalType.GRID, ThreadPoolType.NATIVE),
                            Triple(1000, FractalType.GRID, ThreadPoolType.CUSTOM),
                            Triple(10000, FractalType.PIXEL, ThreadPoolType.NATIVE),
                            Triple(10000, FractalType.PIXEL, ThreadPoolType.CUSTOM),
                            Triple(10000, FractalType.ROW, ThreadPoolType.NATIVE),
                            Triple(10000, FractalType.ROW, ThreadPoolType.CUSTOM),
                            Triple(10000, FractalType.GRID, ThreadPoolType.NATIVE),
                            Triple(10000, FractalType.GRID, ThreadPoolType.CUSTOM),
                    )

            testConfigs.forEach { (iterations, type, poolType) ->
                lateinit var generator: FractalGenerator
                if (poolType == ThreadPoolType.NATIVE) {
                    generator = generatorFactoryNative.createGenerator(type)
                } else {
                    generator = generatorFactory.createGenerator(type)
                }

                generator.updateSize(2000)

                generator.disableCache()

                MainStats.resetStats()

                for (i in 0 until 10) {
                    MainStats.resetIterationCount()

                    val startTime = System.currentTimeMillis()

                    generator.generate(type, 1.0, 0.0, 0.0, iterations)

                    val totalTime = System.currentTimeMillis() - startTime

                    MainStats.addTestResult(
                            iterations,
                            type.name.lowercase(),
                            poolType.toString().lowercase(),
                            MainStats.getAverageTaskTime(),
                            totalTime
                    )
                }

                generator.enableCache()
            }

            MainStats.generateStatsFile()
            call.respondText("Statistics file generated successfully")
        }
    }
}
