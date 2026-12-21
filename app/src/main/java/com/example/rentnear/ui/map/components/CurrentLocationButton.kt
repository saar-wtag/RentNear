import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rentnear.ui.states.UserLocationState
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.animation.viewport.MapViewportState


@Composable
fun CurrentLocationButton(
    userLocation: UserLocationState?,
    mapViewportState: MapViewportState,
    modifier: Modifier = Modifier
){
    Box(
        modifier = Modifier
    ){
        FloatingActionButton(
            onClick = {
                userLocation?.let { location ->

                    val point = Point.fromLngLat(
                        location.longitude,
                        location.latitude
                    )

                    mapViewportState.idle()

                    mapViewportState.setCameraOptions {
                        center(point)
                        zoom(14.0)
                        pitch(0.0)
                        bearing(0.0)
                    }
                }
            },

            modifier = modifier ,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = 4.dp
            )
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "Go to current location"
            )
        }
    }

}