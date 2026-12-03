package com.khatirdaricafe.pos.ui.screens.pos

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.khatirdaricafe.pos.data.entity.MenuItemEntity
import com.khatirdaricafe.pos.ui.screens.checkout.CheckoutBottomSheet
import com.khatirdaricafe.pos.ui.screens.checkout.InvoicePreviewDialog
import com.khatirdaricafe.pos.ui.theme.CreamSurface
import com.khatirdaricafe.pos.ui.theme.DarkInk
import com.khatirdaricafe.pos.ui.theme.DeepEspresso
import com.khatirdaricafe.pos.ui.theme.LightGray
import com.khatirdaricafe.pos.ui.theme.MediumGray
import com.khatirdaricafe.pos.ui.theme.NonVegRed
import com.khatirdaricafe.pos.ui.theme.RoyalMaroon
import com.khatirdaricafe.pos.ui.theme.VegGreen
import com.khatirdaricafe.pos.ui.theme.WarmGold
import com.khatirdaricafe.pos.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(viewModel: PosViewModel = viewModel()) {
    val menuItems by viewModel.filteredMenuItems.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartItemCount.collectAsStateWithLifecycle()
    val cartTotal by viewModel.cartTotal.collectAsStateWithLifecycle()
    val showCheckout by viewModel.showCheckout.collectAsStateWithLifecycle()
    val generatedInvoice by viewModel.generatedInvoice.collectAsStateWithLifecycle()
    val invoiceBitmap by viewModel.invoiceBitmap.collectAsStateWithLifecycle()
    val editingInvoice by viewModel.editingInvoice.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ── Top Header ──
            Surface(color = RoyalMaroon, shadowElevation = 4.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        "Khatirdari Cafe",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = WarmGold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        "A Multi-cuisine Family Restaurant",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = CreamSurface.copy(alpha = 0.8f)
                        ),
                        fontSize = 11.sp
                    )
                }
            }

            // ── Editing Banner ──
            editingInvoice?.let { editing ->
                Surface(color = WarmGold) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Editing ${editing.invoiceNumber} \u2022 Add/remove items, then Checkout",
                            color = DeepEspresso,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "Cancel",
                            color = RoyalMaroon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clickable { viewModel.cancelEdit() }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // ── Search Bar ──
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                placeholder = { Text("Search menu items...", color = MediumGray) },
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

            // ── Category Chips ──
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.setCategory(null) },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = White,
                            containerColor = LightGray,
                            labelColor = DeepEspresso
                        )
                    )
                }
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            viewModel.setCategory(if (selectedCategory == cat) null else cat)
                        },
                        label = {
                            Text(
                                cat,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 12.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RoyalMaroon,
                            selectedLabelColor = White,
                            containerColor = LightGray,
                            labelColor = DeepEspresso
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // ── Menu Items List ──
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(menuItems, key = { it.id }) { item ->
                    MenuItemCard(
                        item = item,
                        quantity = viewModel.getQuantity(item.id),
                        onAdd = { viewModel.addToCart(item) },
                        onRemove = { viewModel.removeFromCart(item.id) }
                    )
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }

        // ── Sticky Cart Bar ──
        AnimatedVisibility(
            visible = cartCount > 0,
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.showCheckout() },
                color = DeepEspresso,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.ShoppingCart,
                        contentDescription = null,
                        tint = WarmGold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "$cartCount item${if (cartCount > 1) "s" else ""} in cart",
                            color = CreamSurface,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Text(
                            "\u20B9$cartTotal",
                            color = WarmGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                    Button(
                        onClick = { viewModel.showCheckout() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WarmGold,
                            contentColor = DeepEspresso
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Checkout", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            Icons.Default.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    // ── Checkout Bottom Sheet ──
    if (showCheckout) {
        CheckoutBottomSheet(viewModel = viewModel)
    }

    // ── Invoice Preview Dialog ──
    if (generatedInvoice != null && invoiceBitmap != null) {
        InvoicePreviewDialog(
            invoice = generatedInvoice!!,
            bitmap = invoiceBitmap!!,
            onDismiss = { viewModel.clearGeneratedInvoice() },
            getInvoiceFile = { viewModel.getInvoiceFile(context) },
            onEdit = {
                val inv = generatedInvoice!!
                viewModel.loadInvoiceForEdit(inv)
            }
        )
    }
}

@Composable
fun MenuItemCard(
    item: MenuItemEntity,
    quantity: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Veg/Non-veg indicator
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .border(
                        1.5.dp,
                        if (item.isVeg) VegGreen else NonVegRed,
                        RoundedCornerShape(3.dp)
                    )
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(if (item.isVeg) VegGreen else NonVegRed)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Item details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = DarkInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (item.variant != null) {
                    Text(item.variant, fontSize = 12.sp, color = MediumGray)
                }
                Text(
                    "\u20B9${item.price}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = RoyalMaroon
                )
            }

            // Quantity controls
            if (quantity > 0) {
                Surface(shape = RoundedCornerShape(8.dp), color = RoyalMaroon) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.Remove,
                                contentDescription = "Remove",
                                tint = White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            "$quantity",
                            color = White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = onAdd,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Add",
                                tint = White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onAdd,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalMaroon),
                    border = BorderStroke(1.dp, RoyalMaroon),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Text("ADD", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
