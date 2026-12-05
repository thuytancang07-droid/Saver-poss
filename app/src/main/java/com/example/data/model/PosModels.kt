package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StoreInfo(
    val name: String = "Tuấn Thiện LK",
    val phone: String = "0353177737",
    val address: String = "Tam Thôn Quang Hưng, Ninh Bình",
    val footer: String = "Cảm ơn quý khách đã tin tưởng Tuấn Thiện LK! Bảo hành uy tín - Tận tâm."
)

@JsonClass(generateAdapter = true)
data class Product(
    val id: String,
    val sku: String,
    val name: String,
    val category: String,
    val cost: Long,
    val price: Long,
    val stock: Int
)

@JsonClass(generateAdapter = true)
data class OrderItem(
    val productId: String,
    val name: String,
    val category: String,
    val qty: Int,
    val price: Long,
    val cost: Long
)

@JsonClass(generateAdapter = true)
data class Order(
    val id: String,
    val createdAtMillis: Long,
    val customerName: String,
    val customerPhone: String,
    val items: List<OrderItem>,
    val subtotal: Long,
    val discount: Long,
    val extraFee: Long,
    val comboName: String,
    val total: Long,
    val paid: Long,
    val debt: Long
)

object StockLogTypes {
    const val IMPORT = "IMPORT"
    const val SALE = "SALE"
    const val AUDIT = "AUDIT"
    const val INIT = "INIT"
}

@JsonClass(generateAdapter = true)
data class StockLog(
    val id: String,
    val timeMillis: Long,
    val type: String,
    val productName: String,
    val change: Int,
    val before: Int,
    val after: Int,
    val note: String
)

data class ComboTemplate(
    val id: String,
    val title: String,
    val badge: String,
    val description: String,
    val productIds: List<String>,
    val discount: Long
)

@JsonClass(generateAdapter = true)
data class BackupPayload(
    val app: String = "SAVER-Pos-Android-v2.5",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val storeInfo: StoreInfo,
    val products: List<Product>,
    val orders: List<Order>,
    val stockLogs: List<StockLog>
)

object DefaultSeedData {
    val defaultStore = StoreInfo()

    val defaultProducts = listOf(
        Product("p1", "MH-IP11", "Màn hình iPhone 11 Zin JK", "Màn hình", 420_000, 650_000, 12),
        Product("p2", "MH-IP12P", "Màn hình iPhone 12 Pro OLED", "Màn hình", 1_150_000, 1_550_000, 5),
        Product("p3", "MH-SS-A51", "Màn hình Samsung A51 Oled", "Màn hình", 680_000, 950_000, 7),
        Product("p4", "PIN-IP11", "Pin iPhone 11 Dung lượng cao Pisen", "Pin", 190_000, 320_000, 18),
        Product("p5", "PIN-IPX", "Pin iPhone X / XS Chuẩn EU", "Pin", 165_000, 280_000, 4),
        Product("p6", "PIN-IP13PM", "Pin iPhone 13 Pro Max Zin", "Pin", 280_000, 450_000, 9),
        Product("p7", "PK-SAC20W", "Củ sạc nhanh PD 20W Type-C", "Phụ kiện", 95_000, 180_000, 25),
        Product("p8", "PK-CAP-C2L", "Cáp sạc nhanh Type-C to Lightning", "Phụ kiện", 55_000, 120_000, 30),
        Product("p9", "PK-TAINGHE", "Tai nghe Bluetooth Pro 2", "Phụ kiện", 180_000, 320_000, 8),
        Product("p10", "OL-MAGSAFE", "Ốp lưng trong suốt MagSafe iPhone", "Ốp lưng", 25_000, 70_000, 35),
        Product("p11", "OL-SILICON", "Ốp lưng Silicon chống sốc", "Ốp lưng", 20_000, 60_000, 40),
        Product("p12", "KL-KINGKONG", "Kính cường lực KingKong Full màn", "Kính", 18_000, 60_000, 50),
        Product("p13", "KL-CHONGNHIN", "Kính cường lực chống nhìn trộm", "Kính", 28_000, 85_000, 4)
    )

    val comboTemplates = listOf(
        ComboTemplate(
            id = "cb1",
            title = "Combo Thay Màn + Cường Lực",
            badge = "Bán chạy #1",
            description = "Tặng kèm cường lực Full màn bảo vệ ngay khi thay màn hình mới.",
            productIds = listOf("p1", "p12"),
            discount = 40_000
        ),
        ComboTemplate(
            id = "cb2",
            title = "Combo Sạc Nhanh Trọn Bộ 20W",
            badge = "Tăng lãi cao",
            description = "Củ sạc nhanh PD 20W + Cáp sạc nhanh bền bỉ, tiết kiệm 30.000đ.",
            productIds = listOf("p7", "p8"),
            discount = 30_000
        ),
        ComboTemplate(
            id = "cb3",
            title = "Combo Thay Pin + Ốp Bảo Vệ",
            badge = "Dễ chốt đơn",
            description = "Thay pin mới dung lượng cao kèm ốp lưng MagSafe chống sốc.",
            productIds = listOf("p4", "p10"),
            discount = 30_000
        )
    )

    fun createDefaultOrders(nowMillis: Long = System.currentTimeMillis()): List<Order> = listOf(
        Order(
            id = "DH-260101",
            createdAtMillis = nowMillis - 3_600_000L * 3,
            customerName = "Anh Minh (Thợ sửa)",
            customerPhone = "0912345678",
            items = listOf(
                OrderItem("p1", "Màn hình iPhone 11 Zin JK", "Màn hình", 1, 650_000, 420_000),
                OrderItem("p12", "Kính cường lực KingKong Full màn", "Kính", 2, 60_000, 18_000)
            ),
            subtotal = 770_000,
            discount = 40_000,
            extraFee = 0,
            comboName = "Combo Thay Màn + Cường Lực",
            total = 730_000,
            paid = 730_000,
            debt = 0
        ),
        Order(
            id = "DH-260102",
            createdAtMillis = nowMillis - 86_400_000L * 4,
            customerName = "Chị Lan Quang Hưng",
            customerPhone = "0988654321",
            items = listOf(
                OrderItem("p4", "Pin iPhone 11 Dung lượng cao Pisen", "Pin", 1, 320_000, 190_000),
                OrderItem("p7", "Củ sạc nhanh PD 20W Type-C", "Phụ kiện", 1, 180_000, 95_000)
            ),
            subtotal = 500_000,
            discount = 0,
            extraFee = 0,
            comboName = "",
            total = 500_000,
            paid = 200_000,
            debt = 300_000
        )
    )

    fun createInitialStockLog(nowMillis: Long = System.currentTimeMillis()): StockLog = StockLog(
        id = "log-init",
        timeMillis = nowMillis,
        type = StockLogTypes.INIT,
        productName = "Khởi tạo danh mục linh kiện ban đầu",
        change = 0,
        before = 0,
        after = defaultProducts.sumOf { it.stock },
        note = "Thiết lập kho chuẩn Tuấn Thiện LK"
    )
}
