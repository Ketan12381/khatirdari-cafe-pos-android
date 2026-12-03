package com.khatirdaricafe.pos.data.repository

import com.khatirdaricafe.pos.data.dao.MenuItemDao
import com.khatirdaricafe.pos.data.entity.MenuItemEntity
import kotlinx.coroutines.flow.Flow

class MenuRepository(private val dao: MenuItemDao) {
    fun getAllMenuItems(): Flow<List<MenuItemEntity>> = dao.getAllMenuItems()
    fun getCategories(): Flow<List<String>> = dao.getCategories()
    suspend fun getCount(): Int = dao.getCount()
    suspend fun insertAll(items: List<MenuItemEntity>) = dao.insertAll(items)
}
