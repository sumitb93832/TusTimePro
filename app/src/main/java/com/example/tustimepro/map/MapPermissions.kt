package com.example.tustimepro.map

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MapPermissions(locationViewModel: LocationViewModel) {
    val permissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    )

    locationViewModel.updatePermissionState(
        permissionsState.allPermissionsGranted
    )

    LaunchedEffect(Unit) {
        permissionsState.launchMultiplePermissionRequest()
    }
}
