package com.cursokotlin.contactos_app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val phone: String,
    val email: String,
    val photoRes: Int,
    val countryIso: String = "MX",
    val countryCode: String = "+52"
)