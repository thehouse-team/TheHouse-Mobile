package com.thehouse.app.presentation.explore

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.thehouse.app.domain.room.Bbox
import com.thehouse.app.domain.room.RoomMapMarker
import com.thehouse.app.domain.room.RoomSearchItem
import com.thehouse.app.presentation.components.TheHousePrimaryButton
import com.thehouse.app.ui.theme.Spacing
import org.maplibre.android.MapLibre
import org.maplibre.android.annotations.IconFactory
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import java.util.Locale

private const val MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

@Composable
fun ExploreMapSection(
    markers: List<RoomMapMarker>,
    mapState: MapLoadState,
    selectedMarkerId: String?,
    selectedRoom: RoomSearchItem?,
    pendingCenter: MapCenter?,
    onBboxChanged: (Bbox) -> Unit,
    onMarkerSelected: (String) -> Unit,
    onClearSelection: () -> Unit,
    onCenterUniversity: () -> Unit,
    onCenterMyLocation: () -> Unit,
    onPendingCenterConsumed: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    remember { runCatching { MapLibre.getInstance(context) } }
    var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var renderedMarkerIds by remember { mutableStateOf(setOf<String>()) }
    var markerById by remember { mutableStateOf(mapOf<String, Marker>()) }
    var groupSelection by remember { mutableStateOf<List<RoomMapMarker>>(emptyList()) }

    val mapView = rememberMapViewWithLifecycle()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .semantics { contentDescription = "Mapa de alojamientos" },
        ) {
            AndroidView(
                factory = {
                    mapView.apply {
                        getMapAsync { map ->
                            map.setStyle(MAP_STYLE_URL) { style ->
                                mapLibreMap = map
                                map.uiSettings.isAttributionEnabled = true
                                map.uiSettings.isLogoEnabled = true
                                map.uiSettings.isRotateGesturesEnabled = false
                                map.addOnCameraIdleListener {
                                    val bounds = map.projection.visibleRegion.latLngBounds
                                    val bbox = Bbox(
                                        minLng = bounds.longitudeWest,
                                        minLat = bounds.latitudeSouth,
                                        maxLng = bounds.longitudeEast,
                                        maxLat = bounds.latitudeNorth,
                                    )
                                    onBboxChanged(bbox)
                                }
                                map.setOnMarkerClickListener { marker ->
                                    val id = marker.title.orEmpty()
                                    val group = markers.filter { it.approxLocation.lat == marker.position.latitude && it.approxLocation.lng == marker.position.longitude }
                                    if (group.size > 1) {
                                        groupSelection = group
                                    } else if (id.isNotBlank()) {
                                        onMarkerSelected(id)
                                    }
                                    true
                                }
                                map.addOnMapClickListener {
                                    groupSelection = emptyList()
                                    onClearSelection()
                                    false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(Spacing.sm),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                MapActionButton(icon = { Icon(Icons.Outlined.School, contentDescription = "Centrar en universidad") }, onClick = onCenterUniversity)
                MapActionButton(icon = { Icon(Icons.Outlined.MyLocation, contentDescription = "Mi ubicación") }, onClick = onCenterMyLocation)
            }

            if (mapState is MapLoadState.Loading) {
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(Spacing.sm),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                ) {
                    Text("Cargando alojamientos…", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelMedium)
                }
            }

            Text(
                text = "Ubicación aproximada por privacidad",
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(Spacing.sm)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.88f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        when (mapState) {
            is MapLoadState.ViewportTooWide -> MapInfoCard(mapState.message, action = "Acercar mapa", onAction = onCenterUniversity)
            is MapLoadState.Empty -> MapInfoCard("No hay alojamientos en esta zona. Prueba acercar, alejar o cambiar filtros.")
            is MapLoadState.Error -> MapInfoCard(mapState.message, action = "Reintentar", onAction = onRetry)
            else -> Unit
        }

        if (groupSelection.isNotEmpty()) {
            GroupSelectionCard(
                items = groupSelection,
                onSelect = {
                    groupSelection = emptyList()
                    onMarkerSelected(it.id)
                },
                onDismiss = { groupSelection = emptyList() },
            )
        }

        val selectedMarker = markers.firstOrNull { it.id == selectedMarkerId }
        if (selectedMarker != null) {
            SelectedRoomCard(
                marker = selectedMarker,
                room = selectedRoom,
                onOpen = { onOpenRoom(selectedMarker.id) },
            )
        }
    }

    LaunchedEffect(mapLibreMap, markers) {
        val map = mapLibreMap ?: return@LaunchedEffect
        val style = map.style ?: return@LaunchedEffect
        val newIds = markers.map { it.id }.toSet()
        if (newIds == renderedMarkerIds) return@LaunchedEffect
        map.clear()
        val groups = markers.groupBy { "${it.approxLocation.lat},${it.approxLocation.lng}" }
        val nextMarkers = mutableMapOf<String, Marker>()
        groups.values.forEach { group ->
            val first = group.first()
            val label = if (group.size == 1) "$${first.price}" else "${group.size} alojamientos"
            val icon = IconFactory.getInstance(context).fromBitmap(createPriceMarkerBitmap(context, label, selected = group.any { it.id == selectedMarkerId }))
            val marker = map.addMarker(
                MarkerOptions()
                    .position(LatLng(first.approxLocation.lat, first.approxLocation.lng))
                    .title(if (group.size == 1) first.id else group.joinToString(",") { it.id })
                    .icon(icon),
            )
            group.forEach { nextMarkers[it.id] = marker }
        }
        markerById = nextMarkers
        renderedMarkerIds = newIds
    }

    LaunchedEffect(pendingCenter, mapLibreMap) {
        val center = pendingCenter ?: return@LaunchedEffect
        val map = mapLibreMap ?: return@LaunchedEffect
        val zoom = center.zoom ?: map.cameraPosition.zoom.takeIf { it >= 12.0 } ?: 14.0
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(center.lat, center.lng), zoom))
        onPendingCenterConsumed()
    }
}

@Composable
private fun MapActionButton(icon: @Composable () -> Unit, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) { icon() }
    }
}

@Composable
private fun MapInfoCard(message: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.fillMaxWidth().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(message, style = MaterialTheme.typography.bodyMedium)
            if (action != null && onAction != null) {
                TextButton(onClick = onAction) { Text(action) }
            }
        }
    }
}

@Composable
private fun GroupSelectionCard(items: List<RoomMapMarker>, onSelect: (RoomMapMarker) -> Unit, onDismiss: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text("Alojamientos en esta ubicación", style = MaterialTheme.typography.titleSmall)
            items.forEach { marker ->
                TextButton(onClick = { onSelect(marker) }, modifier = Modifier.fillMaxWidth()) {
                    Text("$${marker.price} MXN · ${String.format(Locale.US, "%.1f", marker.distanceKm)} km")
                }
            }
            TextButton(onClick = onDismiss) { Text("Cerrar") }
        }
    }
}

@Composable
private fun SelectedRoomCard(marker: RoomMapMarker, room: RoomSearchItem?, onOpen: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(room?.title ?: "Alojamiento seleccionado", style = MaterialTheme.typography.titleMedium)
            Text("$${marker.price} MXN/mes", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                "Aprox. ${String.format(Locale.US, "%.1f", marker.distanceKm)} km · ${room?.walkingMinutes?.let { "$it min caminando (estimado)" } ?: "tiempo estimado"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text("La ubicación mostrada es aproximada por privacidad.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(Spacing.xs))
            TheHousePrimaryButton(text = "Ver alojamiento", onClick = onOpen)
        }
    }
}

@Composable
private fun rememberMapViewWithLifecycle(): MapView {
    val context = LocalContext.current
    val mapView = remember {
        runCatching { MapLibre.getInstance(context) }
        MapView(context).apply { onCreate(null) }
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            runCatching { mapView.onStop() }
            runCatching { mapView.onDestroy() }
        }
    }
    return mapView
}

private fun createPriceMarkerBitmap(context: Context, label: String, selected: Boolean): Bitmap {
    val density = context.resources.displayMetrics.density
    val paddingH = (10 * density)
    val paddingV = (6 * density)
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 12 * density
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val textWidth = textPaint.measureText(label)
    val textHeight = textPaint.fontMetrics.run { bottom - top }
    val width = (textWidth + paddingH * 2).toInt().coerceAtLeast((48 * density).toInt())
    val height = (textHeight + paddingV * 2).toInt().coerceAtLeast((32 * density).toInt())
    val bitmap = Bitmap.createBitmap(width, height + (6 * density).toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (selected) android.graphics.Color.parseColor("#0F766E") else android.graphics.Color.parseColor("#1D4ED8")
    }
    val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
    canvas.drawRoundRect(rect, 12 * density, 12 * density, bgPaint)
    val baseline = paddingV - textPaint.fontMetrics.top
    canvas.drawText(label, (width - textWidth) / 2f, baseline, textPaint)
    return bitmap
}
