package com.example.generators

import java.util.concurrent.ConcurrentHashMap

class ImageCache(private val maxEntries: Int = 100) {
    private val cache = LRUCache<String, ByteArray>(maxEntries)
    private val iterationCache = LRUCache<String, Int>(maxEntries)

    /**
     * Stores an image in the cache.
     *
     * @param key The unique key for the image
     * @param imageData The image data to store
     */
    fun put(key: String, imageData: ByteArray) {
        cache.put(key, imageData)
    }

    /**
     * Stores the number of iterations for a key in the cache.
     *
     * @param key The unique key
     * @param iterations The number of iterations to store
     */
    fun putIterations(key: String, iterations: Int) {
        iterationCache.put(key, iterations)
    }

    /**
     * Retrieves an image from the cache.
     *
     * @param key The unique key for the image
     * @return The image data, or null if not found
     */
    fun get(key: String): ByteArray? {
        return cache.get(key)
    }

    /**
     * Retrieves the number of iterations for a key from the cache.
     *
     * @param key The unique key
     * @return The number of iterations, or 0 if not found
     */
    fun getIterations(key: String): Int {
        return iterationCache.get(key) ?: 0
    }

    /** Removes all data from the cache. */
    fun clear() {
        cache.clear()
        iterationCache.clear()
    }
}
