package com.example.generators

import com.example.enums.FractalType
import com.example.threads.ThreadExecutor
import java.awt.image.BufferedImage
import java.util.concurrent.Future

abstract class FractalGenerator(
        protected val threadPool: ThreadExecutor<BufferedImage>,
        protected val futures: MutableList<Future<BufferedImage>>,
        protected val imageCache: ImageCache,
        protected var size: Int = 1000,
        protected var useCache: Boolean = true
) {
    /**
     * Generates a fractal image using the specified strategy
     * @param type The type of fractal generation strategy
     * @param zoom The zoom level (1.0 is normal, >1.0 is zoomed in)
     * @param panX The horizontal pan offset (-1.0 to 1.0)
     * @param panY The vertical pan offset (-1.0 to 1.0)
     */
    abstract fun generate(
            type: FractalType,
            zoom: Double = 1.0,
            panX: Double = 0.0,
            panY: Double = 0.0,
            maxIterations: Int = 1000,
            isJulia: Boolean = false,
            juliaRe: Double = 0.355,
            juliaIm: Double = 0.355
    ): BufferedImage

    fun disableCache() {
        useCache = false
    }

    fun enableCache() {
        useCache = true
    }

    /** Clears the futures list after generation */
    protected fun clearFutures() {
        futures.clear()
    }

    /** Generates a cache key based on the fractal parameters */
    protected fun generateCacheKey(
            type: FractalType,
            zoom: Double,
            panX: Double,
            panY: Double,
            maxIterations: Int,
            isJulia: Boolean = false,
            juliaRe: Double = 0.0,
            juliaIm: Double = 0.0
    ): String {
        val baseKey = "${type.name}_${zoom}_${panX}_${panY}_${maxIterations}"
        return if (isJulia) {
            "${baseKey}_julia_${juliaRe}_${juliaIm}"
        } else {
            baseKey
        }
    }

    fun updateSize(newSize: Int) {
     size = newSize
    }

}
