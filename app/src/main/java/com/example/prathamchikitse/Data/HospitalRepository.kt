package com.example.prathamchikitse.data

import android.content.Context
import com.example.prathamchikitse.model.HospitalModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HospitalRepository(private val context: Context) {
    private val gson = Gson()

    fun getAllHospitals(): List<HospitalModel> {
        return try {
            val jsonString = context.assets.open("hospitals.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<HospitalModel>>() {}.type
            gson.fromJson(jsonString, listType)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getHospitalsByDistrict(district: String): List<HospitalModel> {
        return getAllHospitals().filter { it.district.equals(district, ignoreCase = true) }
    }
}
