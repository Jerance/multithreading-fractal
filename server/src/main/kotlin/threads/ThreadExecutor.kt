package com.example.threads

import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService
import java.util.concurrent.Future

interface ThreadExecutor<T> {
    fun submit(task: Callable<T>): Future<T>
    fun shutdown()
}

class ExecutorServiceAdapter<T>(private val executorService: ExecutorService) : ThreadExecutor<T> {
    override fun submit(task: Callable<T>): Future<T> {
        return executorService.submit(task)
    }

    override fun shutdown() {
        executorService.shutdown()
    }
}
