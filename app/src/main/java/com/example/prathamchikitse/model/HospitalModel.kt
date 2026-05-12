package com.example.prathamchikitse.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "hospitals")
data class HospitalModel(
    @PrimaryKey @SerializedName("id") val id: String,
    @SerializedName("district") val district: String,
    @SerializedName("name") val name: String,
    @SerializedName("location") val location: String,
    @SerializedName("phone") val phone: String
)
