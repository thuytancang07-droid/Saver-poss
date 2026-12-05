package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.StockLog
import com.example.data.model.StockLogTypes
import com.example.ui.theme.Amber100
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
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.viewmodel.InventorySubTab
import com.example.ui.viewmodel.PosUiState
import com.example.ui.viewmodel.PosViewModel
import com.example.util.Formatters

@Composable
fun InventoryScreen(
    uiState: PosUiState,
    viewModel: PosViewModel,
    onOpenProductEditor: (Product?) -> Unit,
    onOpenQuickImport: (Product) -> Unit,
    modifier: Modifier = Modifier
) {
    val session = uiState.session

    Column(modifier = modifier.fillMaxSize()) {
        // Sub-tab Bar + Add Product Button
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
                    listOf(
                        Triple(InventorySubTab.CATALOG, "Danh mục", Icons.Filled.Inventory2),
                        Triple(InventorySubTab.AUDIT, "Kiểm kho", Icons.Filled.FactCheck),
                        Triple(InventorySubTab.LOGS, "Nhật ký", Icons.Filled.History)
                    ).forEach { (tab, label, icon) ->
                        val selected = session.inventorySubTab == tab
                        Surface(
                            shape = RoundedCornerShape(9.dp),
                            color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
                            shadowElevation = if (selected) 1.dp else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.setInventorySubTab(tab) }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) Cobalt600 else Slate500,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Cobalt600 else Slate500,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { onOpenProductEditor(null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("add_product_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Thêm sản phẩm mới", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        when (session.inventorySubTab) {
            InventorySubTab.CATALOG -> InventoryCatalogView(
                uiState = uiState,
                viewModel = viewModel,
                onOpenProductEditor = onOpenProductEditor,
                onOpenQuickImport = onOpenQuickImport
            )
            InventorySubTab.AUDIT -> InventoryAuditView(
                uiState = uiState,
                viewModel = viewModel
            )
            InventorySubTab.LOGS -> InventoryLogsView(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun InventoryCatalogView(
    uiState: PosUiState,
    viewModel: PosViewModel,
    onOpenProductEditor: (Product?) -> Unit,
    onOpenQuickImport: (Product) -> Unit
) {
    val session = uiState.session
    val kw = Formatters.normalizeVn(session.invSearchQuery)
    val filtered = uiState.products.filter { prod ->
        val matchCat = session.invSelectedCategory == "ALL" || prod.category == session.invSelectedCategory
        val matchKw = kw.isBlank() ||
            Formatters.normalizeVn(prod.name).contains(kw) ||
            Formatters.normalizeVn(prod.sku).contains(kw)
        matchCat && matchKw
    }

    val groups: Map<String, List<Product>> = if (session.invGroupByCategory) {
        filtered.groupBy { it.category.ifBlank { "Khác" } }
    } else {
        mapOf("Danh sách sản phẩm" to filtered)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = session.invSearchQuery,
                        onValueChange = viewModel::setInvSearchQuery,
                        placeholder = { Text("Tìm kiếm tên linh kiện, mã SKU...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gom nhóm theo từng loại",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Slate700
                        )
                        Switch(
                            checked = session.invGroupByCategory,
                            onCheckedChange = viewModel::setInvGroupByCategory,
                            colors = SwitchDefaults.colors(checkedTrackColor = Cobalt600)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = session.invSelectedCategory == "ALL",
                            onClick = { viewModel.setInvCategory("ALL") },
                            label = { Text("Tất cả (${uiState.products.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cobalt600,
                                selectedLabelColor = Color.White
                            )
                        )
                        uiState.categories.forEach { cat ->
                            val items = uiState.products.filter { it.category == cat }
                            val totalUnits = items.sumOf { it.stock }
                            FilterChip(
                                selected = session.invSelectedCategory == cat,
                                onClick = { viewModel.setInvCategory(cat) },
                                label = { Text("$cat (${items.size} mã • $totalUnits cái)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Cobalt600,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Không có sản phẩm nào phù hợp.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        } else {
            groups.forEach { (groupTitle, items) ->
                val groupStock = items.sumOf { it.stock }
                val groupValue = items.sumOf { it.stock * it.cost }

                item(key = "inv_group_$groupTitle") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (session.invGroupByCategory) "Nhóm: $groupTitle" else groupTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Blue100)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${items.size} mã",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Cobalt700
                                        )
                                    }
                                }
                                Text(
                                    text = "Tổng tồn nhóm: $groupStock • Vốn tồn: ${Formatters.formatVnd(groupValue)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Indigo600,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            items.forEachIndexed { idx, prod ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = prod.sku,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Slate400
                                            )
                                            Text(
                                                text = prod.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        prod.stock == 0 -> Crimson100
                                                        prod.stock <= 5 -> Amber100
                                                        else -> Emerald50
                                                    }
                                                )
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "Tồn: ${prod.stock}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = when {
                                                    prod.stock == 0 -> Crimson600
                                                    prod.stock <= 5 -> Amber600
                                                    else -> Emerald600
                                                },
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Vốn: ${Formatters.formatVnd(prod.cost)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Slate500
                                            )
                                            Text(
                                                text = "Bán: ${Formatters.formatVnd(prod.price)}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Cobalt600,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(
                                                onClick = { onOpenQuickImport(prod) },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Text("+Nhập", style = MaterialTheme.typography.labelSmall)
                                            }
                                            OutlinedButton(
                                                onClick = { onOpenProductEditor(prod) },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Icon(Icons.Filled.Edit, contentDescription = "Sửa", modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text("Sửa", style = MaterialTheme.typography.labelSmall)
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.deleteProduct(prod) },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Crimson600),
                                                border = BorderStroke(1.dp, Crimson100),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                modifier = Modifier.height(36.dp)
                                            ) {
                                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Xóa", modifier = Modifier.size(15.dp))
                                            }
                                        }
                                    }
                                }
                                if (idx < items.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
private fun InventoryAuditView(
    uiState: PosUiState,
    viewModel: PosViewModel
) {
    val session = uiState.session
    val filtered = uiState.products.filter {
        session.auditCategoryFilter == "ALL" || it.category == session.auditCategoryFilter
    }
    var staffName by remember { mutableStateOf("Chủ shop Tuấn Thiện") }
    var reason by remember { mutableStateOf("") }
    val actualInputs = remember(uiState.products) {
        mutableStateMapOf<String, String>().apply {
            uiState.products.forEach { put(it.id, it.stock.toString()) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Đối chiếu Tồn thực tế & Tồn sổ sách",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Nhập số lượng đếm thực tế tại quầy. Hệ thống tự tính chênh lệch thất thoát/dư và lưu vết kiểm kho.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = session.auditCategoryFilter == "ALL",
                            onClick = { viewModel.setAuditCategoryFilter("ALL") },
                            label = { Text("Tất cả") }
                        )
                        uiState.categories.forEach { cat ->
                            FilterChip(
                                selected = session.auditCategoryFilter == cat,
                                onClick = { viewModel.setAuditCategoryFilter(cat) },
                                label = { Text(cat) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = staffName,
                        onValueChange = { staffName = it },
                        label = { Text("Người kiểm kho") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Lý do điều chỉnh (bắt buộc nếu có lệch kho)") },
                        placeholder = { Text("VD: Kiểm kê cuối tuần, hỏng do test màn...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val counts = filtered.associate { prod ->
                                val v = actualInputs[prod.id]?.toIntOrNull() ?: prod.stock
                                prod.id to v
                            }
                            viewModel.saveStockAudit(counts, staffName, reason) {
                                reason = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chốt phiếu kiểm kho", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { prod ->
            val actualStr = actualInputs[prod.id] ?: prod.stock.toString()
            val actualInt = actualStr.toIntOrNull() ?: 0
            val diff = actualInt - prod.stock
            val diffValue = diff * prod.cost

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = 1.dp,
                    color = when {
                        diff < 0 -> Crimson100
                        diff > 0 -> Emerald100
                        else -> MaterialTheme.colorScheme.outline
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prod.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Cobalt600
                        )
                        Text(
                            text = prod.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Sổ sách: ${prod.stock}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate500
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(horizontalAlignment = Alignment.End) {
                        OutlinedTextField(
                            value = actualStr,
                            onValueChange = { v ->
                                if (v.isEmpty() || v.all { it.isDigit() }) {
                                    actualInputs[prod.id] = v
                                }
                            },
                            label = { Text("Thực tế") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.width(96.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (diff != 0) {
                            Text(
                                text = if (diff < 0) "$diff (Hụt) • ${Formatters.formatVnd(diffValue)}" else "+$diff (Dư) • +${Formatters.formatVnd(diffValue)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (diff < 0) Crimson600 else Emerald600,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "Khớp 0",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InventoryLogsView(
    uiState: PosUiState,
    viewModel: PosViewModel
) {
    val session = uiState.session
    val filtered = uiState.stockLogs.filter {
        session.logTypeFilter == "ALL" || it.type == session.logTypeFilter
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Nhật ký xuất - nhập - kiểm kho",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Mọi biến động số lượng tồn kho đều được ghi vết thời gian thực để chống thất thoát.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "ALL" to "Tất cả",
                            StockLogTypes.IMPORT to "Nhập hàng (+)",
                            StockLogTypes.SALE to "Xuất bán (-)",
                            StockLogTypes.AUDIT to "Kiểm kho",
                            StockLogTypes.INIT to "Hệ thống"
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = session.logTypeFilter == key,
                                onClick = { viewModel.setLogTypeFilter(key) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { log ->
            StockLogRowCard(log = log)
        }
    }
}

@Composable
private fun StockLogRowCard(log: StockLog) {
    val (badgeLabel, badgeBg, badgeFg) = when (log.type) {
        StockLogTypes.IMPORT -> Triple("Nhập kho", Emerald100, Emerald600)
        StockLogTypes.SALE -> Triple("Xuất bán", Blue100, Cobalt700)
        StockLogTypes.AUDIT -> Triple("Kiểm kho", Amber100, Amber600)
        else -> Triple("Hệ thống", Blue50, Slate700)
    }
    val changeText = if (log.change > 0) "+${log.change}" else "${log.change}"
    val changeColor = when {
        log.change > 0 -> Emerald600
        log.change < 0 -> Crimson600
        else -> Slate500
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(badgeLabel, style = MaterialTheme.typography.labelSmall, color = badgeFg)
                }
                Text(
                    text = Formatters.formatDateTime(log.timeMillis),
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.productName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = changeText,
                    style = MaterialTheme.typography.titleMedium,
                    color = changeColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${log.before} → ${log.after}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Slate700
                )
            }
        }
    }
}
