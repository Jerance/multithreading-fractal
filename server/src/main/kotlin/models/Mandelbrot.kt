package com.example.models

import java.awt.image.BufferedImage
import com.example.stats.MainStats
import java.awt.Color

class Mandelbrot {

    /** Calculates the number of iterations for a given pixel in the Mandelbrot or Julia set. */
    private fun calculateFractal(
            col: Int,
            row: Int,
            size: Int,
            max: Int,
            zoom: Double,
            panX: Double,
            panY: Double,
            isJulia: Boolean,
            juliaRe: Double,
            juliaIm: Double,
    ): Int {
        val scale = 4.0 / (size * zoom)
        val cRe = if (isJulia) juliaRe else (col - size / 2) * scale + panX
        val cIm = if (isJulia) juliaIm else (row - size / 2) * scale + panY
        var x = if (isJulia) (col - size / 2) * scale + panX else 0.0
        var y = if (isJulia) (row - size / 2) * scale + panY else 0.0
        var iterations = 0

        while (x * x + y * y < 4 && iterations < max) {
            val xNew = x * x - y * y + cRe
            y = 2 * x * y + cIm
            x = xNew
            iterations++
        }

        return iterations
    }

    private fun generateColorPalette(max: Int): IntArray {
        val colors = IntArray(max)
        for (i in 0 until max) {
            colors[i] = Color.HSBtoRGB(i / 256f, 1f, i / (i + 8f))
        }
        return colors
    }

    /**
     * Generates a fractal image for Mandelbrot or Julia set.
     */
    fun generateFractal(
            size: Int,
            max: Int,
            black: Int,
            white: Int,
            startX: Int = 0,
            startY: Int = 0,
            width: Int = size,
            height: Int = size,
            zoom: Double = 1.0,
            panX: Double = 0.0,
            panY: Double = 0.0,
            useColorPalette: Boolean = true,
            isJulia: Boolean,
            juliaRe: Double,
            juliaIm: Double
    ): BufferedImage {
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val colorPalette = if (useColorPalette) generateColorPalette(max) else null
        for (row in 0 until height) {
            for (col in 0 until width) {
                val iterations =
                        calculateFractal(
                                col = startX + col,
                                row = startY + row,
                                size = size,
                                max = max,
                                zoom = zoom,
                                panX = panX,
                                panY = panY,
                                isJulia = isJulia,
                                juliaRe = juliaRe,
                                juliaIm = juliaIm
                        )
                val color = if (iterations < max) colorPalette?.get(iterations) ?: black else black
                image.setRGB(col, row, color)
                MainStats.updateIterations(iterations)
            }
        }
        return image
    }
}
