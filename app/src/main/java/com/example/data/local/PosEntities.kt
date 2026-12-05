package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.Order
import com.example.data.model.OrderItem
import com.example.data.model.Product
import com.example.data.model.StockLog
import com.example.data.model.StoreInfo
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val category: String,
    val cost: Long,
    val price: Long,
    val stock: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val createdAtMillis: Long,
    val customerName: String,
    val customerPhone: String,
    val itemsJson: String,
    val subtotal: Long,
    val discount: Long,
    val extraFee: Long,
    val comboName: String,
    val total: Long,
    val paid: Long,
    val debt: Long
)

@Entity(tableName = "stock_logs")
data class StockLogEntity(
    @PrimaryKey val id: String,
    val timeMillis: Long,
    val type: String,
    val productName: String,
    val change: Int,
    val before: Int,
    val after: Int,
    val note: String
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val phone: String,
    val address: String,
    val footer: String
)

object PosJsonMapper {
    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val orderItemListType = Types.newParameterizedType(List::class.java, OrderItem::class.java)
    private val orderItemListAdapter = moshi.adapter<List<OrderItem>>(orderItemListType)

    fun itemsToJson(items: List<OrderItem>): String = orderItemListAdapter.toJson(items)

    fun jsonToItems(json: String): List<OrderItem> =
        runCatching { orderItemListAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
}

class PosConverters {
    @TypeConverter
    fun fromOrderItemList(items: List<OrderItem>): String = PosJsonMapper.itemsToJson(items)

    @TypeConverter
    fun toOrderItemList(json: String): List<OrderItem> = PosJsonMapper.jsonToItems(json)
}

fun ProductEntity.toDomain() = Product(
    id = id, sku = sku, name = name, category = category, cost = cost, price = price, stock = stock
)

fun Product.toEntity() = ProductEntity(
    id = id, sku = sku, name = name, category = category, cost = cost, price = price, stock = stock
)

fun OrderEntity.toDomain() = Order(
    id = id,
    createdAtMillis = createdAtMillis,
    customerName = customerName,
    customerPhone = customerPhone,
    items = PosJsonMapper.jsonToItems(itemsJson),
    subtotal = subtotal,
    discount = discount,
    extraFee = extraFee,
    comboName = comboName,
    total = total,
    paid = paid,
    debt = debt
)

fun Order.toEntity() = OrderEntity(
    id = id,
    createdAtMillis = createdAtMillis,
    customerName = customerName,
    customerPhone = customerPhone,
    itemsJson = PosJsonMapper.itemsToJson(items),
    subtotal = subtotal,
    discount = discount,
    extraFee = extraFee,
    comboName = comboName,
    total = total,
    paid = paid,
    debt = debt
)

fun StockLogEntity.toDomain() = StockLog(
    id = id,
    timeMillis = timeMillis,
    type = type,
    productName = productName,
    change = change,
    before = before,
    after = after,
    note = note
)

fun StockLog.toEntity() = StockLogEntity(
    id = id,
    timeMillis = timeMillis,
    type = type,
    productName = productName,
    change = change,
    before = before,
    after = after,
    note = note
)

fun StoreSettingsEntity.toDomain() = StoreInfo(
    name = name, phone = phone, address = address, footer = footer
)

fun StoreInfo.toEntity() = StoreSettingsEntity(
    id = 1, name = name, phone = phone, address = address, footer = footer
)
