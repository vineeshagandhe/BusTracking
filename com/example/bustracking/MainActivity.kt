package com.example.bustracking

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.database.FirebaseDatabase
import com.google.maps.android.compose.*


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        val database =
            FirebaseDatabase.getInstance().reference

        // Permission launcher
        val permissionLauncher =
            registerForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

        // Request location permission
        if (
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            permissionLauncher.launch(
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }

        setContent {

            // Current location state
            var currentLocation by remember {
                mutableStateOf(
                    LatLng(12.9716, 77.5946)
                )
            }

            // Camera state
            val cameraPositionState =
                rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(
                        currentLocation,
                        15f
                    )
                }

            // Get GPS location once
            LaunchedEffect(Unit) {

                if (
                    ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {

                    fusedLocationClient.lastLocation
                        .addOnSuccessListener { location ->

                            if (location != null) {

                                val lat = location.latitude
                                val lng = location.longitude

                                currentLocation =
                                    LatLng(lat, lng)

                                // Move camera
                                cameraPositionState.position =
                                    CameraPosition.fromLatLngZoom(
                                        currentLocation,
                                        15f
                                    )

                                // Upload to Firebase
                                database.child("bus")
                                    .child("latitude")
                                    .setValue(lat)

                                database.child("bus")
                                    .child("longitude")
                                    .setValue(lng)

                                Toast.makeText(
                                    this@MainActivity,
                                    "Location Uploaded",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }
            }

            // Google Map
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState
            ) {

                // Bus Marker
                Marker(
                    state = MarkerState(
                        position = currentLocation
                    ),
                    title = "College Bus"
                )
            }
        }
    }
}