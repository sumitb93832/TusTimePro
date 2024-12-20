package com.example.tustimepro.map

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData

class LocationViewModel(application: Application) : AndroidViewModel(application) {
    private val locationPermissionState = MutableLiveData(false)

    fun hasPermission(): Boolean = locationPermissionState.value == true

    fun updatePermissionState(permissionGranted: Boolean) {
        locationPermissionState.value = permissionGranted
    }
}
