

import com.example.generators.ImageCache
class TileManager(private val tileSize: Int = 256) {
    private val tileCache = ImageCache(500)
    
    fun getTileKey(zoom: Double, panX: Double, panY: Double, tileX: Int, tileY: Int): String {
        return "tile_${zoom}_${panX}_${panY}_${tileX}_${tileY}"
    }
    
    fun getCachedTilesForRegion(zoom: Double, panX: Double, panY: Double): List<Pair<Int, Int>> {
        // Return coordinates of cached tiles for this region
        val cachedTiles = mutableListOf<Pair<Int, Int>>()
        for (tileX in 0 until (tileSize * zoom).toInt()) {
            for (tileY in 0 until (tileSize * zoom).toInt()) {
                val tileKey = getTileKey(zoom, panX, panY, tileX, tileY)
                if (tileCache.get(tileKey) != null) {
                    cachedTiles.add(Pair(tileX, tileY))
                }
            }
        }
        return cachedTiles
    }
}