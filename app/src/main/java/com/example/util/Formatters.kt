package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.Order
import com.example.data.model.StoreInfo
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val vndFormatter: DecimalFormat by lazy {
        val symbols = DecimalFormatSymbols(Locale("vi", "VN")).apply {
            groupingSeparator = '.'
        }
        DecimalFormat("#,###", symbols)
    }

    private val dateTimeFormatter by lazy {
        SimpleDateFormat("HH:mm dd/MM/yyyy", Locale("vi", "VN"))
    }

    private val dayKeyFormatter by lazy {
        SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN"))
    }

    fun formatVnd(amount: Long): String = "${vndFormatter.format(amount)} đ"

    fun formatDateTime(millis: Long): String = dateTimeFormatter.format(Date(millis))

    fun dayKey(millis: Long): String = dayKeyFormatter.format(Date(millis))

    fun normalizeVn(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase(Locale("vi", "VN")), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace('đ', 'd')
            .trim()
    }

    fun extractVietnameseQuantity(rawText: String): Int {
        val digitMatch = Regex("\\b(\\d+)\\b").find(rawText)
        if (digitMatch != null) {
            return (digitMatch.groupValues[1].toIntOrNull() ?: 1).coerceAtLeast(1)
        }
        val norm = normalizeVn(rawText)
        val wordMap = mapOf(
            "mot" to 1, "hai" to 2, "ba" to 3, "bon" to 4, "tu" to 4,
            "nam" to 5, "sau" to 6, "bay" to 7, "tam" to 8, "chin" to 9, "muoi" to 10
        )
        for ((word, qty) in wordMap) {
            if (Regex("\\b$word\\b").containsMatchIn(norm)) {
                return qty
            }
        }
        return 1
    }

    fun buildInvoicePlainText(order: Order, storeInfo: StoreInfo): String {
        val lines = mutableListOf(
            "HÓA ĐƠN ${storeInfo.name.uppercase(Locale("vi", "VN"))}",
            "${storeInfo.address} | ĐT: ${storeInfo.phone}",
            "Mã đơn: ${order.id} • ${formatDateTime(order.createdAtMillis)}",
            "Khách hàng: ${order.customerName}" +
                if (order.customerPhone.isNotBlank()) " - ${order.customerPhone}" else "",
            "------------------------"
        )
        order.items.forEach { item ->
            lines.add("• ${item.name} x${item.qty}: ${formatVnd(item.price * item.qty)}")
        }
        lines.add("------------------------")
        if (order.discount > 0) lines.add("Giảm giá: -${formatVnd(order.discount)}")
        if (order.extraFee > 0) lines.add("Phụ phí / Công lắp: +${formatVnd(order.extraFee)}")
        lines.add("TỔNG CỘNG: ${formatVnd(order.total)}")
        lines.add("Đã trả: ${formatVnd(order.paid)}")
        if (order.debt > 0) lines.add("CÒN NỢ: ${formatVnd(order.debt)}")
        lines.add(storeInfo.footer)
        return lines.joinToString("\n")
    }
}

object InvoicePngHelper {
    fun renderInvoiceBitmap(order: Order, storeInfo: StoreInfo): Bitmap {
        val width = 800
        val headerHeight = 194f
        val footerLines = if (storeInfo.footer.length > 46) 2 else 1
        val height = 560 + order.items.size * 86 +
            (if (order.discount > 0) 44 else 0) +
            (if (order.extraFee > 0) 44 else 0) +
            (if (order.debt > 0) 50 else 0) +
            (if (footerLines > 1) 28 else 0)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), headerHeight,
                Color.parseColor("#1E3A8A"),
                Color.parseColor("#2563EB"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), headerHeight, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(storeInfo.name.uppercase(Locale("vi", "VN")), width / 2f, 64f, titlePaint)

        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EFF6FF")
            textSize = 23f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${storeInfo.address} • ĐT: ${storeInfo.phone}", width / 2f, 108f, subHeaderPaint)

        val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDE047")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("HÓA ĐƠN BÁN HÀNG • ${order.id}", width / 2f, 158f, codePaint)

        var y = 244f
        val customerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val customerLine = "Khách hàng: ${order.customerName}" +
            if (order.customerPhone.isNotBlank()) " (${order.customerPhone})" else ""
        val clippedCustomer = if (customerLine.length > 44) customerLine.take(41) + "..." else customerLine
        canvas.drawText(clippedCustomer, 40f, y, customerPaint)

        y += 38f
        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        canvas.drawText("Thời gian: ${Formatters.formatDateTime(order.createdAtMillis)}", 40f, y, timePaint)

        y += 28f
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            strokeWidth = 2.5f
            style = Paint.Style.STROKE
            pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
        }
        canvas.drawLine(40f, y, width - 40f, y, dashPaint)

        y += 46f
        val itemTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val rightBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        val unitPricePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }

        order.items.forEach { item ->
            val title = if (item.name.length > 28) item.name.take(26) + "..." else item.name
            canvas.drawText("$title (x${item.qty})", 40f, y, itemTitlePaint)
            canvas.drawText(Formatters.formatVnd(item.price * item.qty), width - 40f, y, rightBoldPaint)
            y += 32f
            canvas.drawText("Đơn giá: ${Formatters.formatVnd(item.price)}", 40f, y, unitPricePaint)
            y += 54f
        }

        canvas.drawLine(40f, y - 14f, width - 40f, y - 14f, dashPaint)
        y += 32f

        val summaryLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 25f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        if (order.discount > 0) {
            val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#059669")
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            discPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("Ưu đãi / Giảm giá:", 40f, y, discPaint)
            discPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("-${Formatters.formatVnd(order.discount)}", width - 40f, y, discPaint)
            y += 42f
        }

        if (order.extraFee > 0) {
            summaryLabelPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("Phụ phí / Công lắp:", 40f, y, summaryLabelPaint)
            summaryLabelPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("+${Formatters.formatVnd(order.extraFee)}", width - 40f, y, summaryLabelPaint)
            y += 42f
        }

        val totalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D4ED8")
            textSize = 33f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        totalPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("TỔNG THANH TOÁN:", 40f, y, totalPaint)
        totalPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(Formatters.formatVnd(order.total), width - 40f, y, totalPaint)
        y += 46f

        summaryLabelPaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Khách đã thanh toán:", 40f, y, summaryLabelPaint)
        summaryLabelPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(Formatters.formatVnd(order.paid), width - 40f, y, summaryLabelPaint)
        y += 44f

        if (order.debt > 0) {
            val debtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#DC2626")
                textSize = 28f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            debtPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("CÒN NỢ LẠI:", 40f, y, debtPaint)
            debtPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(Formatters.formatVnd(order.debt), width - 40f, y, debtPaint)
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC)
            textAlign = Paint.Align.CENTER
        }
        val footer = storeInfo.footer.trim()
        if (footer.length <= 46) {
            canvas.drawText(footer, width / 2f, height - 32f, footerPaint)
        } else {
            val splitIdx = footer.lastIndexOf(' ', 46).let { if (it > 10) it else 46 }
            val line1 = footer.substring(0, splitIdx).trim()
            val line2 = footer.substring(splitIdx).trim().let {
                if (it.length > 48) it.take(45) + "..." else it
            }
            canvas.drawText(line1, width / 2f, height - 56f, footerPaint)
            canvas.drawText(line2, width / 2f, height - 26f, footerPaint)
        }

        return bitmap
    }

    fun shareInvoicePng(context: Context, order: Order, storeInfo: StoreInfo) {
        val bitmap = renderInvoiceBitmap(order, storeInfo)
        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val file = File(dir, "HoaDon_${order.id}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, Formatters.buildInvoicePlainText(order, storeInfo))
            putExtra(Intent.EXTRA_SUBJECT, "Hóa đơn ${order.id} - ${storeInfo.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Chia sẻ hóa đơn qua Zalo / Messenger"))
    }

    fun saveInvoicePngToGallery(context: Context, order: Order, storeInfo: StoreInfo): Boolean {
        return runCatching {
            val bitmap = renderInvoiceBitmap(order, storeInfo)
            val fileName = "HoaDon_${order.id}_${System.currentTimeMillis() % 10000}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SAVERPos")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        }.getOrDefault(false)
    }
}
