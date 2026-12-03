package com.khatirdaricafe.pos.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InvoiceDao {
    @Query("SELECT * FROM invoices ORDER BY id DESC")
    fun getAllInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getInvoiceById(id: Int): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE customerPhone = :phone ORDER BY id DESC")
    fun getInvoicesByPhone(phone: String): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE dateTime LIKE :datePrefix || '%' ORDER BY id DESC")
    suspend fun getInvoicesByDatePrefix(datePrefix: String): List<InvoiceEntity>

    @Insert
    suspend fun insert(invoice: InvoiceEntity): Long

    @Update
    suspend fun update(invoice: InvoiceEntity)

    @Query("UPDATE invoices SET invoiceNumber = :number, savedFilePath = :path WHERE id = :id")
    suspend fun updateInvoiceMeta(id: Int, number: String, path: String)

    @Query(
        "SELECT * FROM invoices WHERE invoiceNumber LIKE '%' || :query || '%' " +
        "OR customerName LIKE '%' || :query || '%' " +
        "OR customerPhone LIKE '%' || :query || '%' ORDER BY id DESC"
    )
    fun searchInvoices(query: String): Flow<List<InvoiceEntity>>
}
