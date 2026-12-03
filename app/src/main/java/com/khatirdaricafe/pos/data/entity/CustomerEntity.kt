package com.khatirdaricafe.pos.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val phoneNumber: String,
    val customerName: String,
    val totalVisits: Int = 0,
    val totalSpent: Double = 0.0,
    val lastVisitDate: String = ""
)
