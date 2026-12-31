package com.example.rentnear.ui.map
import android.util.Log
import com.mapbox.common.Cancelable
import com.mapbox.common.MapboxOptions
import com.mapbox.common.TileRegionLoadOptions
import com.mapbox.common.TileStore
import com.mapbox.geojson.Point
import com.mapbox.geojson.Polygon
import com.mapbox.maps.GlyphsRasterizationMode
import com.mapbox.maps.OfflineManager
import com.mapbox.maps.Style
import com.mapbox.maps.StylePackLoadOptions
import com.mapbox.maps.TilesetDescriptorOptions
import com.mapbox.maps.mapsOptions

object OfflineRegionManager {

    private val offlineManager: OfflineManager = OfflineManager()
    private val tileStore: TileStore? = MapboxOptions.mapsOptions.tileStore
    private val dhakaRegion = Polygon.fromLngLats(
        listOf(
            listOf(
                Point.fromLngLat(90.34, 23.72),
                Point.fromLngLat(90.47, 23.72),
                Point.fromLngLat(90.47, 23.89),
                Point.fromLngLat(90.34, 23.89),
                Point.fromLngLat(90.34, 23.72)
            )
        )
    )

    fun downloadStylePack(
        styleUri: String,
        onComplete: (Boolean) -> Unit
    ): Cancelable {

        val options = StylePackLoadOptions.Builder()
            .glyphsRasterizationMode(
                GlyphsRasterizationMode.IDEOGRAPHS_RASTERIZED_LOCALLY
            )
            .acceptExpired(true)
            .build()

        return offlineManager.loadStylePack(
            styleUri,
            options,
            { progress ->
                Log.d(
                    "OfflineMap",
                    "Style: ${progress.completedResourceCount}/" +
                            "${progress.requiredResourceCount}"
                )
            }
        ) { result ->

            if (result.isValue) {
                Log.d("OfflineMap", "Style pack downloaded")
                onComplete(true)
            } else {
                Log.e("OfflineMap", "Style pack download failed")
                onComplete(false)
            }
        }
    }

    fun downloadRegion(
        styleUri: String,
        onComplete: (Boolean) -> Unit
    ): Cancelable? {
        val store = tileStore

        if (store == null) {
            onComplete(false)
            return null
        }
        val descriptorOptions = TilesetDescriptorOptions.Builder()
            .styleURI(styleUri)
            .minZoom(10)
            .maxZoom(15)
            .build()

        val descriptor =
            offlineManager.createTilesetDescriptor(
                descriptorOptions
            )

        val options = TileRegionLoadOptions.Builder()
            .geometry(dhakaRegion)
            .descriptors(listOf(descriptor))
            .acceptExpired(true)
            .build()

        return store.loadTileRegion(
            regionId(styleUri),
            options,
            { progress ->
                Log.d(
                    "OfflineMap",
                    "Tiles: ${progress.completedResourceCount}/" +
                            "${progress.requiredResourceCount}"
                )
            }
        ) { result ->
            if (result.isValue) {
                Log.d("OfflineMap", "Tile region downloaded")
                onComplete(true)
            } else {
                Log.e("OfflineMap", "Tile download failed")
                onComplete(false)
            }
        }

    }
    fun isMapDownloaded(
        styleUri: String,
        onComplete: (Boolean) -> Unit
    ) {
        val store = tileStore

        if (store == null) {
            onComplete(false)
            return
        }

        offlineManager.getAllStylePacks { result ->

            val styleDownloaded = result.value?.any { pack ->
                pack.styleURI == styleUri &&
                        pack.requiredResourceCount > 0 &&
                        pack.completedResourceCount ==
                        pack.requiredResourceCount
            } ?: false

            if (!styleDownloaded) {
                onComplete(false)
            } else {

                store.getAllTileRegions { regionResult ->

                    val regionDownloaded =
                        regionResult.value?.any { region ->
                            region.id == regionId(styleUri) &&
                                    region.requiredResourceCount > 0 &&
                                    region.completedResourceCount ==
                                    region.requiredResourceCount
                        } ?: false

                    onComplete(regionDownloaded)
                }
            }
        }
    }
    private fun regionId(styleUri: String): String {
        return if (styleUri == Style.DARK) {
            "dhaka-dark"
        } else {
            "dhaka-streets"
        }
    }
}