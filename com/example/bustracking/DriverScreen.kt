package com.example.bustracking

import android.Manifest
import android.content.pm.PackageManager
import android.os.Looper
import android.widget.Toast

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat

import com.google.android.gms.location.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng

import com.google.firebase.database.FirebaseDatabase
import androidx.compose.ui.platform.LocalContext
import com.google.maps.android.compose.*

@Composable
fun DriverScreen(
    fusedLocationClient:
    FusedLocationProviderClient
) {

    val context = LocalContext.current
    val database =
        FirebaseDatabase.getInstance().reference

    var currentLocation by remember {

        mutableStateOf(
            LatLng(12.9716, 77.5946)
        )
    }

    val cameraPositionState =
        rememberCameraPositionState {

            position =
                CameraPosition.fromLatLngZoom(
                    currentLocation,
                    15f
                )
        }

    LaunchedEffect(Unit) {

        if (
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            val locationRequest =
                LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    5000
                ).build()

            val locationCallback =
                object : LocationCallback() {

                    override fun onLocationResult(
                        result: LocationResult
                    ) {

                        val location =
                            result.lastLocation

                        if (location != null) {

                            val lat =
                                location.latitude

                            val lng =
                                location.longitude

                            currentLocation =
                                LatLng(lat, lng)

                            cameraPositionState.position =
                                CameraPosition.fromLatLngZoom(
                                    currentLocation,
                                    15f
                                )

                            database.child("bus")
                                .child("latitude")
                                .setValue(lat)

                            database.child("bus")
                                .child("longitude")
                                .setValue(lng)
                        }
                    }
                }

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {

        Marker(
            state = MarkerState(
                position = currentLocation
            ),
            title = "Driver Bus"
        )
    }
}