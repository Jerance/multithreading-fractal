package com.example.stats

import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

object MainStats {
    private val totalGenerationTime = AtomicLong(0)
    private val generationCount = AtomicInteger(0)
    private val taskTreatmentTime = AtomicLong(0)
    private val iterationCount = AtomicInteger(0)

    private val taskCount = AtomicInteger(0)

    private val pixelTimes = AtomicLong(0)
    private val pixelCount = AtomicInteger(0)
    private val rowTimes = AtomicLong(0)
    private val rowCount = AtomicInteger(0)
    private val gridTimes = AtomicLong(0)
    private val gridCount = AtomicInteger(0)
    private val columnTimes = AtomicLong(0)
    private val columnCount = AtomicInteger(0)

    private var username: String = "anonymous"


    // Track the last image generation time
    private var lastImageGenerationTime = 0L

    data class TestConfig(
            val iterations: Int,
            val chunking: String,
            val threadPoolType: String,
            var avgTaskTime: Double = 0.0,
            var totalTime: Long = 0,
            var byIteration: String = ""
    )

    private val testConfigs = mutableListOf<TestConfig>()

    fun addGenerationTime(time: Long) {
        totalGenerationTime.addAndGet(time)
        generationCount.incrementAndGet()
        lastImageGenerationTime = time
    }

    fun addModeExecutionTime(mode: String, time: Long) {
        when (mode.lowercase()) {
            "pixel" -> {
                pixelTimes.addAndGet(time)
                pixelCount.incrementAndGet()
            }
            "row" -> {
                rowTimes.addAndGet(time)
                rowCount.incrementAndGet()
            }
            "grid" -> {
                gridTimes.addAndGet(time)
                gridCount.incrementAndGet()
            }
            "column" -> {
                columnTimes.addAndGet(time)
                columnCount.incrementAndGet()
            }
        }
    }

    private fun getAverageGenerationTime(): Double {
        val count = generationCount.get()
        return if (count > 0) totalGenerationTime.get().toDouble() / count else 0.0
    }

    fun addTaskTreatmentTime(time: Long) {
        taskTreatmentTime.addAndGet(time)
    }

    // Ajouter une méthode pour incrémenter le compteur de tâches
    fun incrementTaskCount() {
        taskCount.incrementAndGet()
    }

    // Ajouter une méthode pour ajouter un nombre spécifique de tâches
    fun addTaskCount(count: Int) {
        taskCount.addAndGet(count)
    }

    fun updateIterations(nbIterations: Int) {
        iterationCount.addAndGet(nbIterations)
    }

    fun getAverageTaskTime(): Double {
        val count = taskCount.get()
        return if (count > 0) taskTreatmentTime.get().toDouble() / count else 0.0
    }

    private fun getLastImageGenerationTime(): Long {
        return lastImageGenerationTime
    }

    // Réinitialiser également le compteur de tâches lors du nettoyage
    fun resetStats() {
        taskCount.set(0)
        taskTreatmentTime.set(0)
        iterationCount.set(0)
    }

    // Mettre à jour cette méthode pour également réinitialiser le compteur de tâches
    fun resetIterationCount() {
        iterationCount.set(0)
        // Pas besoin de réinitialiser taskCount ici car il est cumulatif pour les statistiques
    }

    fun addTestResult(
            iterations: Int,
            chunking: String,
            threadPoolType: String,
            avgTaskTime: Double,
            totalTime: Long
    ) {
        testConfigs.add(TestConfig(iterations, chunking, threadPoolType, avgTaskTime, totalTime))
    }

    fun clearTestResults() {
        testConfigs.clear()
    }

    fun getStatistics(): String {
        val avgGenTime = String.format(Locale.US, "%.2f", getAverageGenerationTime())
        val avgTaskTime = String.format(Locale.US, "%.2f", getAverageTaskTime())

        return """
    {
        "totalGenerationTime": ${getLastImageGenerationTime()},
        "averageGenerationTime": ${avgGenTime},
        "averageTaskTime": ${avgTaskTime},
        "totalIterations": ${getTotalIterations()},
        "generationCount": ${generationCount.get()},
        "pixelExecutions": ${pixelCount.get()},
        "rowExecutions": ${rowCount.get()},
        "gridExecutions": ${gridCount.get()},
        "columnExecutions": ${columnCount.get()}
    }
    """.trimIndent()
    }

    fun addCachedIterations(iterations: Int) {
        iterationCount.set(iterations)
    }

    fun getTotalIterations(): Int {
        return iterationCount.get()
    }

    fun updateUsername(name: String) {
        username = name
    }

    fun generateStatsFile() {
        val groups = testConfigs.groupBy { it.iterations }

        groups.forEach { (iterations, configs) ->
            val maxConfig = configs.maxByOrNull { it.totalTime }
            val minConfig = configs.minByOrNull { it.totalTime }

            configs.forEach { config ->
                when {
                    config == maxConfig -> config.byIteration = "Worst"
                    config == minConfig -> config.byIteration = "Best"
                    else -> config.byIteration = ""
                }
            }
        }
        val os = System.getProperty("os.name")
        val cpu = System.getProperty("os.arch")
        val ram = Runtime.getRuntime().maxMemory() / (1024 * 1024) // Convert to MB
        val cores = Runtime.getRuntime().availableProcessors()



        val sb = StringBuilder()

        sb.appendLine("### Stats")

        sb.appendLine("Generated by: $username")
        sb.appendLine("OS: $os")
        sb.appendLine("CPU: $cpu")
        sb.appendLine("RAM: ${ram}MB")
        sb.appendLine("Cores: $cores")

        sb.appendLine("")

        sb.appendLine(
                "| Iterations | Chunking | ThreadPool type | Avg time / task | Total time | By iteration |"
        )
        sb.appendLine(
                "| ---------- | -------- | --------------- | --------------- | ---------- | ------------ |"
        )

        testConfigs.sortedWith(compareBy({ it.iterations }, { it.chunking }, { it.threadPoolType }))
                .forEach { config ->
                    sb.appendLine(
                            "| ${config.iterations} | ${config.chunking} | ${config.threadPoolType} | ${String.format(Locale.US, "%.2f", config.avgTaskTime)} ms | ${config.totalTime} ms | ${config.byIteration} |"
                    )
                }

        val fileName = "stats.md"

        if (java.io.File(fileName).exists()) {
            java.io.File(fileName).delete()
        }

        val file = java.io.File(fileName)
        file.writeText(sb.toString())

        println("Statistics file generated: $fileName")
    }
}
