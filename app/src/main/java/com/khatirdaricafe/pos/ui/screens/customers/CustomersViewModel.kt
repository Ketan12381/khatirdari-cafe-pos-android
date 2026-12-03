package com.khatirdaricafe.pos.ui.screens.customers

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.khatirdaricafe.pos.KhatirdariApp
import com.khatirdaricafe.pos.data.entity.CustomerEntity
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.data.repository.CustomerRepository
import com.khatirdaricafe.pos.data.repository.InvoiceRepository
import com.khatirdaricafe.pos.model.InvoiceItem
import com.khatirdaricafe.pos.util.CsvExporter
import com.khatirdaricafe.pos.util.InvoiceRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalCoroutinesApi::class)
class CustomersViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as KhatirdariApp).database
    private val customerRepo = CustomerRepository(db.customerDao())
    private val invoiceRepo = InvoiceRepository(db.invoiceDao())

    private val allCustomers = customerRepo.getAllCustomers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<CustomerEntity?>(null)
    val selectedCustomer: StateFlow<CustomerEntity?> = _selectedCustomer.asStateFlow()

    val customerOrders: StateFlow<List<InvoiceEntity>> =
        _selectedCustomer.flatMapLatest { customer ->
            if (customer == null) flowOf(emptyList())
            else invoiceRepo.getInvoicesByPhone(customer.phoneNumber)
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedInvoice = MutableStateFlow<InvoiceEntity?>(null)
    val selectedInvoice: StateFlow<InvoiceEntity?> = _selectedInvoice.asStateFlow()

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    val filteredCustomers: StateFlow<List<CustomerEntity>> =
        combine(allCustomers, _searchQuery) { customers, query ->
            if (query.isBlank()) customers
            else customers.filter {
                it.customerName.contains(query, ignoreCase = true) ||
                        it.phoneNumber.contains(query)
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openCustomer(customer: CustomerEntity) {
        _selectedCustomer.value = customer
    }

    fun closeCustomer() {
        _selectedCustomer.value = null
    }

    fun openOrderInvoice(invoice: InvoiceEntity) {
        viewModelScope.launch {
            val ctx = getApplication<KhatirdariApp>()
            val bitmap = withContext(Dispatchers.IO) {
                val listType = object : TypeToken<List<InvoiceItem>>() {}.type
                val items: List<InvoiceItem> = try {
                    Gson().fromJson(invoice.itemsJson, listType) ?: emptyList()
                } catch (_: Exception) {
                    emptyList()
                }
                InvoiceRenderer.render(ctx, invoice, items)
            }
            _selectedBitmap.value = bitmap
            _selectedInvoice.value = invoice
        }
    }

    fun closeOrderInvoice() {
        _selectedInvoice.value = null
        _selectedBitmap.value = null
    }

    fun getInvoiceFile(context: Context): File? {
        val bitmap = _selectedBitmap.value ?: return null
        val invoice = _selectedInvoice.value ?: return null
        val cacheDir = File(context.cacheDir, "invoices")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val file = File(cacheDir, "${invoice.invoiceNumber}.png")
        FileOutputStream(file).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        return file
    }

    fun exportToCsv(context: Context, onComplete: (String) -> Unit) {
        viewModelScope.launch {
            val customers = allCustomers.value
            val path = CsvExporter.exportCustomers(context, customers)
            onComplete(path)
        }
    }
}
