package com.example.threads

import java.util.concurrent.FutureTask
import java.util.concurrent.LinkedBlockingQueue

class FractalThread<T>(
    private val tasks: LinkedBlockingQueue<FutureTask<T>>
) : Thread() {
    override fun run() {
        while (!isInterrupted) {
            try {
                val task = tasks.take()
                task.run()
            } catch (e: InterruptedException) {
                println("thread=${name} interrupted")
                break
            }
        }
    }
}