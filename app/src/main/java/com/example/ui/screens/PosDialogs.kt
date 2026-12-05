package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.Product
import com.example.data.model.StoreInfo
import com.example.ui.theme.Blue100
import com.example.ui.theme.Blue50
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Crimson100
import com.example.ui.theme.Crimson50
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.util.Formatters

@Composable
fun ProductEditorDialog(
    initialProduct: Product?,
    existingCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (id: String?, name: String, category: String, sku: String, cost: Long, price: Long, stock: Int) -> Unit
) {
    var name by remember { mutableStateOf(initialProduct?.name ?: "") }
    var category by remember { mutableStateOf(initialProduct?.category ?: "Màn hình") }
    var sku by remember { mutableStateOf(initialProduct?.sku ?: "") }
    var costText by remember { mutableStateOf(initialProduct?.cost?.toString() ?: "") }
    var priceText by remember { mutableStateOf(initialProduct?.price?.toString() ?: "") }
    var stockText by remember { mutableStateOf(initialProduct?.stock?.toString() ?: "10") }

    val suggestedCats = (listOf("Màn hình", "Pin", "Phụ kiện", "Ốp lưng", "Kính", "Linh kiện sửa chữa") + existingCategories).distinct()

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate900)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (initialProduct == null) "Thêm sản phẩm mới" else "Sửa thông tin sản phẩm",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Tên linh kiện / sản phẩm *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Danh mục cùng loại *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestedCats.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = sku,
                        onValueChange = { sku = it.uppercase() },
                        label = { Text("Mã SKU") },
                        placeholder = { Text("VD: MH-IP13") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = costText,
                            onValueChange = { costText = it.filter(Char::isDigit) },
                            label = { Text("Giá vốn (đ) *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it.filter(Char::isDigit) },
                            label = { Text("Giá bán (đ) *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = stockText,
                        onValueChange = { stockText = it.filter(Char::isDigit) },
                        label = { Text("Số lượng tồn kho *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "* Mọi thay đổi số lượng tồn kho sẽ tự động ghi vào Nhật ký chống thất thoát.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Hủy") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (name.isNotBlank()) {
                                    onSave(
                                        initialProduct?.id,
                                        name,
                                        category,
                                        sku,
                                        costText.toLongOrNull() ?: 0L,
                                        priceText.toLongOrNull() ?: 0L,
                                        stockText.toIntOrNull() ?: 0
                                    )
                                    onDismiss()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Cobalt600)
                        ) {
                            Text("Lưu sản phẩm")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickImportDialog(
    product: Product,
    onDismiss: () -> Unit,
    onConfirmImport: (qty: Int, note: String) -> Unit
) {
    var qtyText by remember { mutableStateOf("5") }
    var note by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Emerald600)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Nhập thêm hàng vào kho",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                }
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("[${product.category}] ${product.name}", fontWeight = FontWeight.Bold)
                            Text(
                                text = "Tồn hiện tại trong sổ sách: ${product.stock} cái",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                    }

                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.filter(Char::isDigit) },
                        label = { Text("Số lượng nhập thêm *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú nguồn nhập") },
                        placeholder = { Text("VD: Nhập lô mới từ tổng kho Hà Nội...") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss) { Text("Hủy") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val q = (qtyText.toIntOrNull() ?: 0).coerceAtLeast(1)
                                onConfirmImport(q, note)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                        ) {
                            Text("Xác nhận nhập kho")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DebtCollectionDialog(
    order: Order,
    storeInfo: StoreInfo,
    onDismiss: () -> Unit,
    onPayDebt: (Long) -> Unit,
    onCopyReminder: (String) -> Unit,
    onShareReminder: (String) -> Unit
) {
    var payAmountText by remember(order.id) { mutableStateOf(order.debt.toString()) }
    val itemSummary = order.items.joinToString(", ") { "${it.name} (x${it.qty})" }
    var reminderText by remember(order.id) {
        mutableStateOf(
            "Chào ${order.customerName}, cửa hàng ${storeInfo.name} (${storeInfo.phone}) xin nhắc nhẹ khoản công nợ còn lại của đơn ${order.id} ($itemSummary) là ${Formatters.formatVnd(order.debt)}. Nhờ anh/chị sắp xếp thanh toán giúp shop nhé. Em cảm ơn ạ!"
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Crimson600)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Thu nợ & Nhắc thanh toán",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Crimson50,
                        border = BorderStroke(1.dp, Crimson100),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Khách: ${order.customerName} (${order.customerPhone.ifBlank { "Chưa có SĐT" }})",
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = "Đơn ${order.id} • ${Formatters.formatDateTime(order.createdAtMillis)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                            Text(
                                text = "Tổng: ${Formatters.formatVnd(order.total)} • Đã trả: ${Formatters.formatVnd(order.paid)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate800
                            )
                            HorizontalDivider(color = Crimson100)
                            Text(
                                text = "Còn nợ lại: ${Formatters.formatVnd(order.debt)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = Crimson600,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = payAmountText,
                            onValueChange = { payAmountText = it.filter(Char::isDigit) },
                            label = { Text("Số tiền thu thêm (đ)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onPayDebt(payAmountText.toLongOrNull() ?: 0L) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Text("Thu tiền")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedTextField(
                        value = reminderText,
                        onValueChange = { reminderText = it },
                        label = { Text("Mẫu tin nhắn nhắc nợ (Zalo/SMS)") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onCopyReminder(reminderText) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sao chép")
                        }
                        Button(
                            onClick = { onShareReminder(reminderText) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gửi Zalo / App")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDebtOrderDialog(
    order: Order,
    allProducts: List<Product>,
    onDismiss: () -> Unit,
    onSave: (
        newItems: List<OrderItem>,
        customerName: String,
        customerPhone: String,
        discount: Long,
        extraFee: Long,
        paid: Long
    ) -> Unit,
    onError: (String) -> Unit
) {
    val items = remember(order.id) { mutableStateListOf<OrderItem>().apply { addAll(order.items) } }
    var customerName by remember(order.id) { mutableStateOf(order.customerName) }
    var customerPhone by remember(order.id) { mutableStateOf(order.customerPhone) }
    var discountText by remember(order.id) { mutableStateOf(order.discount.toString()) }
    var extraFeeText by remember(order.id) { mutableStateOf(order.extraFee.toString()) }
    var paidText by remember(order.id) { mutableStateOf(order.paid.toString()) }

    val availableProducts = allProducts.filter { it.stock > 0 }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var selectedProduct by remember(availableProducts) { mutableStateOf(availableProducts.firstOrNull()) }
    var addQtyText by remember { mutableStateOf("1") }

    val subtotal = items.sumOf { it.price * it.qty }
    val discount = discountText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    val extra = extraFeeText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
    val newTotal = (subtotal - discount + extra).coerceAtLeast(0L)
    val paid = (paidText.toLongOrNull() ?: 0L).coerceAtLeast(0L)
    val newDebt = (newTotal - paid).coerceAtLeast(0L)

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Indigo600)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sửa đơn nợ / Thêm sản phẩm",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("Mã đơn: ${order.id}", style = MaterialTheme.typography.bodySmall, color = Blue100)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .heightIn(max = 500.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text("Tên khách") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it },
                            label = { Text("SĐT") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Add product box
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Blue50,
                        border = BorderStroke(1.dp, Blue100)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Thêm sản phẩm vào đơn", style = MaterialTheme.typography.labelMedium, color = Indigo600)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExposedDropdownMenuBox(
                                    expanded = dropdownExpanded,
                                    onExpandedChange = { dropdownExpanded = it },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    OutlinedTextField(
                                        value = selectedProduct?.let { "${it.name} (Còn ${it.stock})" } ?: "Hết hàng trong kho",
                                        onValueChange = {},
                                        readOnly = true,
                                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = dropdownExpanded,
                                        onDismissRequest = { dropdownExpanded = false }
                                    ) {
                                        availableProducts.forEach { prod ->
                                            DropdownMenuItem(
                                                text = { Text("${prod.name} — Còn ${prod.stock} — ${Formatters.formatVnd(prod.price)}") },
                                                onClick = {
                                                    selectedProduct = prod
                                                    dropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = addQtyText,
                                    onValueChange = { addQtyText = it.filter(Char::isDigit) },
                                    label = { Text("SL") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.width(68.dp)
                                )
                            }
                            Button(
                                onClick = {
                                    val prod = selectedProduct ?: return@Button
                                    val addQty = (addQtyText.toIntOrNull() ?: 1).coerceAtLeast(1)
                                    val oldQty = order.items.filter { it.productId == prod.id }.sumOf { it.qty }
                                    val currQty = items.filter { it.productId == prod.id }.sumOf { it.qty }
                                    if (currQty + addQty > oldQty + prod.stock) {
                                        onError("Kho chỉ có thể bổ sung tối đa ${(oldQty + prod.stock - currQty).coerceAtLeast(0)} sản phẩm.")
                                        return@Button
                                    }
                                    val idx = items.indexOfFirst { it.productId == prod.id }
                                    if (idx >= 0) {
                                        items[idx] = items[idx].copy(qty = items[idx].qty + addQty)
                                    } else {
                                        items.add(OrderItem(prod.id, prod.name, prod.category, addQty, prod.price, prod.cost))
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("+ Thêm sản phẩm vào đơn nợ")
                            }
                        }
                    }

                    // Existing items list
                    items.forEachIndexed { idx, item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(Formatters.formatVnd(item.price), style = MaterialTheme.typography.bodySmall, color = Slate500)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            if (item.qty <= 1) items.removeAt(idx)
                                            else items[idx] = item.copy(qty = item.qty - 1)
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Giảm", modifier = Modifier.size(16.dp))
                                    }
                                    Text("${item.qty}", fontWeight = FontWeight.Bold)
                                    IconButton(
                                        onClick = {
                                            val prod = allProducts.find { it.id == item.productId }
                                            val oldQty = order.items.filter { it.productId == item.productId }.sumOf { it.qty }
                                            if (prod != null && item.qty + 1 > oldQty + prod.stock) {
                                                onError("Kho chỉ còn ${prod.stock} sản phẩm có thể bổ sung.")
                                            } else {
                                                items[idx] = item.copy(qty = item.qty + 1)
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Tăng", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = discountText,
                            onValueChange = { discountText = it.filter(Char::isDigit) },
                            label = { Text("Giảm giá (đ)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = extraFeeText,
                            onValueChange = { extraFeeText = it.filter(Char::isDigit) },
                            label = { Text("Phụ phí (đ)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = paidText,
                            onValueChange = { paidText = it.filter(Char::isDigit) },
                            label = { Text("Đã trả (đ)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Tổng mới: ${Formatters.formatVnd(newTotal)}", style = MaterialTheme.typography.labelMedium, color = Cobalt600)
                                Text("Còn nợ: ${Formatters.formatVnd(newDebt)}", style = MaterialTheme.typography.labelSmall, color = Crimson600)
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("Hủy") }
                    Button(
                        onClick = {
                            onSave(items.toList(), customerName, customerPhone, discount, extra, paid)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600),
                        modifier = Modifier.weight(1f)
                    ) { Text("Lưu đơn đã sửa") }
                }
            }
        }
    }
}

@Composable
fun InvoiceModalDialog(
    order: Order,
    storeInfo: StoreInfo,
    onDismiss: () -> Unit,
    onEditDebtOrder: () -> Unit,
    onSharePng: () -> Unit,
    onSavePng: () -> Unit,
    onCopyText: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate900)
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chi tiết Hóa đơn & Chia sẻ",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Đóng", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .heightIn(max = 420.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = storeInfo.name.uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(storeInfo.address, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = Slate500)
                                Text("Hotline / Zalo: ${storeInfo.phone}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Slate900)
                                        .padding(horizontal = 14.dp, vertical = 5.dp)
                                ) {
                                    Text("HÓA ĐƠN • ${order.id}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ngày lập:", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                                Text(Formatters.formatDateTime(order.createdAtMillis), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Khách hàng:", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                                Text(order.customerName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                            }
                            if (order.customerPhone.isNotBlank()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Điện thoại:", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                                    Text(order.customerPhone, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            order.items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                        Text("${Formatters.formatVnd(item.price)} × ${item.qty}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Slate500)
                                    }
                                    Text(
                                        text = Formatters.formatVnd(item.price * item.qty),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Tạm tính:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Slate500)
                                Text(Formatters.formatVnd(order.subtotal), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            }
                            if (order.discount > 0L) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Giảm giá:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Emerald600)
                                    Text("-${Formatters.formatVnd(order.discount)}", style = MaterialTheme.typography.bodyMedium, color = Emerald600, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            if (order.extraFee > 0L) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Phụ phí / Công lắp:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("+${Formatters.formatVnd(order.extraFee)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("TỔNG CỘNG:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                Text(Formatters.formatVnd(order.total), style = MaterialTheme.typography.titleLarge, color = Cobalt600, fontWeight = FontWeight.ExtraBold)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Đã thanh toán:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Slate500)
                                Text(Formatters.formatVnd(order.paid), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.ExtraBold)
                            }
                            if (order.debt > 0L) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("CÒN NỢ LẠI:", style = MaterialTheme.typography.titleSmall, color = Crimson600, fontWeight = FontWeight.ExtraBold)
                                    Text(Formatters.formatVnd(order.debt), style = MaterialTheme.typography.titleSmall, color = Crimson600, fontWeight = FontWeight.ExtraBold)
                                }
                            }

                            Text(
                                text = storeInfo.footer,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                fontStyle = FontStyle.Italic,
                                color = Slate500,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (order.debt > 0L) {
                        Button(
                            onClick = onEditDebtOrder,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sửa hóa đơn nợ / Thêm mặt hàng")
                        }
                    }

                    Button(
                        onClick = onSharePng,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Chia sẻ ảnh PNG (Zalo / Messenger)")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSavePng,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Emerald50,
                                contentColor = Emerald600
                            ),
                            border = BorderStroke(1.dp, Emerald100),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lưu ảnh PNG", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onCopyText,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Chép nội dung", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
