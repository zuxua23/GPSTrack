package com.example.gpstracker.ui

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gpstracker.LocationService
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.FirebaseDatabase

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun TrackingScreen() {
    val context = LocalContext.current

    var accuracy by remember { mutableStateOf("--") }
    var lat by remember { mutableStateOf("--") }
    var lng by remember { mutableStateOf("--") }
    var timestamp by remember { mutableStateOf("--") }
    var isTracking by remember { mutableStateOf(false) }

    val permissions = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    LaunchedEffect(Unit) {
        FirebaseDatabase.getInstance().reference
            .child("locations")
            .child("user_hana")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    accuracy = snapshot.child("accuracy").value?.toString() ?: "--"
                    lat = snapshot.child("lat").value?.toString() ?: "--"
                    lng = snapshot.child("lng").value?.toString() ?: "--"
                    timestamp = snapshot.child("timestamp").value?.toString() ?: "--"
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("GPS Firebase Tracker", fontSize = 22.sp)
        Spacer(Modifier.height(32.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Latitude  : $lat")
                Text("Longitude : $lng")
                Text("Accuracy : $accuracy m")
                Text("Time Stamp : $timestamp")
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = {
                if (permissions.allPermissionsGranted) {
                    val intent = Intent(context, LocationService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(intent)
                    } else {
                        context.startService(intent)
                    }
                    isTracking = true
                } else {
                    permissions.launchMultiplePermissionRequest()
                }
            },
            enabled = !isTracking
        ) { Text("Start Tracking") }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                context.stopService(Intent(context, LocationService::class.java))
                isTracking = false
            },
            enabled = isTracking,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) { Text("Stop Tracking") }
    }
}