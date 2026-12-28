package app.peatus.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build

val LOCATION_PERMISSIONS = arrayOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

/** Follows the phone while the app is on screen. Uses the system providers only. */
class Locator(private val context: Context, private val onLocation: (Location) -> Unit) {
    private val manager = context.getSystemService(LocationManager::class.java)
    private val listener = LocationListener { onLocation(it) }

    fun allowed() = LOCATION_PERMISSIONS.any {
        context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED
    }

    fun enabled() = manager.isLocationEnabled

    @SuppressLint("MissingPermission")
    fun start() {
        if (!allowed()) return
        val providers = providers()
        providers.mapNotNull { manager.getLastKnownLocation(it) }
            .filter { System.currentTimeMillis() - it.time < 2 * 60_000 }
            .maxByOrNull { it.time }
            ?.let(onLocation)
        providers.forEach {
            manager.requestLocationUpdates(it, 5_000L, 15f, context.mainExecutor, listener)
        }
    }

    fun stop() = manager.removeUpdates(listener)

    private fun providers(): List<String> {
        val all = manager.allProviders
        if (Build.VERSION.SDK_INT >= 31 && LocationManager.FUSED_PROVIDER in all) {
            return listOf(LocationManager.FUSED_PROVIDER)
        }
        return listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).filter { it in all }
    }
}
