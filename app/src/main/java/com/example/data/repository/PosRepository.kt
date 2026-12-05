package com.example.data.repository

import android.content.Context
import com.example.data.local.PosDao
import com.example.data.local.PosJsonMapper
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.BackupPayload
import com.example.data.model.DefaultSeedData
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.Product
import com.example.data.model.StockLog
import com.example.data.model.StockLogTypes
import com.example.data.model.StoreInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class PosRepository(
    private val dao: PosDao,
    context: Context
) {
    private val prefs = context.getSharedPreferences("saver_pos_prefs", Context.MODE_PRIVATE)
    private val backupAdapter = PosJsonMapper.moshi.adapter(BackupPayload::class.java)

    val products: Flow<List<Product>> = dao.observeProducts().map { list -> list.map { it.toDomain() } }
    val orders: Flow<List<Order>> = dao.observeOrders().map { list -> list.map { it.toDomain() } }
    val stockLogs: Flow<List<StockLog>> = dao.observeStockLogs().map { list -> list.map { it.toDomain() } }
    val storeInfo: Flow<StoreInfo> = dao.observeStoreSettings().map { it?.toDomain() ?: DefaultSeedData.defaultStore }

    fun isLoggedIn(): Boolean = prefs.getBoolean("is_logged_in", false)

    fun setLoggedIn(value: Boolean) {
        prefs.edit().putBoolean("is_logged_in", value).apply()
    }

    suspend fun ensureSeeded() {
        val existingProducts = dao.getAllProductsOnce()
        val existingSettings = dao.getStoreSettingsOnce()
        if (existingProducts.isEmpty() && existingSettings == null) {
            seedDefaultData()
        } else if (existingSettings == null) {
            dao.upsertStoreSettings(DefaultSeedData.defaultStore.toEntity())
        }
    }

    private suspend fun seedDefaultData() {
        val now = System.currentTimeMillis()
        dao.replaceAllData(
            settings = DefaultSeedData.defaultStore.toEntity(),
            products = DefaultSeedData.defaultProducts.map { it.toEntity() },
            orders = DefaultSeedData.createDefaultOrders(now).map { it.toEntity() },
            logs = listOf(DefaultSeedData.createInitialStockLog(now).toEntity())
        )
    }

    suspend fun resetDemoData() {
        seedDefaultData()
    }

    suspend fun saveStoreInfo(info: StoreInfo) {
        dao.upsertStoreSettings(info.toEntity())
    }

    private suspend fun appendLog(
        type: String,
        productName: String,
        change: Int,
        before: Int,
        after: Int,
        note: String
    ) {
        val log = StockLog(
            id = "log-${System.currentTimeMillis()}-${UUID.randomUUID().toString().take(4)}",
            timeMillis = System.currentTimeMillis(),
            type = type,
            productName = productName,
            change = change,
            before = before,
            after = after,
            note = note
        )
        dao.insertStockLog(log.toEntity())
    }

    suspend fun saveProduct(
        existingId: String?,
        name: String,
        category: String,
        sku: String,
        cost: Long,
        price: Long,
        stock: Int
    ) {
        val cleanCategory = category.trim().ifBlank { "Khác" }
        val cleanSku = sku.trim().uppercase().ifBlank {
            "LK-${(System.currentTimeMillis() % 10_000).toString().padStart(4, '0')}"
        }

        if (existingId != null) {
            val old = dao.getProductById(existingId)?.toDomain()
            val updated = Product(
                id = existingId,
                sku = cleanSku,
                name = name.trim(),
                category = cleanCategory,
                cost = cost.coerceAtLeast(0L),
                price = price.coerceAtLeast(0L),
                stock = stock.coerceAtLeast(0)
            )
            dao.upsertProduct(updated.toEntity())
            if (old != null && old.stock != updated.stock) {
                appendLog(
                    type = StockLogTypes.AUDIT,
                    productName = updated.name,
                    change = updated.stock - old.stock,
                    before = old.stock,
                    after = updated.stock,
                    note = "Sửa trực tiếp tồn kho trong danh mục"
                )
            }
        } else {
            val created = Product(
                id = "p-${System.currentTimeMillis()}",
                sku = cleanSku,
                name = name.trim(),
                category = cleanCategory,
                cost = cost.coerceAtLeast(0L),
                price = price.coerceAtLeast(0L),
                stock = stock.coerceAtLeast(0)
            )
            dao.upsertProduct(created.toEntity())
            appendLog(
                type = StockLogTypes.IMPORT,
                productName = created.name,
                change = created.stock,
                before = 0,
                after = created.stock,
                note = "Thêm mã sản phẩm mới vào kho"
            )
        }
    }

    suspend fun deleteProduct(product: Product) {
        dao.deleteProductById(product.id)
        appendLog(
            type = StockLogTypes.AUDIT,
            productName = product.name,
            change = -product.stock,
            before = product.stock,
            after = 0,
            note = "Xóa sản phẩm khỏi danh mục"
        )
    }

    suspend fun quickImport(productId: String, addQty: Int, note: String): Product? {
        val prod = dao.getProductById(productId)?.toDomain() ?: return null
        val qty = addQty.coerceAtLeast(1)
        val updated = prod.copy(stock = prod.stock + qty)
        dao.upsertProduct(updated.toEntity())
        appendLog(
            type = StockLogTypes.IMPORT,
            productName = prod.name,
            change = qty,
            before = prod.stock,
            after = updated.stock,
            note = note.trim().ifBlank { "Nhập bổ sung hàng vào kho" }
        )
        return updated
    }

    suspend fun saveStockAudit(
        actualCounts: Map<String, Int>,
        staffName: String,
        reason: String
    ): Result<Int> {
        val currentProducts = dao.getAllProductsOnce().map { it.toDomain() }
        val changed = mutableListOf<Pair<Product, Int>>()
        for (prod in currentProducts) {
            val actual = actualCounts[prod.id] ?: continue
            if (actual != prod.stock) {
                changed.add(prod to actual.coerceAtLeast(0))
            }
        }
        if (changed.isEmpty()) return Result.success(0)
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("Vui lòng nhập lý do điều chỉnh khi có lệch kho"))
        }
        val staff = staffName.trim().ifBlank { "Nhân viên kho" }
        for ((prod, actual) in changed) {
            dao.upsertProduct(prod.copy(stock = actual).toEntity())
            appendLog(
                type = StockLogTypes.AUDIT,
                productName = prod.name,
                change = actual - prod.stock,
                before = prod.stock,
                after = actual,
                note = "Kiểm kho ($staff): ${reason.trim()}"
            )
        }
        return Result.success(changed.size)
    }

    suspend fun checkoutOrder(
        cartItems: List<OrderItem>,
        customerName: String,
        customerPhone: String,
        discount: Long,
        extraFee: Long,
        comboName: String,
        paid: Long
    ): Result<Order> {
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalArgumentException("Giỏ hàng đang trống"))
        }

        val currentProducts = dao.getAllProductsOnce().associateBy { it.id }
        for (item in cartItems) {
            val prod = currentProducts[item.productId]
            if (prod == null || prod.stock < item.qty) {
                return Result.failure(IllegalStateException("Mặt hàng \"${item.name}\" không đủ tồn kho!"))
            }
        }

        val subtotal = cartItems.sumOf { it.price * it.qty }
        val total = (subtotal - discount.coerceAtLeast(0L) + extraFee.coerceAtLeast(0L)).coerceAtLeast(0L)
        val safePaid = paid.coerceIn(0L, total)
        val debt = (total - safePaid).coerceAtLeast(0L)
        val cleanName = customerName.trim().ifBlank { "Khách lẻ" }
        val cleanPhone = customerPhone.trim()
        val orderId = "DH-${(System.currentTimeMillis() % 1_000_000).toString().padStart(6, '0')}"

        val newOrder = Order(
            id = orderId,
            createdAtMillis = System.currentTimeMillis(),
            customerName = cleanName,
            customerPhone = cleanPhone,
            items = cartItems,
            subtotal = subtotal,
            discount = discount.coerceAtLeast(0L),
            extraFee = extraFee.coerceAtLeast(0L),
            comboName = comboName,
            total = total,
            paid = safePaid,
            debt = debt
        )

        for (item in cartItems) {
            val prod = currentProducts[item.productId]!!.toDomain()
            val after = prod.stock - item.qty
            dao.upsertProduct(prod.copy(stock = after).toEntity())
            appendLog(
                type = StockLogTypes.SALE,
                productName = prod.name,
                change = -item.qty,
                before = prod.stock,
                after = after,
                note = "Xuất bán đơn $orderId ($cleanName)"
            )
        }
        dao.upsertOrder(newOrder.toEntity())
        return Result.success(newOrder)
    }

    suspend fun payDebt(orderId: String, payAmount: Long): Result<Order> {
        val order = dao.getOrderById(orderId)?.toDomain()
            ?: return Result.failure(IllegalArgumentException("Không tìm thấy đơn hàng"))
        if (payAmount <= 0L) {
            return Result.failure(IllegalArgumentException("Số tiền thu phải lớn hơn 0"))
        }
        val actualPay = payAmount.coerceAtMost(order.debt)
        val newPaid = order.paid + actualPay
        val newDebt = (order.total - newPaid).coerceAtLeast(0L)
        val updated = order.copy(paid = newPaid, debt = newDebt)
        dao.upsertOrder(updated.toEntity())
        return Result.success(updated)
    }

    suspend fun saveEditedDebtOrder(
        orderId: String,
        newItems: List<OrderItem>,
        customerName: String,
        customerPhone: String,
        discount: Long,
        extraFee: Long,
        paid: Long
    ): Result<Order> {
        val oldOrder = dao.getOrderById(orderId)?.toDomain()
            ?: return Result.failure(IllegalArgumentException("Không tìm thấy đơn hàng"))
        if (newItems.isEmpty()) {
            return Result.failure(IllegalArgumentException("Đơn hàng phải có ít nhất 1 sản phẩm"))
        }

        val currentProducts = dao.getAllProductsOnce().associateBy { it.id }
        val newQtyById = newItems.groupBy { it.productId }.mapValues { (_, list) -> list.sumOf { it.qty } }
        val oldQtyById = oldOrder.items.groupBy { it.productId }.mapValues { (_, list) -> list.sumOf { it.qty } }
        val allIds = (newQtyById.keys + oldQtyById.keys).toSet()

        for (id in allIds) {
            val prod = currentProducts[id]
            val delta = (newQtyById[id] ?: 0) - (oldQtyById[id] ?: 0)
            if (delta > 0 && (prod == null || prod.stock < delta)) {
                return Result.failure(
                    IllegalStateException("Không đủ tồn kho cho ${prod?.name ?: "sản phẩm"} (cần thêm $delta)")
                )
            }
        }

        for (id in allIds) {
            val prod = currentProducts[id]?.toDomain() ?: continue
            val delta = (newQtyById[id] ?: 0) - (oldQtyById[id] ?: 0)
            if (delta != 0) {
                val after = prod.stock - delta
                dao.upsertProduct(prod.copy(stock = after).toEntity())
                appendLog(
                    type = if (delta > 0) StockLogTypes.SALE else StockLogTypes.IMPORT,
                    productName = prod.name,
                    change = -delta,
                    before = prod.stock,
                    after = after,
                    note = "Điều chỉnh sản phẩm đơn $orderId trong sổ công nợ"
                )
            }
        }

        val subtotal = newItems.sumOf { it.price * it.qty }
        val safeDiscount = discount.coerceAtLeast(0L)
        val safeExtra = extraFee.coerceAtLeast(0L)
        val newTotal = (subtotal - safeDiscount + safeExtra).coerceAtLeast(0L)
        val safePaid = paid.coerceIn(0L, newTotal)
        val newDebt = (newTotal - safePaid).coerceAtLeast(0L)

        val updated = oldOrder.copy(
            customerName = customerName.trim().ifBlank { "Khách lẻ" },
            customerPhone = customerPhone.trim(),
            items = newItems,
            subtotal = subtotal,
            discount = safeDiscount,
            extraFee = safeExtra,
            total = newTotal,
            paid = safePaid,
            debt = newDebt
        )
        dao.upsertOrder(updated.toEntity())
        return Result.success(updated)
    }

    suspend fun exportBackupJson(): String {
        val payload = BackupPayload(
            storeInfo = dao.getStoreSettingsOnce()?.toDomain() ?: DefaultSeedData.defaultStore,
            products = dao.getAllProductsOnce().map { it.toDomain() },
            orders = dao.getAllOrdersOnce().map { it.toDomain() },
            stockLogs = dao.getAllLogsOnce().map { it.toDomain() }
        )
        return backupAdapter.indent("  ").toJson(payload)
    }

    suspend fun importBackupJson(json: String): Result<Unit> = runCatching {
        val payload = backupAdapter.fromJson(json)
            ?: throw IllegalArgumentException("Tệp JSON không hợp lệ")
        dao.replaceAllData(
            settings = payload.storeInfo.toEntity(),
            products = payload.products.map { it.toEntity() },
            orders = payload.orders.map { it.toEntity() },
            logs = payload.stockLogs.map { it.toEntity() }
        )
    }
}
