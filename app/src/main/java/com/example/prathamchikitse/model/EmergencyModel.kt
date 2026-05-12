package com.example.prathamchikitse.model

import com.google.gson.annotations.SerializedName


data class EmergencyModel(
    @SerializedName("id")
    val id: String,

    @SerializedName("icon")
    val icon: String,

    @SerializedName("title_en")
    val titleEn: String,

    @SerializedName("title_kn")
    val titleKn: String,

    @SerializedName("steps_en")
    val stepsEn: List<String>,

    @SerializedName("steps_kn")
    val stepsKn: List<String>,

    @SerializedName("dos_en")
    val dosEn: List<String>,

    @SerializedName("dos_kn")
    val dosKn: List<String>,

    @SerializedName("donts_en")
    val dontsEn: List<String>,

    @SerializedName("donts_kn")
    val dontsKn: List<String>
)