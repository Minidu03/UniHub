package com.minidu03.unihub.ui.screens.boarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.firebase.firestore.FirebaseFirestore
import com.minidu03.unihub.ui.theme.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun BoardingMapScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var mapView by remember { mutableStateOf<MapView?>(null) }

    val sriLankaCenter = GeoPoint(7.8731, 80.7718)

    val universities = listOf(
        Triple("🏛 University of Moratuwa", 6.7960, 79.9003),
        Triple("🏛 University of Colombo", 6.9022, 79.8607),
        Triple("🏛 University of Peradeniya", 7.2548, 80.5944),
        Triple("🏛 SLIIT Malabe", 6.9147, 79.9726),
        Triple("🏛 NSBM Green University", 6.8216, 80.0394),
        Triple("🏛 University of Kelaniya", 7.0004, 79.9198),
        Triple("🏛 University of Ruhuna", 5.9549, 80.5550),
        Triple("🏛 University of Jaffna", 9.6615, 80.0255),
        Triple("🏛 NIBM Colombo", 6.9213, 79.8608),
        Triple("🏛 Sabaragamuwa University", 6.6882, 80.3630),
        Triple("🏛 Wayamba University", 7.5489, 80.3516),
        Triple("🏛 Uva Wellassa University", 6.9934, 81.0550)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // OSMDroid Map
        AndroidView(
            factory = { ctx ->
                Configuration.getInstance().userAgentValue = ctx.packageName
                Configuration.getInstance().osmdroidBasePath =
                    ctx.getExternalFilesDir(null)
                Configuration.getInstance().osmdroidTileCache =
                    java.io.File(ctx.getExternalFilesDir(null), "tiles")

                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(7.5)
                    controller.setCenter(sriLankaCenter)

                    // Add university markers
                    universities.forEach { (name, lat, lng) ->
                        val marker = Marker(this).apply {
                            position = GeoPoint(lat, lng)
                            title = name
                            snippet = "Find boarding near $name"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        }
                        overlays.add(marker)
                    }

                    // Load real listings from Firestore
                    FirebaseFirestore.getInstance()
                        .collection("boardingPlaces")
                        .get()
                        .addOnSuccessListener { docs ->
                            docs.forEach { doc ->
                                val lat = doc.getDouble("latitude") ?: 0.0
                                val lng = doc.getDouble("longitude") ?: 0.0
                                val title = doc.getString("title") ?: ""
                                val price = doc.getDouble("price") ?: 0.0
                                val address = doc.getString("address") ?: ""

                                if (lat != 0.0 && lng != 0.0) {
                                    val marker = Marker(this).apply {
                                        position = GeoPoint(lat, lng)
                                        this.title = "🏠 $title"
                                        snippet = "LKR ${String.format("%,.0f", price)}/mo · $address"
                                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    }
                                    overlays.add(marker)
                                }
                            }
                            invalidate()
                        }

                    mapView = this
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            NavyDark.copy(alpha = 0.9f),
                            NavyDark.copy(alpha = 0f)
                        )
                    )
                )
                .padding(16.dp)
                .padding(top = 32.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = CardWhite
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Boarding Map — Sri Lanka",
                        color = CardWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "📍 Tap markers for details",
                        color = Gold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FloatingActionButton(
                onClick = {
                    mapView?.controller?.animateTo(sriLankaCenter)
                    mapView?.controller?.setZoom(7.5)
                },
                containerColor = NavyDark,
                contentColor = Gold,
                modifier = Modifier.size(46.dp)
            ) {
                Text("🇱🇰", fontSize = 18.sp)
            }

            FloatingActionButton(
                onClick = {
                    mapView?.controller?.animateTo(GeoPoint(6.9271, 79.8612))
                    mapView?.controller?.setZoom(13.0)
                },
                containerColor = Gold,
                contentColor = NavyDark,
                modifier = Modifier.size(46.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null)
            }
        }

        // Legend
        Card(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardWhite.copy(alpha = 0.95f)
            )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = "🏛 = University",
                    fontSize = 11.sp,
                    color = TextPrimary
                )
                Text(
                    text = "🏠 = Boarding place",
                    fontSize = 11.sp,
                    color = TextPrimary
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mapView?.onDetach()
        }
    }
}