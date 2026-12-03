package com.khatirdaricafe.pos.data.repository

import com.khatirdaricafe.pos.data.dao.InvoiceDao
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import kotlinx.coroutines.flow.Flow

class InvoiceRepository(private val dao: InvoiceDao) {
    fun getAllInvoices(): Flow<List<InvoiceEntity>> = dao.getAllInvoices()

    fun searchInvoices(query: String): Flow<List<InvoiceEntity>> = dao.searchInvoices(query)

    fun getInvoicesByPhone(phone: String): Flow<List<InvoiceEntity>> = dao.getInvoicesByPhone(phone)

    suspend fun getInvoicesByDatePrefix(datePrefix: String): List<InvoiceEntity> =
        dao.getInvoicesByDatePrefix(datePrefix)

    suspend fun createInvoice(invoice: InvoiceEntity): InvoiceEntity {
        val id = dao.insert(invoice)
        val number = "KC-${1000 + id}"
        return invoice.copy(id = id.toInt(), invoiceNumber = number)
    }

    suspend fun updateInvoice(invoice: InvoiceEntity) {
        dao.update(invoice)
    }

    suspend fun updateInvoiceMeta(id: Int, number: String, path: String) {
        dao.updateInvoiceMeta(id, number, path)
    }

    suspend fun getInvoiceById(id: Int): InvoiceEntity? = dao.getInvoiceById(id)
}
