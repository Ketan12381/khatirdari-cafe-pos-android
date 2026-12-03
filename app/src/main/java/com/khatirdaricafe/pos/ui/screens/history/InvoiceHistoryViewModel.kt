package com.khatirdaricafe.pos.ui.screens.history

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.khatirdaricafe.pos.KhatirdariApp
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.data.repository.InvoiceRepository
import com.khatirdaricafe.pos.model.InvoiceItem
import com.khatirdaricafe.pos.util.BackupPrefs
import com.khatirdaricafe.pos.util.InvoiceRenderer
import com.khatirdaricafe.pos.util.ShareHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InvoiceHistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as KhatirdariApp).database
    private val invoiceRepo = InvoiceRepository(db.invoiceDao())

    private val allInvoices = invoiceRepo.getAllInvoices()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedInvoice = MutableStateFlow<InvoiceEntity?>(null)
    val selectedInvoice: StateFlow<InvoiceEntity?> = _selectedInvoice.asStateFlow()

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    val filteredInvoices: StateFlow<List<InvoiceEntity>> =
        combine(allInvoices, _searchQuery) { invoices, query ->
            if (query.isBlank()) invoices
            else invoices.filter {
                it.invoiceNumber.contains(query, ignoreCase = true) ||
                        it.customerName.contains(query, ignoreCase = true) ||
                        it.customerPhone.contains(query)
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openInvoice(invoice: InvoiceEntity) {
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

    fun closeInvoice() {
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

    fun uploadTodaysBillsToDrive(context: Context, onEmpty: () -> Unit) {
        viewModelScope.launch {
            val todayPrefix = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            val todaysInvoices = withContext(Dispatchers.IO) {
                invoiceRepo.getInvoicesByDatePrefix(todayPrefix)
            }
            if (todaysInvoices.isEmpty()) {
                onEmpty()
                return@launch
            }
            val files = withContext(Dispatchers.IO) {
                BackupPrefs.renderInvoicesToCache(context, todaysInvoices)
            }
            ShareHelper.uploadToDrive(context, files, BackupPrefs.getEmail(context))
        }
    }

    fun emailTodaysBills(context: Context, email: String, onEmpty: () -> Unit) {
        viewModelScope.launch {
            val todayPrefix = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            val todaysInvoices = withContext(Dispatchers.IO) {
                invoiceRepo.getInvoicesByDatePrefix(todayPrefix)
            }
            if (todaysInvoices.isEmpty()) {
                onEmpty()
                return@launch
            }
            val files = withContext(Dispatchers.IO) {
                BackupPrefs.renderInvoicesToCache(context, todaysInvoices)
            }
            val totalAmount = todaysInvoices.sumOf { it.finalAmount }.toInt()
            ShareHelper.emailBills(
                context = context,
                email = email,
                subject = "Khatirdari Cafe Bills - $todayPrefix (${todaysInvoices.size} bills)",
                body = "Attached ${todaysInvoices.size} bills for $todayPrefix.\nTotal Revenue: \u20B9$totalAmount",
                files = files
            )
        }
    }
}
