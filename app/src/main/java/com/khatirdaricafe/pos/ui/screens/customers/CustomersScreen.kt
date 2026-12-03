package com.khatirdaricafe.pos.ui.screens.customers

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.khatirdaricafe.pos.data.entity.CustomerEntity
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.model.InvoiceItem
import com.khatirdaricafe.pos.ui.screens.checkout.InvoicePreviewDialog
import com.khatirdaricafe.pos.ui.theme.CreamSurface
import com.khatirdaricafe.pos.ui.theme.DarkInk
import com.khatirdaricafe.pos.ui.theme.DeepEspresso
import com.khatirdaricafe.pos.ui.theme.MediumGray
import com.khatirdaricafe.pos.ui.theme.RoyalMaroon
import com.khatirdaricafe.pos.ui.theme.WarmGold
import com.khatirdaricafe.pos.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(
    viewModel: CustomersViewModel = viewModel(),
    onEditBill: (InvoiceEntity) -> Unit = {}
) {
    val customers by viewModel.filteredCustomers.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCustomer by viewModel.selectedCustomer.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val selectedInvoice by viewModel.selectedInvoice.collectAsStateWithLifecycle()
    val selectedBitmap by viewModel.selectedBitmap.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Surface(color = RoyalMaroon) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Customers",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        "${customers.size} lifetime customers \u2022 Tap to view orders",
                        fontSize = 12.sp,
                        color = CreamSurface.copy(alpha = 0.7f)
                    )
                }
                IconButton(onClick = {
                    viewModel.exportToCsv(context) { path ->
                        Toast.makeText(context, "Exported to: $path", Toast.LENGTH_LONG).show()
                    }
                }) {
                    Icon(
                        Icons.Default.FileDownload,
                        contentDescription = "Export CSV",
                        tint = WarmGold
                    )
                }
            }
        }

        // Search
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            placeholder = { Text("Search by name or phone...", color = MediumGray) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = RoyalMaroon)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalMaroon,
                unfocusedBorderColor = MediumGray.copy(alpha = 0.5f),
                focusedContainerColor = White,
                unfocusedContainerColor = White
            )
        )

        // Customer list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(customers, key = { it.phoneNumber }) { customer ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openCustomer(customer) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = RoyalMaroon.copy(alpha = 0.1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    customer.customerName.take(1).uppercase(),
                                    color = RoyalMaroon,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                customer.customerName,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = DarkInk
                            )
                            Text(
                                customer.phoneNumber,
                                fontSize = 13.sp,
                                color = MediumGray
                            )
                            if (customer.lastVisitDate.isNotBlank()) {
                                Text(
                                    "Last visit: ${customer.lastVisitDate}",
                                    fontSize = 11.sp,
                                    color = MediumGray
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = WarmGold.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    "${customer.totalVisits} visits",
                                    modifier = Modifier.padding(
                                        horizontal = 8.dp,
                                        vertical = 2.dp
                                    ),
                                    fontSize = 11.sp,
                                    color = DeepEspresso,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "\u20B9${customer.totalSpent.toInt()} spent",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RoyalMaroon
                            )
                        }
                    }
                }
            }
        }
    }

    // Customer Order History Dialog
    selectedCustomer?.let { customer ->
        CustomerOrdersDialog(
            customer = customer,
            orders = customerOrders,
            onDismiss = { viewModel.closeCustomer() },
            onOrderClick = { invoice -> viewModel.openOrderInvoice(invoice) }
        )
    }

    // Individual Bill Preview Dialog
    if (selectedInvoice != null && selectedBitmap != null) {
        InvoicePreviewDialog(
            invoice = selectedInvoice!!,
            bitmap = selectedBitmap!!,
            onDismiss = { viewModel.closeOrderInvoice() },
            getInvoiceFile = { viewModel.getInvoiceFile(context) },
            onEdit = {
                val inv = selectedInvoice!!
                viewModel.closeOrderInvoice()
                viewModel.closeCustomer()
                onEditBill(inv)
            }
        )
    }
}

@Composable
fun CustomerOrdersDialog(
    customer: CustomerEntity,
    orders: List<InvoiceEntity>,
    onDismiss: () -> Unit,
    onOrderClick: (InvoiceEntity) -> Unit
) {
    val gson = Gson()
    val listType = object : TypeToken<List<InvoiceItem>>() {}.type

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.82f),
            shape = RoundedCornerShape(16.dp),
            color = CreamSurface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = RoyalMaroon) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                customer.customerName,
                                color = WarmGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                "${customer.phoneNumber} \u2022 ${customer.totalVisits} visits \u2022 \u20B9${customer.totalSpent.toInt()} total",
                                color = CreamSurface.copy(alpha = 0.8f),
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = White)
                        }
                    }
                }

                if (orders.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No previous orders found", color = MediumGray)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(orders, key = { it.id }) { order ->
                            val itemsSummary = try {
                                val parsed: List<InvoiceItem> =
                                    gson.fromJson(order.itemsJson, listType) ?: emptyList()
                                parsed.joinToString(", ") {
                                    val label = if (it.variant != null) "${it.name} (${it.variant})" else it.name
                                    "${it.quantity}x $label"
                                }
                            } catch (_: Exception) {
                                ""
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOrderClick(order) },
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            order.invoiceNumber,
                                            fontWeight = FontWeight.Bold,
                                            color = RoyalMaroon,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            "\u20B9${order.finalAmount.toInt()}",
                                            fontWeight = FontWeight.Bold,
                                            color = DeepEspresso,
                                            fontSize = 16.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        order.dateTime,
                                        fontSize = 11.sp,
                                        color = MediumGray
                                    )
                                    if (itemsSummary.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            itemsSummary,
                                            fontSize = 12.sp,
                                            color = DarkInk,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
