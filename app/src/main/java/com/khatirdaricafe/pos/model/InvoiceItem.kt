package com.khatirdaricafe.pos.model

data class InvoiceItem(
    val name: String,
    val variant: String?,
    val quantity: Int,
    val rate: Int,
    val amount: Int
)
