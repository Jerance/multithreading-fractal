package com.example.threads

import java.util.concurrent.*
import java.util.concurrent.atomic.AtomicBoolean

interface FractalThreadPoolInterface<T> {
    fun submit(task: Callable<T>): Future<T>
    fun shutDown()
    fun isShutDown(): Boolean
    fun awaitTermination(timeout: Long, unit: TimeUnit): Boolean
}

class FractalThreadPool<T>(
        private val threadCount: Int,
) : FractalThreadPoolInterface<T>, ThreadExecutor<T> {
    private val jobs = mutableListOf<FractalThread<T>>()
    private val tasks = LinkedBlockingQueue<FutureTask<T>>()
    private val isShutDown = AtomicBoolean(false)

    init {
        for (i in 0 until threadCount) {
            val thread = FractalThread(tasks)
            jobs.add(thread)
            thread.start()
        }
    }

    override fun submit(task: Callable<T>): Future<T> {
        if (isShutDown.get()) {
            throw IllegalStateException("thread pool is shut down")
        }
        val futureTask = FutureTask(task)
        tasks.add(futureTask)
        return futureTask
    }

    override fun shutDown() {
        isShutDown.set(true)
        if (isShutDown()) {
            jobs.forEach { it.interrupt() }
        }
    }

    override fun shutdown() {
        shutDown()
    }

    override fun isShutDown(): Boolean {
        return isShutDown.get()
    }

    override fun awaitTermination(timeout: Long, unit: TimeUnit): Boolean {
        val timeOut = System.currentTimeMillis() + unit.toMillis(timeout)
        try {
            Thread.sleep(timeOut)
            return true
        } catch (e: InterruptedException) {
            Thread.currentThread().interrupt()
            return false
        }
    }
}
