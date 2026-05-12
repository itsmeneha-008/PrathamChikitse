package com.example.prathamchikitse.data

import android.annotation.SuppressLint
import android.app.Application
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.prathamchikitse.model.HospitalModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class HospitalViewModel(application: Application) : AndroidViewModel(application) {
    private val hospitalDao = AppDatabase.getDatabase(application).hospitalDao()
    private val hospitalRepository = HospitalRepository(application)
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    private val _hospitals = MutableStateFlow<List<HospitalModel>>(emptyList())
    val hospitals: StateFlow<List<HospitalModel>> = _hospitals.asStateFlow()

    private val _currentDistrict = MutableStateFlow<String?>(null)
    val currentDistrict: StateFlow<String?> = _currentDistrict.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        prepopulateDatabase()
    }

    private fun prepopulateDatabase() {
        viewModelScope.launch {
            if (hospitalDao.getCount() == 0) {
                val hospitalsFromAssets = hospitalRepository.getAllHospitals()
                hospitalDao.insertHospitals(hospitalsFromAssets)
            }
        }
    }

    fun loadHospitals(district: String? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            if (district != null) {
                hospitalDao.getHospitalsByDistrict(district).collect {
                    _hospitals.value = it
                    _isLoading.value = false
                }
            } else {
                hospitalDao.getAllHospitals().collect {
                    _hospitals.value = it
                    _isLoading.value = false
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun detectLocationAndDistrict() {
        viewModelScope.launch {
            _isLoading.value = true
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        try {
                            val geocoder = Geocoder(getApplication(), Locale.getDefault())
                            val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                            if (!addresses.isNullOrEmpty()) {
                                val district = addresses[0].subAdminArea ?: addresses[0].locality
                                if (district != null) {
                                    _currentDistrict.value = district
                                    loadHospitals(district)
                                } else {
                                    loadHospitals()
                                }
                            }
                        } catch (e: Exception) {
                            loadHospitals()
                        }
                    } else {
                        loadHospitals()
                    }
                    _isLoading.value = false
                }
                .addOnFailureListener {
                    loadHospitals()
                    _isLoading.value = false
                }
        }
    }
}
