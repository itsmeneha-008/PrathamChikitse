package com.example.prathamchikitse.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val phone: String,
    val name: String,
    val password: String
)
