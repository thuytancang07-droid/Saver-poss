package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Order
import com.example.ui.theme.Blue50
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Crimson100
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.viewmodel.OrderSubTab
import com.example.ui.viewmodel.PosUiState
import com.example.ui.viewmodel.PosViewModel
import com.example.util.Formatters

@Composable
fun OrdersScreen(
    uiState: PosUiState,
    viewModel: PosViewModel,
    modifier: Modifier = Modifier
) {
    val session = uiState.session
    val kw = Formatters.normalizeVn(session.orderSearchQuery)
    val filtered = uiState.orders.filter { order ->
        val matchTab = session.orderSubTab == OrderSubTab.ALL || order.debt > 0L
        val matchKw = kw.isBlank() ||
            Formatters.normalizeVn(order.id).contains(kw) ||
            Formatters.normalizeVn(order.customerName).contains(kw) ||
            Formatters.normalizeVn(order.customerPhone).contains(kw)
        matchTab && matchKw
    }

    Column(modifier = modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val isAll = session.orderSubTab == OrderSubTab.ALL
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (isAll) MaterialTheme.colorScheme.surface else Color.Transparent,
                        shadowElevation = if (isAll) 1.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setOrderSubTab(OrderSubTab.ALL) }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = if (isAll) Cobalt600 else Slate500,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tất cả đơn hàng",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isAll) Cobalt600 else Slate500
                            )
                        }
                    }

                    val isDebt = session.orderSubTab == OrderSubTab.DEBT
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (isDebt) MaterialTheme.colorScheme.surface else Color.Transparent,
                        shadowElevation = if (isDebt) 1.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setOrderSubTab(OrderSubTab.DEBT) }
                            .testTag("orders_debt_subtab")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = if (isDebt) Crimson600 else Slate500,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Sổ Công nợ",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isDebt) Crimson600 else Slate500
                            )
                            if (uiState.debtOrders.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Crimson500)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${uiState.debtOrders.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = session.orderSearchQuery,
                    onValueChange = viewModel::setOrderSearchQuery,
                    placeholder = { Text("Tìm mã đơn, tên khách, SĐT...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Không có đơn hàng nào trong mục này.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate500,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp)
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { order ->
                    OrderCard(
                        order = order,
                        onEditDebt = { viewModel.openEditDebtOrder(order.id) },
                        onOpenDebtModal = { viewModel.openDebtModal(order.id) },
                        onOpenInvoice = { viewModel.openInvoiceModal(order.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    order: Order,
    onEditDebt: () -> Unit,
    onOpenDebtModal: () -> Unit,
    onOpenInvoice: () -> Unit
) {
    val hasDebt = order.debt > 0L

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (hasDebt) Crimson100 else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Blue50)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = order.id,
                        style = MaterialTheme.typography.labelMedium,
                        color = Cobalt600,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (hasDebt) Crimson100 else Emerald100)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (hasDebt) "Còn nợ: ${Formatters.formatVnd(order.debt)}" else "Đã thanh toán đủ",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasDebt) Crimson600 else Emerald600,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column {
                Text(
                    text = order.customerName + if (order.customerPhone.isNotBlank()) " • ${order.customerPhone}" else "",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = Formatters.formatDateTime(order.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.qty} × ${item.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate700,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Formatters.formatVnd(item.price * item.qty),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Tổng hóa đơn", style = MaterialTheme.typography.labelSmall, color = Slate400)
                    Text(
                        text = Formatters.formatVnd(order.total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (hasDebt) {
                        Button(
                            onClick = onEditDebt,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Sửa đơn", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = onOpenDebtModal,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text("Thu nợ", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Button(
                        onClick = onOpenInvoice,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hóa đơn", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}
