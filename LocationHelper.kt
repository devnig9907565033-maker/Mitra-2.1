package com.example.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
    val isLiveGps: Boolean,
    val label: String
)

object LocationHelper {
    // Default hub (Indore, Vijay Nagar) when GPS is unavailable or permission not yet granted
    val defaultGeoPoint = GeoPoint(
        latitude = 22.7533,
        longitude = 75.8937,
        isLiveGps = false,
        label = "Vijay Nagar, Indore (Default Hub)"
    )

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun getLastKnownLocation(context: Context): GeoPoint? {
        if (!hasLocationPermission(context)) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )

        var bestLocation: Location? = null
        for (provider in providers) {
            val candidate = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            if (candidate != null) {
                if (bestLocation == null || candidate.accuracy < bestLocation.accuracy) {
                    bestLocation = candidate
                }
            }
        }

        return bestLocation?.let {
            GeoPoint(
                latitude = it.latitude,
                longitude = it.longitude,
                isLiveGps = true,
                label = "Live GPS (${formatCoord(it.latitude)}, ${formatCoord(it.longitude)})"
            )
        }
    }

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun formatDistance(km: Double): String {
        val rounded = (km * 10.0).roundToInt() / 10.0
        return "$rounded km away"
    }

    fun formatCoord(value: Double): String = String.format("%.4f", value)
}
