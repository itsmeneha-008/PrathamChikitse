package com.example.prathamchikitse.data

import android.content.Context
import com.example.prathamchikitse.model.EmergencyModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class EmergencyRepository(private val context: Context) {
    private val gson = Gson()

    fun getAllEmergencies(): List<EmergencyModel> {
        return try {
            val jsonString = context.assets.open("emergencies.json").bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<EmergencyModel>>() {}.type
            gson.fromJson(jsonString, listType)
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getEmergencyById(id: String): EmergencyModel? {
        return getAllEmergencies().find { it.id == id }
    }
}
