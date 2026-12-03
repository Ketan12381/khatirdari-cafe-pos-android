package com.khatirdaricafe.pos.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val invoiceNumber: String = "",
    val dateTime: String,
    val customerName: String,
    val customerPhone: String,
    val itemsJson: String,
    val subtotal: Double,
    val discountType: String,
    val discountValue: Double,
    val finalAmount: Double,
    val savedFilePath: String = ""
)
