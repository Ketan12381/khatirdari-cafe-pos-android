package com.khatirdaricafe.pos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.khatirdaricafe.pos.data.entity.MenuItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuItemDao {
    @Query("SELECT * FROM menu_items ORDER BY category, name")
    fun getAllMenuItems(): Flow<List<MenuItemEntity>>

    @Query("SELECT DISTINCT category FROM menu_items ORDER BY category")
    fun getCategories(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM menu_items WHERE category = :category")
    suspend fun getCategoryCount(category: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MenuItemEntity>)
}
