package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PosDao {
    // Products
    @Query("SELECT * FROM products ORDER BY rowid DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products")
    suspend fun getAllProductsOnce(): List<ProductEntity>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProducts(products: List<ProductEntity>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: String)

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    // Orders
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    suspend fun getAllOrdersOnce(): List<OrderEntity>

    @Query("SELECT * FROM orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrders(orders: List<OrderEntity>)

    @Query("DELETE FROM orders")
    suspend fun clearOrders()

    // Stock Logs
    @Query("SELECT * FROM stock_logs ORDER BY timeMillis DESC LIMIT 500")
    fun observeStockLogs(): Flow<List<StockLogEntity>>

    @Query("SELECT * FROM stock_logs ORDER BY timeMillis DESC LIMIT 500")
    suspend fun getAllLogsOnce(): List<StockLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockLog(log: StockLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockLogs(logs: List<StockLogEntity>)

    @Query("DELETE FROM stock_logs")
    suspend fun clearStockLogs()

    // Store Settings
    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    fun observeStoreSettings(): Flow<StoreSettingsEntity?>

    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    suspend fun getStoreSettingsOnce(): StoreSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoreSettings(settings: StoreSettingsEntity)

    @Transaction
    suspend fun replaceAllData(
        settings: StoreSettingsEntity,
        products: List<ProductEntity>,
        orders: List<OrderEntity>,
        logs: List<StockLogEntity>
    ) {
        clearProducts()
        clearOrders()
        clearStockLogs()
        upsertStoreSettings(settings)
        upsertProducts(products)
        upsertOrders(orders)
        insertStockLogs(logs)
    }
}
