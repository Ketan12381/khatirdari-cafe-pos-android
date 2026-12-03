package com.khatirdaricafe.pos.ui.screens.history

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.khatirdaricafe.pos.ui.screens.checkout.InvoicePreviewDialog
import com.khatirdaricafe.pos.ui.theme.CreamSurface
import com.khatirdaricafe.pos.ui.theme.DarkInk
import com.khatirdaricafe.pos.ui.theme.DeepEspresso
import com.khatirdaricafe.pos.ui.theme.MediumGray
import com.khatirdaricafe.pos.ui.theme.RoyalMaroon
import com.khatirdaricafe.pos.ui.theme.SuccessGreen
import com.khatirdaricafe.pos.ui.theme.WarmGold
import com.khatirdaricafe.pos.ui.theme.White
import com.khatirdaricafe.pos.util.BackupPrefs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvoiceHistoryScreen(
    viewModel: InvoiceHistoryViewModel = viewModel(),
    onEditBill: (com.khatirdaricafe.pos.data.entity.InvoiceEntity) -> Unit = {}
) {
    val invoices by viewModel.filteredInvoices.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedInvoice by viewModel.selectedInvoice.collectAsStateWithLifecycle()
    val selectedBitmap by viewModel.selectedBitmap.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showBackupDialog by remember { mutableStateOf(false) }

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
                        "Past Bills",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        "${invoices.size} invoices \u2022 Tap any bill to view",
                        fontSize = 12.sp,
                        color = CreamSurface.copy(alpha = 0.7f)
                    )
                }
                IconButton(onClick = { showBackupDialog = true }) {
                    Icon(
                        Icons.Default.CloudUpload,
                        contentDescription = "Drive & Email Backup",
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
            placeholder = { Text("Search invoices...", color = MediumGray) },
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

        // Invoice list
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(invoices, key = { it.id }) { invoice ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openInvoice(invoice) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = RoyalMaroon
                            ) {
                                Text(
                                    invoice.invoiceNumber,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 4.dp
                                    ),
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Text(
                                "\u20B9${invoice.finalAmount.toInt()}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = RoyalMaroon
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    invoice.customerName,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = DarkInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (invoice.customerPhone.isNotBlank()) {
                                    Text(
                                        invoice.customerPhone,
                                        fontSize = 12.sp,
                                        color = MediumGray
                                    )
                                }
                            }
                            Text(
                                invoice.dateTime,
                                fontSize = 11.sp,
                                color = MediumGray
                            )
                        }
                        if (invoice.discountValue > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Discount: ${
                                    if (invoice.discountType == "PERCENT")
                                        "${invoice.discountValue.toInt()}%"
                                    else
                                        "\u20B9${invoice.discountValue.toInt()}"
                                }",
                                fontSize = 11.sp,
                                color = SuccessGreen
                            )
                        }
                    }
                }
            }
        }
    }

    if (selectedInvoice != null && selectedBitmap != null) {
        InvoicePreviewDialog(
            invoice = selectedInvoice!!,
            bitmap = selectedBitmap!!,
            onDismiss = { viewModel.closeInvoice() },
            getInvoiceFile = { viewModel.getInvoiceFile(context) },
            onEdit = {
                val inv = selectedInvoice!!
                viewModel.closeInvoice()
                onEditBill(inv)
            }
        )
    }

    if (showBackupDialog) {
        DriveBackupDialog(
            onDismiss = { showBackupDialog = false },
            onUploadDrive = {
                viewModel.uploadTodaysBillsToDrive(context) {
                    Toast.makeText(context, "No bills generated today yet", Toast.LENGTH_SHORT).show()
                }
            },
            onSendEmail = { email ->
                viewModel.emailTodaysBills(context, email) {
                    Toast.makeText(context, "No bills generated today yet", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

@Composable
fun DriveBackupDialog(
    onDismiss: () -> Unit,
    onUploadDrive: () -> Unit,
    onSendEmail: (String) -> Unit
) {
    val context = LocalContext.current
    var email by remember { mutableStateOf(BackupPrefs.getEmail(context)) }
    var autoBackup by remember { mutableStateOf(BackupPrefs.isAutoBackupEnabled(context)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CreamSurface,
        title = {
            Text(
                "Drive & Daily Bill Backup",
                fontWeight = FontWeight.Bold,
                color = RoyalMaroon
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        BackupPrefs.setEmail(context, it)
                    },
                    label = { Text("Google / Backup Email") },
                    placeholder = { Text("yourmail@gmail.com") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalMaroon,
                        focusedLabelColor = RoyalMaroon
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Daily Auto-Backup (11:00 PM)",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = DarkInk
                        )
                        Text(
                            "Prepares all daily bills & notifies you to upload",
                            fontSize = 11.sp,
                            color = MediumGray
                        )
                    }
                    Switch(
                        checked = autoBackup,
                        onCheckedChange = {
                            autoBackup = it
                            BackupPrefs.setAutoBackupEnabled(context, it)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WarmGold,
                            checkedTrackColor = RoyalMaroon
                        )
                    )
                }

                Button(
                    onClick = onUploadDrive,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalMaroon,
                        contentColor = White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upload Today's Bills to Drive", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { onSendEmail(email) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = DeepEspresso)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Email Today's Bills", color = DeepEspresso, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = RoyalMaroon, fontWeight = FontWeight.Bold)
            }
        }
    )
}
