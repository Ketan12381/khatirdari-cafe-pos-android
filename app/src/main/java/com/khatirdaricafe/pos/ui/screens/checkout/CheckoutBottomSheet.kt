package com.khatirdaricafe.pos.ui.screens.checkout

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.ui.screens.pos.PosViewModel
import com.khatirdaricafe.pos.ui.theme.CreamSurface
import com.khatirdaricafe.pos.ui.theme.DeepEspresso
import com.khatirdaricafe.pos.ui.theme.MediumGray
import com.khatirdaricafe.pos.ui.theme.RoyalMaroon
import com.khatirdaricafe.pos.ui.theme.SuccessGreen
import com.khatirdaricafe.pos.ui.theme.WarmGold
import com.khatirdaricafe.pos.ui.theme.White
import com.khatirdaricafe.pos.util.PrintHelper
import com.khatirdaricafe.pos.util.ShareHelper
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutBottomSheet(viewModel: PosViewModel) {
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val customerName by viewModel.customerName.collectAsStateWithLifecycle()
    val customerPhone by viewModel.customerPhone.collectAsStateWithLifecycle()
    val discountType by viewModel.discountType.collectAsStateWithLifecycle()
    val discountValue by viewModel.discountValue.collectAsStateWithLifecycle()
    val cartTotal by viewModel.cartTotal.collectAsStateWithLifecycle()
    val finalAmount by viewModel.finalAmount.collectAsStateWithLifecycle()
    val suggestions by viewModel.customerSuggestions.collectAsStateWithLifecycle()
    val editingInvoice by viewModel.editingInvoice.collectAsStateWithLifecycle()

    var discountText by remember {
        mutableStateOf(if (discountValue > 0) discountValue.toInt().toString() else "")
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { viewModel.hideCheckout() },
        sheetState = sheetState,
        containerColor = CreamSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Checkout",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = RoyalMaroon,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // ── Customer Details ──
            item {
                Text(
                    "Customer Details",
                    fontWeight = FontWeight.SemiBold,
                    color = DeepEspresso
                )
            }
            item {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { viewModel.setCustomerName(it) },
                    label = { Text("Customer Name") },
                    leadingIcon = {
                        Icon(Icons.Default.Person, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalMaroon,
                        focusedLabelColor = RoyalMaroon
                    )
                )
            }
            item {
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { viewModel.setCustomerPhone(it) },
                    label = { Text("Phone Number (10 digits)") },
                    leadingIcon = {
                        Icon(Icons.Default.Phone, contentDescription = null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalMaroon,
                        focusedLabelColor = RoyalMaroon
                    )
                )
            }

            // ── Auto-complete suggestions ──
            if (suggestions.isNotEmpty()) {
                items(suggestions) { customer ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectCustomerSuggestion(customer) },
                        color = White,
                        shape = RoundedCornerShape(8.dp),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = null,
                                tint = MediumGray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    customer.customerName,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                                Text(
                                    customer.phoneNumber,
                                    fontSize = 12.sp,
                                    color = MediumGray
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                "${customer.totalVisits} visits",
                                fontSize = 11.sp,
                                color = WarmGold
                            )
                        }
                    }
                }
            }

            // ── Order Summary ──
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Order Summary",
                    fontWeight = FontWeight.SemiBold,
                    color = DeepEspresso
                )
            }
            items(cart.values.toList()) { cartItem ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            cartItem.menuItem.displayName,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        "x${cartItem.quantity}",
                        fontSize = 13.sp,
                        color = MediumGray,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Text(
                        "\u20B9${cartItem.lineTotal}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // ── Subtotal ──
            item {
                HorizontalDivider(color = MediumGray.copy(alpha = 0.3f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Subtotal", fontWeight = FontWeight.Medium)
                    Text("\u20B9$cartTotal", fontWeight = FontWeight.SemiBold)
                }
            }

            // ── Discount ──
            item {
                Text(
                    "Discount",
                    fontWeight = FontWeight.SemiBold,
                    color = DeepEspresso
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                        SegmentedButton(
                            selected = discountType == "FLAT",
                            onClick = { viewModel.setDiscountType("FLAT") },
                            shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = RoyalMaroon,
                                activeContentColor = White
                            )
                        ) { Text("\u20B9 Flat") }
                        SegmentedButton(
                            selected = discountType == "PERCENT",
                            onClick = { viewModel.setDiscountType("PERCENT") },
                            shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = RoyalMaroon,
                                activeContentColor = White
                            )
                        ) { Text("% Percent") }
                    }
                    OutlinedTextField(
                        value = discountText,
                        onValueChange = {
                            discountText = it
                            viewModel.setDiscountValue(it.toDoubleOrNull() ?: 0.0)
                        },
                        modifier = Modifier.width(100.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("0") },
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RoyalMaroon
                        )
                    )
                }
            }

            // ── Final Amount ──
            item {
                HorizontalDivider(color = WarmGold, thickness = 2.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "TOTAL",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepEspresso
                        )
                    )
                    Text(
                        "\u20B9${finalAmount.toInt()}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = RoyalMaroon
                        )
                    )
                }
            }

            // ── Generate Invoice Button ──
            item {
                Button(
                    onClick = { viewModel.generateInvoice() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalMaroon,
                        contentColor = White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (editingInvoice != null) "Update & Regenerate ${editingInvoice!!.invoiceNumber}"
                        else "Generate Invoice",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun InvoicePreviewDialog(
    invoice: InvoiceEntity,
    bitmap: Bitmap,
    onDismiss: () -> Unit,
    getInvoiceFile: () -> File?,
    onEdit: (() -> Unit)? = null
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            shape = RoundedCornerShape(16.dp),
            color = White
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(color = RoyalMaroon) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Invoice ${invoice.invoiceNumber}",
                            color = WarmGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (onEdit != null) {
                            IconButton(onClick = onEdit) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit Bill",
                                    tint = WarmGold
                                )
                            }
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = White
                            )
                        }
                    }
                }

                // Invoice preview
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Invoice",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.FillWidth
                    )
                }

                // Action buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            getInvoiceFile()?.let { file ->
                                PrintHelper.print(context, file, invoice.invoiceNumber)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepEspresso,
                            contentColor = White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Print,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Print", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            getInvoiceFile()?.let { file ->
                                ShareHelper.shareOnWhatsApp(
                                    context, file, invoice.customerPhone
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessGreen,
                            contentColor = White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("WhatsApp", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            getInvoiceFile()?.let { file ->
                                ShareHelper.uploadToDrive(context, listOf(file))
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalMaroon,
                            contentColor = WarmGold
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Drive", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
