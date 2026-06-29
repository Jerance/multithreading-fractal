package com.example.generators

import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

/**
 * A thread-safe LRU (Least Recently Used) cache implementation.
 * 
 * @param K The type of keys in the cache
 * @param V The type of values in the cache
 * @param maxSize The maximum number of entries in the cache
 */
class LRUCache<K, V>(private val maxSize: Int) {
    // Double-linked list node for tracking access order
    private data class Node<K, V>(
        val key: K,
        var value: V,
        var prev: Node<K, V>? = null,
        var next: Node<K, V>? = null
    )

    // Map for O(1) access to nodes
    private val cache = mutableMapOf<K, Node<K, V>>()
    
    // Head and tail of the doubly-linked list
    private var head: Node<K, V>? = null
    private var tail: Node<K, V>? = null
    
    // Lock for thread safety
    private val lock = ReentrantReadWriteLock()

    /**
     * Gets a value from the cache by key.
     * If the key exists, the entry is moved to the front of the LRU list.
     * 
     * @param key The key to look up
     * @return The value associated with the key, or null if not found
     */
    fun get(key: K): V? {
        return lock.read {
            val node = cache[key] ?: return@read null
            
            // Move to front (most recently used)
            moveToFront(node)
            
            node.value
        }
    }

    /**
     * Puts a key-value pair into the cache.
     * If the key already exists, its value is updated and it's moved to the front.
     * If the cache is full, the least recently used entry is removed.
     * 
     * @param key The key to store
     * @param value The value to store
     */
    fun put(key: K, value: V) {
        lock.write {
            val existingNode = cache[key]
            
            if (existingNode != null) {
                // Update existing node
                existingNode.value = value
                moveToFront(existingNode)
            } else {
                // Create new node
                val newNode = Node(key, value)
                
                // Add to cache map
                cache[key] = newNode
                
                // Add to front of list
                addToFront(newNode)
                
                // Remove least recently used if cache is full
                if (cache.size > maxSize) {
                    removeLRU()
                }
            }
        }
    }

    /**
     * Removes a key-value pair from the cache.
     * 
     * @param key The key to remove
     */
    fun remove(key: K) {
        lock.write {
            val node = cache.remove(key) ?: return@write
            
            // Remove from linked list
            if (node.prev != null) {
                node.prev!!.next = node.next
            } else {
                head = node.next
            }
            
            if (node.next != null) {
                node.next!!.prev = node.prev
            } else {
                tail = node.prev
            }
        }
    }

    /**
     * Clears all entries from the cache.
     */
    fun clear() {
        lock.write {
            cache.clear()
            head = null
            tail = null
        }
    }

    /**
     * Gets the current size of the cache.
     * 
     * @return The number of entries in the cache
     */
    fun size(): Int = lock.read { cache.size }

    /**
     * Moves a node to the front of the LRU list (marking it as most recently used).
     * 
     * @param node The node to move to the front
     */
    private fun moveToFront(node: Node<K, V>) {
        // If already at front, do nothing
        if (node === head) return
        
        // Remove from current position
        if (node.prev != null) {
            node.prev!!.next = node.next
        } else {
            head = node.next
        }
        
        if (node.next != null) {
            node.next!!.prev = node.prev
        } else {
            tail = node.prev
        }
        
        // Add to front
        addToFront(node)
    }

    /**
     * Adds a node to the front of the LRU list.
     * 
     * @param node The node to add to the front
     */
    private fun addToFront(node: Node<K, V>) {
        node.next = head
        node.prev = null
        
        if (head != null) {
            head!!.prev = node
        } else {
            tail = node
        }
        
        head = node
    }

    /**
     * Removes the least recently used entry from the cache.
     */
    private fun removeLRU() {
        val lruNode = tail ?: return
        cache.remove(lruNode.key)
        
        if (lruNode.prev != null) {
            lruNode.prev!!.next = null
            tail = lruNode.prev
        } else {
            head = null
            tail = null
        }
    }
} 