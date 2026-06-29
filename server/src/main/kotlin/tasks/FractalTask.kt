package com.example.tasks

import com.example.enums.FractalType
import com.example.models.Mandelbrot
import com.example.stats.MainStats
import java.awt.image.BufferedImage
import java.util.concurrent.Callable
import kotlin.system.measureTimeMillis

class FractalTask : Callable<BufferedImage> {
    private val type: FractalType
    private val startX: Int
    private val startY: Int
    private val width: Int
    private val height: Int
    private val zoom: Double
    private val panX: Double
    private val panY: Double
    private val maxIterations: Int

    private var isJulia: Boolean = false
    private var juliaRe: Double = 0.355
    private var juliaIm: Double = 0.355

    private val black = 0x000000
    private val white = 0xFFFFFF
    private val size = 1000

    // Constructor for ROW and PIXEL types
    constructor(
            type: FractalType,
            startRow: Int,
            endRow: Int,
            zoom: Double = 1.0,
            panX: Double = 0.0,
            panY: Double = 0.0,
            maxIterations: Int,
            isJulia: Boolean,
            juliaRe: Double,
            juliaIm: Double
    ) {
        this.type = type
        this.startX = 0
        this.startY = startRow
        this.width = size
        this.height = endRow - startRow
        this.zoom = zoom
        this.panX = panX
        this.panY = panY
        this.maxIterations = maxIterations
        this.isJulia = isJulia
        this.juliaRe = juliaRe
        this.juliaIm = juliaIm
    }

    // Constructor for COLUMN type
    constructor(
            type: FractalType,
            startColumn: Int,
            endColumn: Int,
            isColumn: Boolean,
            zoom: Double = 1.0,
            panX: Double = 0.0,
            panY: Double = 0.0,
            maxIterations: Int,
            isJulia: Boolean,
            juliaRe: Double,
            juliaIm: Double
    ) {
        this.type = type
        this.startX = startColumn
        this.startY = 0
        this.width = endColumn - startColumn
        this.height = size
        this.zoom = zoom
        this.panX = panX
        this.panY = panY
        this.maxIterations = maxIterations
        this.isJulia = isJulia
        this.juliaRe = juliaRe
        this.juliaIm = juliaIm
    }

    // Constructor for GRID type
    constructor(
            type: FractalType,
            startX: Int,
            startY: Int,
            tileSize: Int,
            zoom: Double = 1.0,
            panX: Double = 0.0,
            panY: Double = 0.0,
            maxIterations: Int = 500,
            isJulia: Boolean = false,
            juliaRe: Double = 0.0,
            juliaIm: Double = 0.0
    ) {
        this.type = type
        this.startX = startX
        this.startY = startY
        this.width = tileSize
        this.height = tileSize
        this.zoom = zoom
        this.panX = panX
        this.panY = panY
        this.maxIterations = maxIterations
        this.isJulia = isJulia
        this.juliaRe = juliaRe
        this.juliaIm = juliaIm
    }

    override fun call(): BufferedImage {
        val mandelbrot = Mandelbrot()
        var image: BufferedImage

        val elapsedTime = measureTimeMillis {
            // Measure the time it takes to generate the fractal
            image = mandelbrot.generateFractal(
                            size = size,
                            max = maxIterations,
                            black = black,
                            white = white,
                            startX = startX,
                            startY = startY,
                            width = width,
                            height = height,
                            zoom = zoom,
                            panX = panX,
                            panY = panY,
                            isJulia = isJulia,
                            juliaRe = juliaRe,
                            juliaIm = juliaIm
                    )
        }

        // Record the execution time for this task
        MainStats.addTaskTreatmentTime(elapsedTime)

        return image
    }
}
