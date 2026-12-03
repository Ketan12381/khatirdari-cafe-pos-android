package com.khatirdaricafe.pos.model

import com.khatirdaricafe.pos.data.entity.MenuItemEntity

data class CartItem(
    val menuItem: MenuItemEntity,
    val quantity: Int = 1
) {
    val lineTotal: Int get() = menuItem.price * quantity
}
