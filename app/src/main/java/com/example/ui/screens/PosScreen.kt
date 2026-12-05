package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber50
import com.example.ui.theme.Amber600
import com.example.ui.theme.Blue100
import com.example.ui.theme.Blue50
import com.example.ui.theme.Cobalt600
import com.example.ui.theme.Cobalt700
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald50
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.viewmodel.PosUiState
import com.example.ui.viewmodel.PosViewModel
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(
    uiState: PosUiState,
    viewModel: PosViewModel,
    onStartVoiceMic: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCartSheet by remember { mutableStateOf(false) }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 780.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Action Header with 2 Checkout Buttons
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.checkoutOrder(forceDebt = false) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pos_checkout_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "XUẤT HÓA ĐƠN",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = { viewModel.checkoutOrder(forceDebt = true) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("pos_debt_checkout_button")
                    ) {
                        Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GHI NỢ & LƯU",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    PosCatalogPane(
                        uiState = uiState,
                        viewModel = viewModel,
                        onStartVoiceMic = onStartVoiceMic,
                        modifier = Modifier
                            .weight(7f)
                            .fillMaxHeight()
                    )
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(5f)
                            .fillMaxHeight()
                    ) {
                        CartCheckoutContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    PosCatalogPane(
                        uiState = uiState,
                        viewModel = viewModel,
                        onStartVoiceMic = onStartVoiceMic,
                        bottomExtraPadding = 86.dp,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Floating Cart Summary Bar on Mobile
                    Surface(
                        onClick = { showCartSheet = true },
                        shape = RoundedCornerShape(18.dp),
                        color = Slate900,
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .testTag("mobile_cart_bar")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Cobalt600),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.ShoppingCart,
                                        contentDescription = "Giỏ hàng",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Giỏ hàng (${uiState.cartTotalUnits} món)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (uiState.session.customerName.isBlank()) "Chạm để sửa khách, giảm giá, thu nợ" else "Khách: ${uiState.session.customerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate300,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Text(
                                text = Formatters.formatVnd(uiState.cartGrandTotal),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF93C5FD),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCartSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CartCheckoutContent(
                uiState = uiState,
                viewModel = viewModel,
                onCheckoutDone = { showCartSheet = false },
                showActionButtons = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun PosCatalogPane(
    uiState: PosUiState,
    viewModel: PosViewModel,
    onStartVoiceMic: () -> Unit,
    bottomExtraPadding: androidx.compose.ui.unit.Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val session = uiState.session
    val kw = Formatters.normalizeVn(session.posSearchQuery)
    val filtered = uiState.products.filter { prod ->
        val matchCat = session.posSelectedCategory == "ALL" || prod.category == session.posSelectedCategory
        val matchKw = kw.isBlank() ||
            Formatters.normalizeVn(prod.name).contains(kw) ||
            Formatters.normalizeVn(prod.sku).contains(kw)
        matchCat && matchKw
    }
    val grouped = filtered.groupBy { it.category.ifBlank { "Khác" } }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = bottomExtraPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Voice AI Assistant Card
        item {
            VoiceAssistantCard(
                status = session.voiceStatus,
                isListening = session.isVoiceListening,
                speakBackEnabled = session.speakBackEnabled,
                alternatives = session.voiceAlternatives,
                lastQty = session.voiceLastQty,
                onToggleMic = onStartVoiceMic,
                onToggleSpeakBack = viewModel::toggleSpeakBack,
                onSubmitCommand = viewModel::processVoiceTextCommand,
                onPickAlternative = { prod ->
                    viewModel.addToCart(prod, qty = session.voiceLastQty)
                }
            )
        }

        // 2. Search & Category Filter Card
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
                        value = session.posSearchQuery,
                        onValueChange = viewModel::setPosSearchQuery,
                        placeholder = { Text("Tìm linh kiện, dòng máy hoặc mã SKU...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pos_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = session.posSelectedCategory == "ALL",
                            onClick = { viewModel.setPosCategory("ALL") },
                            label = { Text("Tất cả (${uiState.products.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cobalt600,
                                selectedLabelColor = Color.White
                            )
                        )
                        uiState.categories.forEach { cat ->
                            val count = uiState.products.count { it.category == cat }
                            FilterChip(
                                selected = session.posSelectedCategory == cat,
                                onClick = { viewModel.setPosCategory(cat) },
                                label = { Text("$cat ($count)") },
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

        // 3. Grouped Products List
        if (filtered.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Không tìm thấy linh kiện phù hợp.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            grouped.forEach { (catName, items) ->
                item(key = "group_$catName") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FolderOpen,
                                        contentDescription = null,
                                        tint = Cobalt700,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = catName.uppercase(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Cobalt700,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Text(
                                    text = "${items.size} mặt hàng",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items.chunked(2).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowItems.forEach { prod ->
                                            val inCartQty = session.cart.find { it.productId == prod.id }?.qty ?: 0
                                            PosProductTile(
                                                product = prod,
                                                inCartQty = inCartQty,
                                                onClick = { viewModel.addToCart(prod, qty = 1) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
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
}

@Composable
private fun PosProductTile(
    product: Product,
    inCartQty: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outOfStock = product.stock <= 0
    Surface(
        onClick = onClick,
        enabled = !outOfStock,
        shape = RoundedCornerShape(14.dp),
        color = if (outOfStock) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (inCartQty > 0) 1.5.dp else 1.dp,
            color = if (inCartQty > 0) Cobalt600 else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier.testTag("pos_product_${product.id}")
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.sku,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when {
                                outOfStock -> Color(0xFFFEE2E2)
                                product.stock <= 5 -> Amber100
                                else -> Emerald50
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Kho: ${product.stock}",
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            outOfStock -> Crimson600
                            product.stock <= 5 -> Amber600
                            else -> Emerald600
                        }
                    )
                }
            }

            Text(
                text = product.name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Formatters.formatVnd(product.price),
                    style = MaterialTheme.typography.titleSmall,
                    color = Cobalt600,
                    fontWeight = FontWeight.ExtraBold
                )
                if (inCartQty > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Cobalt600)
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "x$inCartQty",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceAssistantCard(
    status: String,
    isListening: Boolean,
    speakBackEnabled: Boolean,
    alternatives: List<Product>,
    lastQty: Int,
    onToggleMic: () -> Unit,
    onToggleSpeakBack: (Boolean) -> Unit,
    onSubmitCommand: (String) -> Unit,
    onPickAlternative: (Product) -> Unit
) {
    var voiceText by remember { mutableStateOf("") }
    val micBg by animateColorAsState(
        targetValue = if (isListening) Crimson500 else Cobalt600,
        label = "micColor"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(Slate900, Slate800)))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onToggleMic,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = micBg),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("voice_mic_button")
                    ) {
                        Icon(Icons.Filled.Mic, contentDescription = "Nói thêm hàng", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isListening) "Đang nghe..." else "Nói thêm hàng",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "TRỢ LÝ GIỌNG NÓI AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF93C5FD)
                        )
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate300,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.VolumeUp,
                        contentDescription = null,
                        tint = Slate300,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Đọc xác nhận",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate300
                    )
                }
                Switch(
                    checked = speakBackEnabled,
                    onCheckedChange = onToggleSpeakBack,
                    colors = SwitchDefaults.colors(checkedTrackColor = Cobalt600)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = voiceText,
                    onValueChange = { voiceText = it },
                    placeholder = {
                        Text(
                            "Gõ lệnh nhanh (VD: thêm 2 cáp sạc type c)...",
                            color = Slate400,
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.White.copy(alpha = 0.08f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                        focusedBorderColor = Color(0xFF60A5FA),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        if (voiceText.isNotBlank()) {
                            onSubmitCommand(voiceText)
                            voiceText = ""
                        }
                    }),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("voice_text_input")
                )
                Button(
                    onClick = {
                        if (voiceText.isNotBlank()) {
                            onSubmitCommand(voiceText)
                            voiceText = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f)),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("voice_text_submit")
                ) {
                    Text("Thêm", color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }

            if (alternatives.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Món khác:",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate400
                    )
                    alternatives.forEach { alt ->
                        Surface(
                            onClick = { onPickAlternative(alt) },
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "+ ${alt.name} (x$lastQty)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartCheckoutContent(
    uiState: PosUiState,
    viewModel: PosViewModel,
    onCheckoutDone: () -> Unit = {},
    showActionButtons: Boolean = false,
    modifier: Modifier = Modifier
) {
    val session = uiState.session

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null, tint = Cobalt600)
                Text(
                    text = "Hóa đơn bán hàng",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Cobalt600)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${uiState.cartTotalUnits}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
            TextButton(onClick = viewModel::clearCart) {
                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = Crimson600, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Xóa giỏ", color = Crimson600)
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (session.cart.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Giỏ hàng trống. Chạm chọn sản phẩm hoặc dùng Trợ lý Giọng nói AI.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                }
            } else {
                session.cart.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${Formatters.formatVnd(item.price)} × ${item.qty} = ${Formatters.formatVnd(item.price * item.qty)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { viewModel.updateCartQty(item.productId, -1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Giảm", modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "${item.qty}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(
                                onClick = { viewModel.updateCartQty(item.productId, 1) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Blue100)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Tăng", tint = Cobalt700, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }

            // Customer Inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = session.customerName,
                    onValueChange = viewModel::setCustomerName,
                    label = { Text("Tên khách hàng") },
                    placeholder = { Text("Khách lẻ") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pos_customer_name")
                )
                OutlinedTextField(
                    value = session.customerPhone,
                    onValueChange = viewModel::setCustomerPhone,
                    label = { Text("Số điện thoại") },
                    placeholder = { Text("0987...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pos_customer_phone")
                )
            }

            // Discount & Extra Fee
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = session.discountText,
                    onValueChange = viewModel::setDiscountText,
                    label = { Text("Giảm giá (đ)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = session.extraFeeText,
                    onValueChange = viewModel::setExtraFeeText,
                    label = { Text("Phụ phí / Công lắp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            // Summary Box
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tạm tính:", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        Text(Formatters.formatVnd(uiState.cartSubtotal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                    }
                    if (uiState.cartDiscount > 0L) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (session.activeComboName.isNotBlank()) "Ưu đãi (${session.activeComboName}):" else "Giảm giá:",
                                style = MaterialTheme.typography.bodySmall,
                                color = Emerald600
                            )
                            Text(
                                text = "-${Formatters.formatVnd(uiState.cartDiscount)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Emerald600,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("KHÁCH CẦN TRẢ:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = Formatters.formatVnd(uiState.cartGrandTotal),
                            style = MaterialTheme.typography.titleLarge,
                            color = Cobalt600,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Paid Amount & Debt Preview
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Blue50,
                border = BorderStroke(1.dp, Blue100),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Khách trả trước (đ):",
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate700
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = viewModel::fillFullPaid,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Trả đủ", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = viewModel::fillZeroPaid,
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Amber600),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Ghi nợ hết", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = session.paidAmountText,
                        onValueChange = viewModel::setPaidAmountText,
                        placeholder = { Text("Nhập số tiền khách đưa...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Còn nợ lại:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Slate700)
                        Text(
                            text = Formatters.formatVnd(uiState.cartDebtPreview),
                            style = MaterialTheme.typography.titleSmall,
                            color = Crimson600,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            if (showActionButtons) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.checkoutOrder(forceDebt = false)
                            onCheckoutDone()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Cobalt600),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("XUẤT HÓA ĐƠN", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = {
                            viewModel.checkoutOrder(forceDebt = true)
                            onCheckoutDone()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("GHI NỢ", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
