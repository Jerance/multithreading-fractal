package com.example.generators

import com.example.enums.FractalType
import com.example.stats.MainStats
import com.example.tasks.FractalTask
import com.example.threads.ThreadExecutor
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.util.concurrent.Future
import javax.imageio.ImageIO
import kotlin.system.measureTimeMillis

class PixelFractalGenerator(
        threadPool: ThreadExecutor<BufferedImage>,
        futures: MutableList<Future<BufferedImage>>,
        imageCache: ImageCache
) : FractalGenerator(threadPool, futures, imageCache) {

    override fun generate(
            type: FractalType,
            zoom: Double,
            panX: Double,
            panY: Double,
            maxIterations: Int,
            isJulia: Boolean,
            juliaRe: Double,
            juliaIm: Double
    ): BufferedImage {
        MainStats.resetIterationCount()
        val cacheKey = generateCacheKey(type, zoom, panX, panY, maxIterations, isJulia, juliaRe, juliaIm)
        if (useCache) {
            val cachedImage = imageCache.get(cacheKey)
            if (cachedImage != null) {
                val cachedIterations = imageCache.getIterations(cacheKey)
                MainStats.addCachedIterations(cachedIterations)
                return ImageIO.read(cachedImage.inputStream())
            }
        }

        lateinit var finalImage: BufferedImage

        val totalTime = measureTimeMillis {
            val task =
                    FractalTask(
                            type,
                            0,
                            size,
                            zoom,
                            panX,
                            panY,
                            maxIterations,
                            isJulia,
                           juliaRe,
                            juliaIm
                    )

            // Submit task to the thread pool
            MainStats.incrementTaskCount()
            val future = threadPool.submit(task)
            futures.add(future)

            // Get the result
            finalImage = future.get()
        }
        val baos = ByteArrayOutputStream()
        ImageIO.write(finalImage, "png", baos)
        imageCache.put(cacheKey, baos.toByteArray())

        val totalIterations = MainStats.getTotalIterations()
        imageCache.putIterations(cacheKey, totalIterations)

        MainStats.addGenerationTime(totalTime)
        MainStats.addModeExecutionTime("pixel", totalTime)
        println("Pixel fractal generation completed in ${totalTime}ms")

        clearFutures()
        return finalImage
    }
}
