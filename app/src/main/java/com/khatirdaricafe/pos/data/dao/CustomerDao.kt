package com.khatirdaricafe.pos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.khatirdaricafe.pos.data.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY lastVisitDate DESC")
    fun getAllCustomers(): Flow<List<CustomerEntity>>

    @Query(
        "SELECT * FROM customers WHERE phoneNumber LIKE '%' || :query || '%' " +
        "OR customerName LIKE '%' || :query || '%' ORDER BY lastVisitDate DESC LIMIT 5"
    )
    fun searchCustomers(query: String): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE phoneNumber = :phone LIMIT 1")
    suspend fun getCustomerByPhone(phone: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(customer: CustomerEntity)

    @Query("SELECT COUNT(*) FROM customers")
    suspend fun getCount(): Int
}
