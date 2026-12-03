package com.khatirdaricafe.pos.ui.screens.pos

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.khatirdaricafe.pos.KhatirdariApp
import com.khatirdaricafe.pos.data.entity.CustomerEntity
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.data.entity.MenuItemEntity
import com.khatirdaricafe.pos.data.repository.CustomerRepository
import com.khatirdaricafe.pos.data.repository.InvoiceRepository
import com.khatirdaricafe.pos.data.repository.MenuRepository
import com.khatirdaricafe.pos.model.CartItem
import com.khatirdaricafe.pos.model.InvoiceItem
import com.khatirdaricafe.pos.util.InvoiceRenderer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class PosViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as KhatirdariApp).database
    private val menuRepo = MenuRepository(db.menuItemDao())
    private val customerRepo = CustomerRepository(db.customerDao())
    private val invoiceRepo = InvoiceRepository(db.invoiceDao())

    private val allMenuItems = menuRepo.getAllMenuItems()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val categories = menuRepo.getCategories()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredMenuItems: StateFlow<List<MenuItemEntity>> =
        combine(allMenuItems, _selectedCategory, _searchQuery) { items, cat, query ->
            items.filter { item ->
                (cat == null || item.category == cat) &&
                        (query.isBlank() || item.name.contains(query, ignoreCase = true) ||
                                (item.variant?.contains(query, ignoreCase = true) == true))
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // ── Cart ──
    private val _cart = MutableStateFlow<Map<Int, CartItem>>(emptyMap())
    val cart: StateFlow<Map<Int, CartItem>> = _cart.asStateFlow()

    val cartItemCount: StateFlow<Int> = _cart.map { it.values.sumOf { c -> c.quantity } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)
    val cartTotal: StateFlow<Int> = _cart.map { it.values.sumOf { c -> c.lineTotal } }
        .stateIn(viewModelScope, SharingStarted.Lazily, 0)

    // ── Checkout state ──
    private val _customerName = MutableStateFlow("")
    val customerName: StateFlow<String> = _customerName.asStateFlow()
    private val _customerPhone = MutableStateFlow("")
    val customerPhone: StateFlow<String> = _customerPhone.asStateFlow()
    private val _discountType = MutableStateFlow("FLAT")
    val discountType: StateFlow<String> = _discountType.asStateFlow()
    private val _discountValue = MutableStateFlow(0.0)
    val discountValue: StateFlow<Double> = _discountValue.asStateFlow()

    private val _customerSuggestions = MutableStateFlow<List<CustomerEntity>>(emptyList())
    val customerSuggestions: StateFlow<List<CustomerEntity>> = _customerSuggestions.asStateFlow()

    private val _showCheckout = MutableStateFlow(false)
    val showCheckout: StateFlow<Boolean> = _showCheckout.asStateFlow()

    private val _generatedInvoice = MutableStateFlow<InvoiceEntity?>(null)
    val generatedInvoice: StateFlow<InvoiceEntity?> = _generatedInvoice.asStateFlow()

    private val _invoiceBitmap = MutableStateFlow<Bitmap?>(null)
    val invoiceBitmap: StateFlow<Bitmap?> = _invoiceBitmap.asStateFlow()

    private val _editingInvoice = MutableStateFlow<InvoiceEntity?>(null)
    val editingInvoice: StateFlow<InvoiceEntity?> = _editingInvoice.asStateFlow()

    val finalAmount: StateFlow<Double> =
        combine(cartTotal, _discountType, _discountValue) { total, type, value ->
            val discount = when (type) {
                "PERCENT" -> total * value / 100.0
                else -> value
            }
            maxOf(0.0, total - discount)
        }.stateIn(viewModelScope, SharingStarted.Lazily, 0.0)

    // ── Actions ──
    fun setCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCustomerName(name: String) {
        _customerName.value = name
        if (name.length >= 2) {
            viewModelScope.launch {
                customerRepo.searchCustomers(name).collectLatest {
                    _customerSuggestions.value = it
                }
            }
        } else {
            _customerSuggestions.value = emptyList()
        }
    }

    fun setCustomerPhone(phone: String) {
        _customerPhone.value = phone.take(10)
        if (phone.length >= 3) {
            viewModelScope.launch {
                customerRepo.searchCustomers(phone).collectLatest {
                    _customerSuggestions.value = it
                }
            }
        } else {
            _customerSuggestions.value = emptyList()
        }
    }

    fun selectCustomerSuggestion(customer: CustomerEntity) {
        _customerName.value = customer.customerName
        _customerPhone.value = customer.phoneNumber
        _customerSuggestions.value = emptyList()
    }

    fun setDiscountType(type: String) {
        _discountType.value = type
    }

    fun setDiscountValue(value: Double) {
        _discountValue.value = value
    }

    fun showCheckout() {
        _showCheckout.value = true
    }

    fun hideCheckout() {
        _showCheckout.value = false
    }

    fun addToCart(item: MenuItemEntity) {
        _cart.update { current ->
            val existing = current[item.id]
            if (existing != null) {
                current + (item.id to existing.copy(quantity = existing.quantity + 1))
            } else {
                current + (item.id to CartItem(item, 1))
            }
        }
    }

    fun removeFromCart(itemId: Int) {
        _cart.update { current ->
            val existing = current[itemId] ?: return@update current
            if (existing.quantity > 1) {
                current + (itemId to existing.copy(quantity = existing.quantity - 1))
            } else {
                current - itemId
            }
        }
    }

    fun getQuantity(itemId: Int): Int = _cart.value[itemId]?.quantity ?: 0

    fun loadInvoiceForEdit(invoice: InvoiceEntity) {
        val listType = object : TypeToken<List<InvoiceItem>>() {}.type
        val items: List<InvoiceItem> = try {
            Gson().fromJson(invoice.itemsJson, listType) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val menuList = allMenuItems.value
        val newCart = mutableMapOf<Int, CartItem>()
        items.forEachIndexed { idx, invItem ->
            val matched = menuList.find {
                it.name.equals(invItem.name, ignoreCase = true) && it.variant == invItem.variant
            } ?: MenuItemEntity(
                id = -(idx + 1),
                name = invItem.name,
                category = "CUSTOM",
                variant = invItem.variant,
                price = invItem.rate,
                isVeg = true
            )
            newCart[matched.id] = CartItem(matched, invItem.quantity)
        }

        _cart.value = newCart
        _customerName.value = if (invoice.customerName == "Walk-in Customer") "" else invoice.customerName
        _customerPhone.value = invoice.customerPhone
        _discountType.value = invoice.discountType
        _discountValue.value = invoice.discountValue
        _editingInvoice.value = invoice
        _generatedInvoice.value = null
        _invoiceBitmap.value = null
        _showCheckout.value = false
    }

    fun cancelEdit() {
        _editingInvoice.value = null
        _cart.value = emptyMap()
        _customerName.value = ""
        _customerPhone.value = ""
        _discountType.value = "FLAT"
        _discountValue.value = 0.0
    }

    fun generateInvoice() {
        viewModelScope.launch {
            val cartItems = _cart.value.values.toList()
            if (cartItems.isEmpty()) return@launch

            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            val dateTime = dateFormat.format(Date())
            val subtotal = cartItems.sumOf { it.lineTotal }.toDouble()
            val dType = _discountType.value
            val dValue = _discountValue.value
            val discount = when (dType) {
                "PERCENT" -> subtotal * dValue / 100.0
                else -> dValue
            }
            val total = maxOf(0.0, subtotal - discount)

            val invoiceItems = cartItems.map {
                InvoiceItem(
                    it.menuItem.name,
                    it.menuItem.variant,
                    it.quantity,
                    it.menuItem.price,
                    it.lineTotal
                )
            }
            val itemsJson = Gson().toJson(invoiceItems)

            val editing = _editingInvoice.value
            val created: InvoiceEntity
            if (editing != null) {
                val updated = editing.copy(
                    dateTime = dateTime,
                    customerName = _customerName.value.ifBlank { "Walk-in Customer" },
                    customerPhone = _customerPhone.value,
                    itemsJson = itemsJson,
                    subtotal = subtotal,
                    discountType = dType,
                    discountValue = dValue,
                    finalAmount = total
                )
                invoiceRepo.updateInvoice(updated)
                created = updated

                // Adjust customer's totalSpent by the difference without adding another visit
                val phone = _customerPhone.value
                if (phone.length == 10) {
                    val existing = customerRepo.getCustomerByPhone(phone)
                    if (existing != null) {
                        val delta = total - editing.finalAmount
                        customerRepo.upsert(
                            existing.copy(
                                customerName = _customerName.value.ifBlank { existing.customerName },
                                totalSpent = maxOf(0.0, existing.totalSpent + delta),
                                lastVisitDate = dateTime
                            )
                        )
                    }
                }
            } else {
                val invoice = InvoiceEntity(
                    dateTime = dateTime,
                    customerName = _customerName.value.ifBlank { "Walk-in Customer" },
                    customerPhone = _customerPhone.value,
                    itemsJson = itemsJson,
                    subtotal = subtotal,
                    discountType = dType,
                    discountValue = dValue,
                    finalAmount = total
                )
                created = invoiceRepo.createInvoice(invoice)

                // Save/update customer
                val phone = _customerPhone.value
                if (phone.length == 10) {
                    val existing = customerRepo.getCustomerByPhone(phone)
                    val customer = if (existing != null) {
                        existing.copy(
                            customerName = _customerName.value.ifBlank { existing.customerName },
                            totalVisits = existing.totalVisits + 1,
                            totalSpent = existing.totalSpent + total,
                            lastVisitDate = dateTime
                        )
                    } else {
                        CustomerEntity(
                            phoneNumber = phone,
                            customerName = _customerName.value.ifBlank { "Walk-in Customer" },
                            totalVisits = 1,
                            totalSpent = total,
                            lastVisitDate = dateTime
                        )
                    }
                    customerRepo.upsert(customer)
                }
            }

            // Render invoice bitmap
            val ctx = getApplication<KhatirdariApp>()
            val bitmap = InvoiceRenderer.render(ctx, created, invoiceItems)
            _invoiceBitmap.value = bitmap

            // Save to device storage
            val filePath = saveInvoiceToDevice(ctx, bitmap, created.invoiceNumber)
            invoiceRepo.updateInvoiceMeta(created.id, created.invoiceNumber, filePath)

            _generatedInvoice.value = created.copy(savedFilePath = filePath)

            // Clear cart and checkout state
            _editingInvoice.value = null
            _cart.value = emptyMap()
            _customerName.value = ""
            _customerPhone.value = ""
            _discountType.value = "FLAT"
            _discountValue.value = 0.0
            _showCheckout.value = false
        }
    }

    fun clearGeneratedInvoice() {
        _generatedInvoice.value = null
        _invoiceBitmap.value = null
    }

    private fun saveInvoiceToDevice(
        context: Context,
        bitmap: Bitmap,
        invoiceNumber: String
    ): String {
        val fileName = "${invoiceNumber}_${System.currentTimeMillis()}.png"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    "Documents/KhatirdariCafe_Invoices"
                )
            }
            val uri = context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"), contentValues
            )
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { os ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, os)
                }
            }
            uri?.toString() ?: ""
        } else {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "KhatirdariCafe_Invoices"
            )
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            file.absolutePath
        }
    }

    fun getInvoiceFile(context: Context): File? {
        val bitmap = _invoiceBitmap.value ?: return null
        val invoice = _generatedInvoice.value ?: return null
        val cacheDir = File(context.cacheDir, "invoices")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val file = File(cacheDir, "${invoice.invoiceNumber}.png")
        if (!file.exists()) {
            FileOutputStream(file).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
        }
        return file
    }
}
