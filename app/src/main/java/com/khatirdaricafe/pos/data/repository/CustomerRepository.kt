package com.khatirdaricafe.pos.data.repository

import com.khatirdaricafe.pos.data.dao.CustomerDao
import com.khatirdaricafe.pos.data.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow

class CustomerRepository(private val dao: CustomerDao) {
    fun getAllCustomers(): Flow<List<CustomerEntity>> = dao.getAllCustomers()
    fun searchCustomers(query: String): Flow<List<CustomerEntity>> = dao.searchCustomers(query)
    suspend fun getCustomerByPhone(phone: String): CustomerEntity? = dao.getCustomerByPhone(phone)
    suspend fun upsert(customer: CustomerEntity) = dao.upsert(customer)
    suspend fun getCount(): Int = dao.getCount()
}
