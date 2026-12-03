package com.khatirdaricafe.pos.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val variant: String? = null,
    val price: Int,
    val isVeg: Boolean = true
) {
    val displayName: String
        get() = if (variant != null) "$name ($variant)" else name
}
