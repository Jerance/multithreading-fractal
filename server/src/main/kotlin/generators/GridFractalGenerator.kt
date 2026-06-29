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

class GridFractalGenerator(
        threadPool: ThreadExecutor<BufferedImage>,
        futures: MutableList<Future<BufferedImage>>,
        imageCache: ImageCache
) : FractalGenerator(threadPool, futures, imageCache) {
    
    // Replace the fixed centerThreshold with this dynamic calculation
    private fun calculateCenterThreshold(numTiles: Int, zoom: Double, isJulia: Boolean): Double {
        // Base radius - how many tiles from center should be high quality
        val centerRadius = (numTiles * 0.3).coerceAtLeast(1.0)
        
        // Square the radius since we're comparing with squared distances
        val baseThreshold = centerRadius * centerRadius
        
        // Scale based on zoom - higher zoom means we can focus more on center
        val zoomFactor = Math.min(1.0, 1.0 / Math.sqrt(zoom)) * 1.5
        
        // Julia sets often need more detail throughout the image
        val juliaFactor = if (isJulia) 1.5 else 1.0
        
        return baseThreshold * zoomFactor * juliaFactor
    }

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

        val tileSize = size / (Runtime.getRuntime().availableProcessors() + 1)
        val numTiles = size / tileSize
        val finalImage = BufferedImage(size, size, BufferedImage.TYPE_INT_RGB)
        val graphics = finalImage.createGraphics()

        val tileCoordinates = mutableListOf<Triple<Int, Int, Double>>()
        val centerTile = numTiles / 2
        
        for (i in 0 until numTiles) {
            for (j in 0 until numTiles) {
                val distanceFromCenter = (i - centerTile) * (i - centerTile) + 
                                         (j - centerTile) * (j - centerTile)
                tileCoordinates.add(Triple(i, j, distanceFromCenter.toDouble()))
            }
        }
        
        tileCoordinates.sortBy { it.third }
        
        val centerThreshold = calculateCenterThreshold(numTiles, zoom, isJulia)
        
        val totalTime = measureTimeMillis {
            for ((i, j, distanceFromCenter) in tileCoordinates) {
                val startX = i * tileSize
                val startY = j * tileSize
                
                // For Julia sets, always use pixel renderer for better quality
                val effectiveType = if (isJulia) FractalType.PIXEL else type
                
                // Inside your task creation loop, adjust iterations by distance from center
                val adjustedIterations = if (distanceFromCenter < centerThreshold) {
                    maxIterations  // Full quality in center
                } else {
                    // Reduce iterations for outer tiles for faster rendering
                    maxIterations / Math.max(1, Math.min(3, (distanceFromCenter / centerThreshold).toInt()))
                }

                val task = FractalTask(
                    effectiveType,
                    startX,
                    startY,
                    tileSize,
                    zoom,
                    panX,
                    panY,
                    adjustedIterations,
                    isJulia,
                    juliaRe,
                    juliaIm
                )
                MainStats.incrementTaskCount()
                val future = threadPool.submit(task)
                futures.add(future)
            }

            // Process results in the same center-outward order
            for (index in tileCoordinates.indices) {
                val (i, j, _) = tileCoordinates[index]
                val startX = i * tileSize
                val startY = j * tileSize
                
                val part = futures[index].get()
                graphics.drawImage(part, startX, startY, null)
            }
            
            graphics.dispose()
        }

        MainStats.addGenerationTime(totalTime)
        MainStats.addModeExecutionTime("grid", totalTime)

        val baos = ByteArrayOutputStream()
        ImageIO.write(finalImage, "png", baos)
        imageCache.put(cacheKey, baos.toByteArray())

        val totalIterations = MainStats.getTotalIterations()
        imageCache.putIterations(cacheKey, totalIterations)

        println("Grid fractal generation completed in ${totalTime}ms")
        clearFutures()
        return finalImage
    }

    private fun getCachedTile(
        type: FractalType, 
        tileX: Int, 
        tileY: Int, 
        tileSize: Int,
        zoom: Double,
        panX: Double, 
        panY: Double,
        maxIterations: Int,
        isJulia: Boolean,
        juliaRe: Double,
        juliaIm: Double
    ): BufferedImage? {
        val tileCacheKey = "tile_${type.name}_${zoom}_${panX}_${panY}_${maxIterations}_${tileX}_${tileY}_${tileSize}" +
            (if (isJulia) "_julia_${juliaRe}_${juliaIm}" else "")
        
        val cachedTile = imageCache.get(tileCacheKey)
        return if (cachedTile != null) {
            ImageIO.read(cachedTile.inputStream())
        } else {
            null
        }
    }

    private fun cacheTile(
        tileImage: BufferedImage,
        type: FractalType,
        tileX: Int,
        tileY: Int,
        tileSize: Int,
        zoom: Double,
        panX: Double,
        panY: Double,
        maxIterations: Int,
        isJulia: Boolean,
        juliaRe: Double,
        juliaIm: Double
    ) {
        val tileCacheKey = "tile_${type.name}_${zoom}_${panX}_${panY}_${maxIterations}_${tileX}_${tileY}_${tileSize}" +
            (if (isJulia) "_julia_${juliaRe}_${juliaIm}" else "")
        
        val baos = ByteArrayOutputStream()
        ImageIO.write(tileImage, "png", baos)
        imageCache.put(tileCacheKey, baos.toByteArray())
    }
}
