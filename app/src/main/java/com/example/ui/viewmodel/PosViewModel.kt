package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.PosDatabase
import com.example.data.model.DefaultSeedData
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.Product
import com.example.data.model.StockLog
import com.example.data.model.StoreInfo
import com.example.data.repository.PosRepository
import com.example.util.Formatters
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    DASHBOARD, POS, INVENTORY, ORDERS, SETTINGS
}

enum class TopMetric {
    QTY, REVENUE, PROFIT
}

enum class InventorySubTab {
    CATALOG, AUDIT, LOGS
}

enum class OrderSubTab {
    ALL, DEBT
}

data class TopProductSummary(
    val productId: String,
    val name: String,
    val category: String,
    val qty: Int,
    val revenue: Long,
    val profit: Long
)

data class PosSessionState(
    val isLoggedIn: Boolean = false,
    val activeTab: MainTab = MainTab.DASHBOARD,
    val topMetric: TopMetric = TopMetric.QTY,
    // POS screen state
    val posSearchQuery: String = "",
    val posSelectedCategory: String = "ALL",
    val cart: List<OrderItem> = emptyList(),
    val activeComboName: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val discountText: String = "0",
    val extraFeeText: String = "0",
    val paidAmountText: String = "",
    val paidManuallyEdited: Boolean = false,
    val voiceStatus: String = "Ví dụ: \"Thêm 2 pin iPhone 11\" hoặc \"Bán 3 cường lực\"",
    val isVoiceListening: Boolean = false,
    val speakBackEnabled: Boolean = true,
    val voiceAlternatives: List<Product> = emptyList(),
    val voiceLastQty: Int = 1,
    // Inventory screen state
    val inventorySubTab: InventorySubTab = InventorySubTab.CATALOG,
    val invSearchQuery: String = "",
    val invSelectedCategory: String = "ALL",
    val invGroupByCategory: Boolean = true,
    val auditCategoryFilter: String = "ALL",
    val logTypeFilter: String = "ALL",
    // Orders screen state
    val orderSubTab: OrderSubTab = OrderSubTab.ALL,
    val orderSearchQuery: String = "",
    // Active modals
    val viewedInvoiceOrderId: String? = null,
    val debtModalOrderId: String? = null,
    val editDebtOrderId: String? = null
)

data class PosUiState(
    val storeInfo: StoreInfo = DefaultSeedData.defaultStore,
    val products: List<Product> = emptyList(),
    val orders: List<Order> = emptyList(),
    val stockLogs: List<StockLog> = emptyList(),
    val session: PosSessionState = PosSessionState()
) {
    val categories: List<String>
        get() = products.map { it.category.ifBlank { "Khác" } }.distinct()

    val debtOrders: List<Order>
        get() = orders.filter { it.debt > 0L }

    val totalDebtAmount: Long
        get() = debtOrders.sumOf { it.debt }

    val inventoryValue: Long
        get() = products.sumOf { it.cost * it.stock }

    val inventoryTotalUnits: Int
        get() = products.sumOf { it.stock }

    val lowStockProducts: List<Product>
        get() = products.filter { it.stock <= 5 }.sortedBy { it.stock }

    val todayRevenue: Long
        get() {
            val today = Formatters.dayKey(System.currentTimeMillis())
            return orders.filter { Formatters.dayKey(it.createdAtMillis) == today }.sumOf { it.total }
        }

    val todayProfit: Long
        get() {
            val today = Formatters.dayKey(System.currentTimeMillis())
            return orders.filter { Formatters.dayKey(it.createdAtMillis) == today }.sumOf { order ->
                val costSum = order.items.sumOf { it.cost * it.qty }
                order.total - costSum
            }
        }

    val todayOrderCount: Int
        get() {
            val today = Formatters.dayKey(System.currentTimeMillis())
            return orders.count { Formatters.dayKey(it.createdAtMillis) == today }
        }

    val topProducts: List<TopProductSummary>
        get() {
            val map = linkedMapOf<String, TopProductSummary>()
            orders.forEach { order ->
                order.items.forEach { item ->
                    val existing = map[item.productId]
                    val rev = item.price * item.qty
                    val prof = (item.price - item.cost) * item.qty
                    map[item.productId] = if (existing == null) {
                        TopProductSummary(item.productId, item.name, item.category, item.qty, rev, prof)
                    } else {
                        existing.copy(
                            qty = existing.qty + item.qty,
                            revenue = existing.revenue + rev,
                            profit = existing.profit + prof
                        )
                    }
                }
            }
            return map.values.sortedByDescending { summary ->
                when (session.topMetric) {
                    TopMetric.QTY -> summary.qty.toLong()
                    TopMetric.REVENUE -> summary.revenue
                    TopMetric.PROFIT -> summary.profit
                }
            }.take(5)
        }

    val cartSubtotal: Long
        get() = session.cart.sumOf { it.price * it.qty }

    val cartDiscount: Long
        get() = session.discountText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L

    val cartExtraFee: Long
        get() = session.extraFeeText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L

    val cartGrandTotal: Long
        get() = (cartSubtotal - cartDiscount + cartExtraFee).coerceAtLeast(0L)

    val cartPaidPreview: Long
        get() = if (session.paidAmountText.isBlank()) {
            cartGrandTotal
        } else {
            session.paidAmountText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        }

    val cartDebtPreview: Long
        get() = (cartGrandTotal - cartPaidPreview).coerceAtLeast(0L)

    val cartTotalUnits: Int
        get() = session.cart.sumOf { it.qty }

    val viewedInvoiceOrder: Order?
        get() = session.viewedInvoiceOrderId?.let { id -> orders.find { it.id == id } }

    val debtModalOrder: Order?
        get() = session.debtModalOrderId?.let { id -> orders.find { it.id == id } }

    val editDebtOrder: Order?
        get() = session.editDebtOrderId?.let { id -> orders.find { it.id == id } }
}

sealed class PosUiEvent {
    data class ShowMessage(val message: String, val isError: Boolean = false) : PosUiEvent()
    data class SpeakText(val text: String) : PosUiEvent()
}

class PosViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PosRepository(
        dao = PosDatabase.getInstance(application).posDao(),
        context = application
    )

    private val sessionState = MutableStateFlow(
        PosSessionState(isLoggedIn = repository.isLoggedIn())
    )

    private val _events = MutableSharedFlow<PosUiEvent>(extraBufferCapacity = 16)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<PosUiState> = combine(
        repository.storeInfo,
        repository.products,
        repository.orders,
        repository.stockLogs,
        sessionState
    ) { store, products, orders, logs, session ->
        PosUiState(
            storeInfo = store,
            products = products,
            orders = orders,
            stockLogs = logs,
            session = session
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PosUiState(session = sessionState.value)
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun emitMessage(message: String, isError: Boolean = false) {
        _events.tryEmit(PosUiEvent.ShowMessage(message, isError))
    }

    // Auth & Navigation
    fun login(phone: String, password: String): String? {
        return if (phone.trim() == "0353177737" && password.trim() == "Mienphi2026@") {
            repository.setLoggedIn(true)
            sessionState.update { it.copy(isLoggedIn = true, activeTab = MainTab.DASHBOARD) }
            null
        } else {
            "Sai số điện thoại hoặc mật khẩu! Gợi ý: 0353177737 / Mienphi2026@"
        }
    }

    fun quickLogin() {
        repository.setLoggedIn(true)
        sessionState.update { it.copy(isLoggedIn = true, activeTab = MainTab.DASHBOARD) }
    }

    fun logout() {
        repository.setLoggedIn(false)
        sessionState.update { it.copy(isLoggedIn = false) }
    }

    fun switchTab(tab: MainTab, orderSubTab: OrderSubTab? = null) {
        sessionState.update {
            it.copy(
                activeTab = tab,
                orderSubTab = orderSubTab ?: it.orderSubTab
            )
        }
    }

    fun setTopMetric(metric: TopMetric) {
        sessionState.update { it.copy(topMetric = metric) }
    }

    // POS Actions
    fun setPosSearchQuery(query: String) {
        sessionState.update { it.copy(posSearchQuery = query) }
    }

    fun setPosCategory(category: String) {
        sessionState.update { it.copy(posSelectedCategory = category) }
    }

    fun setCustomerName(name: String) {
        sessionState.update { it.copy(customerName = name) }
    }

    fun setCustomerPhone(phone: String) {
        sessionState.update { it.copy(customerPhone = phone) }
    }

    fun setDiscountText(value: String) {
        sessionState.update { current ->
            val updated = current.copy(discountText = value)
            if (!current.paidManuallyEdited) {
                val grand = recalculateGrandTotal(current.cart, value, current.extraFeeText)
                updated.copy(paidAmountText = grand.toString())
            } else updated
        }
    }

    fun setExtraFeeText(value: String) {
        sessionState.update { current ->
            val updated = current.copy(extraFeeText = value)
            if (!current.paidManuallyEdited) {
                val grand = recalculateGrandTotal(current.cart, current.discountText, value)
                updated.copy(paidAmountText = grand.toString())
            } else updated
        }
    }

    fun setPaidAmountText(value: String) {
        sessionState.update { it.copy(paidAmountText = value, paidManuallyEdited = true) }
    }

    fun fillFullPaid() {
        val grand = uiState.value.cartGrandTotal
        sessionState.update { it.copy(paidAmountText = grand.toString(), paidManuallyEdited = true) }
    }

    fun fillZeroPaid() {
        sessionState.update { it.copy(paidAmountText = "0", paidManuallyEdited = true) }
    }

    private fun recalculateGrandTotal(cart: List<OrderItem>, discountStr: String, extraStr: String): Long {
        val sub = cart.sumOf { it.price * it.qty }
        val disc = discountStr.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        val extra = extraStr.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        return (sub - disc + extra).coerceAtLeast(0L)
    }

    fun addToCart(product: Product, qty: Int = 1, silent: Boolean = false) {
        if (product.stock <= 0) {
            emitMessage("\"${product.name}\" đã hết hàng trong kho!", isError = true)
            return
        }
        var warningMsg: String? = null
        sessionState.update { current ->
            val list = current.cart.toMutableList()
            val idx = list.indexOfFirst { it.productId == product.id }
            if (idx >= 0) {
                val existing = list[idx]
                val targetQty = existing.qty + qty
                val clamped = targetQty.coerceAtMost(product.stock)
                if (targetQty > product.stock) {
                    warningMsg = "Kho chỉ còn tối đa ${product.stock} \"${product.name}\"!"
                }
                list[idx] = existing.copy(qty = clamped)
            } else {
                list.add(
                    OrderItem(
                        productId = product.id,
                        name = product.name,
                        category = product.category,
                        qty = qty.coerceIn(1, product.stock),
                        price = product.price,
                        cost = product.cost
                    )
                )
            }
            val newPaid = if (!current.paidManuallyEdited) {
                recalculateGrandTotal(list, current.discountText, current.extraFeeText).toString()
            } else current.paidAmountText
            current.copy(cart = list, paidAmountText = newPaid)
        }
        if (warningMsg != null) {
            emitMessage(warningMsg!!, isError = true)
        } else if (!silent) {
            emitMessage("Đã thêm $qty × ${product.name}")
        }
    }

    fun updateCartQty(productId: String, delta: Int) {
        val prod = uiState.value.products.find { it.id == productId }
        var overStockMsg: String? = null
        sessionState.update { current ->
            val list = current.cart.toMutableList()
            val idx = list.indexOfFirst { it.productId == productId }
            if (idx == -1) return@update current
            val nextQty = list[idx].qty + delta
            if (nextQty <= 0) {
                list.removeAt(idx)
            } else if (prod != null && nextQty > prod.stock) {
                overStockMsg = "Không thể bán vượt tồn kho (${prod.stock})!"
                return@update current
            } else {
                list[idx] = list[idx].copy(qty = nextQty)
            }
            val newPaid = if (!current.paidManuallyEdited) {
                recalculateGrandTotal(list, current.discountText, current.extraFeeText).toString()
            } else current.paidAmountText
            current.copy(cart = list, paidAmountText = newPaid)
        }
        if (overStockMsg != null) emitMessage(overStockMsg!!, isError = true)
    }

    fun clearCart() {
        sessionState.update {
            it.copy(
                cart = emptyList(),
                activeComboName = "",
                discountText = "0",
                extraFeeText = "0",
                paidAmountText = "",
                paidManuallyEdited = false,
                voiceAlternatives = emptyList()
            )
        }
    }

    fun applyComboToPos(comboId: String) {
        val combo = DefaultSeedData.comboTemplates.find { it.id == comboId } ?: return
        val productsMap = uiState.value.products.associateBy { it.id }
        combo.productIds.forEach { pid ->
            val p = productsMap[pid]
            if (p != null && p.stock > 0) {
                addToCart(p, qty = 1, silent = true)
            }
        }
        sessionState.update { current ->
            val nextDiscount = (current.discountText.toLongOrNull() ?: 0L) + combo.discount
            val discountStr = nextDiscount.toString()
            val newPaid = if (!current.paidManuallyEdited) {
                recalculateGrandTotal(current.cart, discountStr, current.extraFeeText).toString()
            } else current.paidAmountText
            current.copy(
                activeTab = MainTab.POS,
                activeComboName = combo.title,
                discountText = discountStr,
                paidAmountText = newPaid
            )
        }
        emitMessage("Đã áp dụng \"${combo.title}\" và giảm ${Formatters.formatVnd(combo.discount)}!")
    }

    fun checkoutOrder(forceDebt: Boolean) {
        val state = uiState.value
        val session = state.session
        if (session.cart.isEmpty()) {
            emitMessage("Vui lòng thêm sản phẩm vào giỏ trước khi xuất hóa đơn!", isError = true)
            return
        }

        val grandTotal = state.cartGrandTotal
        val paid = if (forceDebt) {
            if (session.paidManuallyEdited) {
                (session.paidAmountText.toLongOrNull() ?: 0L).coerceIn(0L, grandTotal)
            } else 0L
        } else {
            if (session.paidAmountText.isBlank()) {
                grandTotal
            } else {
                (session.paidAmountText.toLongOrNull() ?: 0L).coerceIn(0L, grandTotal)
            }
        }
        val debt = (grandTotal - paid).coerceAtLeast(0L)
        val cleanName = session.customerName.trim().ifBlank { "Khách lẻ" }
        val cleanPhone = session.customerPhone.trim()

        if (debt > 0L && cleanName == "Khách lẻ" && cleanPhone.isBlank()) {
            emitMessage("Đơn có công nợ: Vui lòng nhập Tên khách hoặc SĐT để tiện nhắc nợ!", isError = true)
            return
        }

        viewModelScope.launch {
            val res = repository.checkoutOrder(
                cartItems = session.cart,
                customerName = cleanName,
                customerPhone = cleanPhone,
                discount = state.cartDiscount,
                extraFee = state.cartExtraFee,
                comboName = session.activeComboName,
                paid = paid
            )
            res.onSuccess { newOrder ->
                sessionState.update {
                    it.copy(
                        cart = emptyList(),
                        activeComboName = "",
                        customerName = "",
                        customerPhone = "",
                        discountText = "0",
                        extraFeeText = "0",
                        paidAmountText = "",
                        paidManuallyEdited = false,
                        voiceAlternatives = emptyList(),
                        orderSubTab = if (forceDebt && newOrder.debt > 0) OrderSubTab.DEBT else it.orderSubTab,
                        viewedInvoiceOrderId = newOrder.id
                    )
                }
                emitMessage("Đã chốt đơn ${newOrder.id} thành công!")
            }.onFailure { err ->
                emitMessage(err.message ?: "Không thể chốt đơn", isError = true)
            }
        }
    }

    // Voice AI Assistant
    fun setVoiceListening(listening: Boolean) {
        sessionState.update {
            it.copy(
                isVoiceListening = listening,
                voiceStatus = if (listening) "Đang nghe... Hãy đọc tên linh kiện và số lượng" else it.voiceStatus
            )
        }
    }

    fun setVoiceStatus(status: String) {
        sessionState.update { it.copy(voiceStatus = status) }
    }

    fun toggleSpeakBack(enabled: Boolean) {
        sessionState.update { it.copy(speakBackEnabled = enabled) }
    }

    fun processVoiceTextCommand(rawText: String) {
        if (rawText.isBlank()) return
        val qty = Formatters.extractVietnameseQuantity(rawText)
        val stopWords = Regex("\\b(\\d+|them|ban|lay|cho|anh|chi|em|khach|cai|chiec|bo|hop|tam|mot|hai|ba|bon|tu|nam|sau|bay|tam|chin|muoi)\\b")
        val cleanedNorm = Formatters.normalizeVn(rawText)
            .replace(stopWords, " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (cleanedNorm.isBlank()) {
            emitMessage("Chưa nhận diện được tên sản phẩm trong câu lệnh.", isError = true)
            return
        }

        val tokens = cleanedNorm.split(" ").filter { it.isNotBlank() }
        val scored = uiState.value.products.mapNotNull { prod ->
            val pNorm = Formatters.normalizeVn("${prod.name} ${prod.category} ${prod.sku}")
            var score = 0
            if (pNorm.contains(cleanedNorm)) score += 15
            tokens.forEach { t -> if (pNorm.contains(t)) score += 4 }
            if (score > 0) prod to score else null
        }.sortedByDescending { it.second }

        if (scored.isEmpty()) {
            sessionState.update {
                it.copy(
                    voiceStatus = "Bạn vừa đọc: \"$rawText\"",
                    voiceAlternatives = emptyList()
                )
            }
            emitMessage("Không tìm thấy sản phẩm khớp với \"$rawText\"", isError = true)
            if (sessionState.value.speakBackEnabled) {
                _events.tryEmit(PosUiEvent.SpeakText("Không tìm thấy sản phẩm phù hợp"))
            }
            return
        }

        val best = scored.first().first
        addToCart(best, qty = qty, silent = true)
        sessionState.update {
            it.copy(
                voiceStatus = "Đã nhận diện: \"$rawText\" → ${best.name} (x$qty)",
                voiceAlternatives = scored.drop(1).take(3).map { pair -> pair.first },
                voiceLastQty = qty
            )
        }
        emitMessage("AI đã thêm $qty × ${best.name}")
        if (sessionState.value.speakBackEnabled) {
            _events.tryEmit(PosUiEvent.SpeakText("Đã thêm $qty ${best.name}"))
        }
    }

    // Inventory Actions
    fun setInventorySubTab(sub: InventorySubTab) {
        sessionState.update { it.copy(inventorySubTab = sub) }
    }

    fun setInvSearchQuery(query: String) {
        sessionState.update { it.copy(invSearchQuery = query) }
    }

    fun setInvCategory(category: String) {
        sessionState.update { it.copy(invSelectedCategory = category) }
    }

    fun setInvGroupByCategory(enabled: Boolean) {
        sessionState.update { it.copy(invGroupByCategory = enabled) }
    }

    fun setAuditCategoryFilter(category: String) {
        sessionState.update { it.copy(auditCategoryFilter = category) }
    }

    fun setLogTypeFilter(type: String) {
        sessionState.update { it.copy(logTypeFilter = type) }
    }

    fun saveProduct(
        existingId: String?,
        name: String,
        category: String,
        sku: String,
        cost: Long,
        price: Long,
        stock: Int
    ) {
        viewModelScope.launch {
            repository.saveProduct(existingId, name, category, sku, cost, price, stock)
            emitMessage(if (existingId != null) "Đã cập nhật thông tin sản phẩm!" else "Đã thêm \"$name\" vào kho!")
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            emitMessage("Đã xóa \"${product.name}\"")
        }
    }

    fun quickImport(productId: String, qty: Int, note: String) {
        viewModelScope.launch {
            val updated = repository.quickImport(productId, qty, note)
            if (updated != null) {
                emitMessage("Đã nhập +$qty \"${updated.name}\" (Tồn mới: ${updated.stock})")
            }
        }
    }

    fun saveStockAudit(actualCounts: Map<String, Int>, staffName: String, reason: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val res = repository.saveStockAudit(actualCounts, staffName, reason)
            res.onSuccess { count ->
                if (count == 0) {
                    emitMessage("Tồn thực tế khớp 100% với sổ sách, không có thất thoát!")
                } else {
                    emitMessage("Đã chốt phiếu kiểm kho và ghi vết $count mặt hàng chênh lệch!")
                    onSuccess()
                }
            }.onFailure { err ->
                emitMessage(err.message ?: "Lỗi kiểm kho", isError = true)
            }
        }
    }

    // Orders & Debt Actions
    fun setOrderSubTab(sub: OrderSubTab) {
        sessionState.update { it.copy(orderSubTab = sub) }
    }

    fun setOrderSearchQuery(query: String) {
        sessionState.update { it.copy(orderSearchQuery = query) }
    }

    fun openInvoiceModal(orderId: String?) {
        sessionState.update { it.copy(viewedInvoiceOrderId = orderId) }
    }

    fun openDebtModal(orderId: String?) {
        sessionState.update { it.copy(debtModalOrderId = orderId) }
    }

    fun openEditDebtOrder(orderId: String?) {
        sessionState.update { it.copy(editDebtOrderId = orderId) }
    }

    fun submitDebtPayment(orderId: String, amount: Long) {
        viewModelScope.launch {
            val res = repository.payDebt(orderId, amount)
            res.onSuccess { updated ->
                sessionState.update { it.copy(debtModalOrderId = null) }
                val msg = if (updated.debt == 0L) {
                    "Đã tất toán sạch công nợ đơn ${updated.id}!"
                } else {
                    "Đã thu ${Formatters.formatVnd(amount)}, còn nợ ${Formatters.formatVnd(updated.debt)}"
                }
                emitMessage(msg)
            }.onFailure { err ->
                emitMessage(err.message ?: "Vui lòng nhập số tiền hợp lệ!", isError = true)
            }
        }
    }

    fun saveEditedDebtOrder(
        orderId: String,
        newItems: List<OrderItem>,
        customerName: String,
        customerPhone: String,
        discount: Long,
        extraFee: Long,
        paid: Long
    ) {
        viewModelScope.launch {
            val res = repository.saveEditedDebtOrder(orderId, newItems, customerName, customerPhone, discount, extraFee, paid)
            res.onSuccess { updated ->
                sessionState.update { it.copy(editDebtOrderId = null) }
                emitMessage("Đã cập nhật đơn ${updated.id} và tính lại công nợ.")
            }.onFailure { err ->
                emitMessage(err.message ?: "Không thể cập nhật đơn", isError = true)
            }
        }
    }

    // Settings & Backup
    fun saveStoreInfo(info: StoreInfo) {
        viewModelScope.launch {
            repository.saveStoreInfo(
                info.copy(
                    name = info.name.trim().ifBlank { DefaultSeedData.defaultStore.name },
                    phone = info.phone.trim().ifBlank { DefaultSeedData.defaultStore.phone },
                    address = info.address.trim().ifBlank { DefaultSeedData.defaultStore.address },
                    footer = info.footer.trim().ifBlank { DefaultSeedData.defaultStore.footer }
                )
            )
            emitMessage("Đã lưu thông tin cửa hàng thành công!")
        }
    }

    suspend fun getBackupJson(): String = repository.exportBackupJson()

    fun restoreFromJson(json: String) {
        viewModelScope.launch {
            repository.importBackupJson(json)
                .onSuccess { emitMessage("Khôi phục dữ liệu từ file JSON thành công!") }
                .onFailure { emitMessage("File JSON không hợp lệ hoặc bị lỗi!", isError = true) }
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetDemoData()
            emitMessage("Đã khôi phục dữ liệu mẫu ban đầu của Tuấn Thiện LK!")
        }
    }

    fun notifyMessage(message: String, isError: Boolean = false) {
        emitMessage(message, isError)
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PosViewModel(application) as T
        }
    }
}
