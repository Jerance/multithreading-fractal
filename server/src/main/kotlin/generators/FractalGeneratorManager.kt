package com.example.generators

import com.example.enums.FractalType
import com.example.threads.ThreadExecutor
import java.awt.image.BufferedImage
import java.util.concurrent.Future

class FractalGeneratorManager(
        private val threadPool: ThreadExecutor<BufferedImage>,
        private val futures: MutableList<Future<BufferedImage>>
) {
    private val imageCache = ImageCache()

    fun createGenerator(type: FractalType): FractalGenerator {
        return when (type) {
            FractalType.ROW -> RowFractalGenerator(threadPool, futures, imageCache)
            FractalType.COLUMN -> ColumnFractalGenerator(threadPool, futures, imageCache)
            FractalType.GRID -> GridFractalGenerator(threadPool, futures, imageCache)
            FractalType.PIXEL -> PixelFractalGenerator(threadPool, futures, imageCache)
            else -> PixelFractalGenerator(threadPool, futures, imageCache) // Default
        }
    }
}
