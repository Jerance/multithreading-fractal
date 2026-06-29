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

class RowFractalGenerator(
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

        val finalImage = BufferedImage(size, size, BufferedImage.TYPE_INT_RGB)

        val totalTime = measureTimeMillis {
            // Submit tasks and store their futures
            for (row in 0 until size) {
                val task = FractalTask(type, row, row + 1, zoom, panX, panY, maxIterations, isJulia, juliaRe,juliaIm)
                MainStats.incrementTaskCount()
                val future = threadPool.submit(task)
                futures.add(future)
            }

            // Process results
            for (row in 0 until size) {
                val part = futures[row].get()
                finalImage.graphics.drawImage(part, 0, row, null)
            }
        }

        val baos = ByteArrayOutputStream()
        ImageIO.write(finalImage, "png", baos)
        imageCache.put(cacheKey, baos.toByteArray())

        val totalIterations = MainStats.getTotalIterations()
        imageCache.putIterations(cacheKey, totalIterations)

        MainStats.addGenerationTime(totalTime)
        MainStats.addModeExecutionTime("row", totalTime)
        println("Row fractal generation completed in ${totalTime}ms")

        clearFutures()
        return finalImage
    }
}
