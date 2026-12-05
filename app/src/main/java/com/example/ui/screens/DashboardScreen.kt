package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ComboTemplate
import com.example.data.model.DefaultSeedData
import com.example.data.model.Order
import com.example.data.model.Product
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.Blue100
import com.example.ui.theme.Blue50
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.Crimson100
import com.example.ui.theme.Crimson50
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.OrderSubTab
import com.example.ui.viewmodel.PosUiState
import com.example.ui.viewmodel.TopMetric
import com.example.util.Formatters

@Composable
fun DashboardScreen(
    uiState: PosUiState,
    onApplyCombo: (String) -> Unit,
    onOpenDebtModal: (String) -> Unit,
    onOpenQuickImport: (Product) -> Unit,
    onSelectTopMetric: (TopMetric) -> Unit,
    onNavigateTab: (MainTab, OrderSubTab?) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. 4 KPI Cards (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "DOANH THU HÔM NAY",
                        value = Formatters.formatVnd(uiState.todayRevenue),
                        subtitle = "Lãi gộp: ${Formatters.formatVnd(uiState.todayProfit)}",
                        subtitleColor = Emerald600,
                        icon = Icons.Filled.Paid,
                        iconBg = Blue50,
                        iconTint = Cobalt600,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = "CÔNG NỢ CẦN THU",
                        value = Formatters.formatVnd(uiState.totalDebtAmount),
                        valueColor = Crimson600,
                        subtitle = "${uiState.debtOrders.size} phiếu đang nợ",
                        subtitleColor = Slate500,
                        icon = Icons.Filled.NotificationsActive,
                        iconBg = Crimson50,
                        iconTint = Crimson600,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(MainTab.ORDERS, OrderSubTab.DEBT) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "GIÁ TRỊ TỒN KHO",
                        value = Formatters.formatVnd(uiState.inventoryValue),
                        subtitle = "${uiState.products.size} mã (${uiState.inventoryTotalUnits} cái)",
                        subtitleColor = Slate500,
                        icon = Icons.Filled.Inventory2,
                        iconBg = Color(0xFFEEF2FF),
                        iconTint = Indigo600,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(MainTab.INVENTORY, null) }
                    )
                    KpiCard(
                        title = "TỔNG SỐ ĐƠN HÀNG",
                        value = uiState.orders.size.toString(),
                        subtitle = "Hôm nay: ${uiState.todayOrderCount} đơn",
                        subtitleColor = Cobalt600,
                        icon = Icons.Filled.ReceiptLong,
                        iconBg = Emerald50,
                        iconTint = Emerald600,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onNavigateTab(MainTab.ORDERS, OrderSubTab.ALL) }
                    )
                }
            }
        }

        // 2. Smart Combo Suggestions Hero Card
        item {
            ComboSuggestionsSection(
                products = uiState.products,
                combos = DefaultSeedData.comboTemplates,
                onApplyCombo = onApplyCombo
            )
        }

        // 3. Debt Reminders Section
        item {
            DebtRemindersCard(
                debtOrders = uiState.debtOrders,
                onOpenDebtModal = onOpenDebtModal,
                onViewAll = { onNavigateTab(MainTab.ORDERS, OrderSubTab.DEBT) }
            )
        }

        // 4. Top Products Analytics
        item {
            TopProductsCard(
                uiState = uiState,
                onSelectMetric = onSelectTopMetric
            )
        }

        // 5. Low Stock Warning
        item {
            LowStockWarningCard(
                lowStockProducts = uiState.lowStockProducts,
                onQuickImport = onOpenQuickImport,
                onManageInventory = { onNavigateTab(MainTab.INVENTORY, null) }
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    subtitleColor: Color,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = valueColor,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = subtitleColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ComboSuggestionsSection(
    products: List<Product>,
    combos: List<ComboTemplate>,
    onApplyCombo: (String) -> Unit
) {
    val productMap = products.associateBy { it.id }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Indigo600, Cobalt600, Color(0xFF0891B2))
                )
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Amber400,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "GỢI Ý BÁN COMBO TĂNG DOANH THU",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Bán kèm trọn bộ — Chốt đơn nhanh & tăng lãi mỗi đơn",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                combos.forEach { combo ->
                    val comboItems = combo.productIds.mapNotNull { productMap[it] }
                    val originalSum = comboItems.sumOf { it.price }
                    val comboPrice = (originalSum - combo.discount).coerceAtLeast(0L)
                    val outOfStock = comboItems.any { it.stock <= 0 } || comboItems.isEmpty()

                    Box(
                        modifier = Modifier
                            .width(260.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Amber400)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = combo.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate900,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = Formatters.formatVnd(originalSum),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Blue100,
                                    textDecoration = TextDecoration.LineThrough
                                )
                            }

                            Text(
                                text = combo.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = combo.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Blue100,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Giá trọn gói",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Blue100
                                    )
                                    Text(
                                        text = Formatters.formatVnd(comboPrice),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color(0xFFFCD34D),
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Button(
                                    onClick = { onApplyCombo(combo.id) },
                                    enabled = !outOfStock,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Cobalt700
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("apply_combo_${combo.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (outOfStock) "Hết hàng" else "Áp dụng bán",
                                        style = MaterialTheme.typography.labelMedium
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

@Composable
private fun DebtRemindersCard(
    debtOrders: List<Order>,
    onOpenDebtModal: (String) -> Unit,
    onViewAll: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nhắc thu hồi công nợ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ưu tiên khách nợ lâu ngày — Gửi tin nhắc 1 chạm",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
                TextButton(onClick = onViewAll) {
                    Text("Xem tất cả →", fontWeight = FontWeight.Bold)
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (debtOrders.isEmpty()) {
                    Text(
                        text = "Tuyệt vời! Không có khách hàng nào đang nợ.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    debtOrders.take(4).forEach { order ->
                        val days = ((System.currentTimeMillis() - order.createdAtMillis) / 86_400_000L).coerceAtLeast(0L)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Crimson50)
                                .border(1.dp, Crimson100, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = order.customerName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Slate900,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (days >= 3) Crimson600 else Amber100)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (days == 0L) "Hôm nay" else "Nợ $days ngày",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (days >= 3) Color.White else Color(0xFF92400E)
                                        )
                                    }
                                }
                                Text(
                                    text = "${order.customerPhone.ifBlank { "Chưa có SĐT" }} • ${order.id}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate700
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = Formatters.formatVnd(order.debt),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Crimson600,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = { onOpenDebtModal(order.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Nhắc & Thu nợ", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopProductsCard(
    uiState: PosUiState,
    onSelectMetric: (TopMetric) -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = Amber600,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Phân tích Top sản phẩm bán tốt",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        TopMetric.QTY to "Số lượng",
                        TopMetric.REVENUE to "Doanh thu",
                        TopMetric.PROFIT to "Lợi nhuận"
                    ).forEach { (metric, label) ->
                        val selected = uiState.session.topMetric == metric
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectMetric(metric) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Cobalt600 else Slate500
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val topList = uiState.topProducts
                if (topList.isEmpty()) {
                    Text(
                        text = "Chưa có dữ liệu bán hàng để phân tích.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                } else {
                    val maxVal = topList.maxOf {
                        when (uiState.session.topMetric) {
                            TopMetric.QTY -> it.qty.toLong()
                            TopMetric.REVENUE -> it.revenue
                            TopMetric.PROFIT -> it.profit
                        }
                    }.coerceAtLeast(1L)

                    topList.forEachIndexed { idx, item ->
                        val value = when (uiState.session.topMetric) {
                            TopMetric.QTY -> item.qty.toLong()
                            TopMetric.REVENUE -> item.revenue
                            TopMetric.PROFIT -> item.profit
                        }
                        val valueText = if (uiState.session.topMetric == TopMetric.QTY) {
                            "${item.qty} cái"
                        } else {
                            Formatters.formatVnd(value)
                        }
                        val ratio = (value.toFloat() / maxVal.toFloat()).coerceIn(0.05f, 1f)

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(if (idx == 0) Amber400 else MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (idx == 0) Slate900 else Slate700
                                        )
                                    }
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = valueText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Cobalt600
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = Cobalt600,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LowStockWarningCard(
    lowStockProducts: List<Product>,
    onQuickImport: (Product) -> Unit,
    onManageInventory: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Amber100)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Amber50)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = Amber600
                    )
                    Column {
                        Text(
                            text = "Cảnh báo sắp hết hàng (≤ 5 cái)",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color(0xFF78350F),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Chủ động nhập hàng kịp thời",
                            style = MaterialTheme.typography.bodySmall,
                            color = Amber600
                        )
                    }
                }
                Button(
                    onClick = onManageInventory,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Amber600),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Quản lý kho", style = MaterialTheme.typography.labelSmall)
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (lowStockProducts.isEmpty()) {
                    Text(
                        text = "Tất cả mặt hàng đều đang có tồn kho an toàn (> 5 cái).",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                } else {
                    lowStockProducts.forEach { prod ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Amber50.copy(alpha = 0.6f))
                                .border(1.dp, Amber100, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prod.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate700
                                )
                                Text(
                                    text = prod.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Slate900,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Còn ${prod.stock}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (prod.stock == 0) Crimson600 else Amber600,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Button(
                                    onClick = { onQuickImport(prod) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Text("Nhập", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
