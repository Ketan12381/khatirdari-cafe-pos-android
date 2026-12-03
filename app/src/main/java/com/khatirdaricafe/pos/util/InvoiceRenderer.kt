package com.khatirdaricafe.pos.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import com.khatirdaricafe.pos.R
import com.khatirdaricafe.pos.data.entity.InvoiceEntity
import com.khatirdaricafe.pos.model.InvoiceItem

/**
 * Renders high-resolution (1728px wide, 3x thermal 576px) 4K-sharp invoice bitmaps
 * so both on-screen previews and A4/thermal prints have razor-sharp text and logo.
 */
object InvoiceRenderer {
    private const val BASE_WIDTH = 576f
    private const val SCALE = 3f
    private const val WIDTH = 1728 // 576 * 3
    private const val MARGIN = 24f

    fun render(context: Context, invoice: InvoiceEntity, items: List<InvoiceItem>): Bitmap {
        val lineHeight = 22f
        val headerHeight = 330f
        val itemsHeight = items.size * (lineHeight + 8f) + 60f
        val footerHeight = 200f
        val totalBaseHeight = headerHeight + itemsHeight + footerHeight
        val totalPixelHeight = (totalBaseHeight * SCALE).toInt()

        val bitmap = Bitmap.createBitmap(WIDTH, totalPixelHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        // Draw logo at native full 3x pixel resolution BEFORE scaling canvas
        var y = MARGIN
        val logoBaseSize = 110f
        val logoPixelSize = (logoBaseSize * SCALE).toInt() // 330x330 crisp circular logo
        try {
            val opts = BitmapFactory.Options().apply {
                inScaled = false
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val rawLogo = BitmapFactory.decodeResource(
                context.resources,
                R.drawable.khatirdari_logo,
                opts
            )
            if (rawLogo != null) {
                val circularLogo = createCircularBitmap(rawLogo, logoPixelSize)
                val logoLeft = (WIDTH - logoPixelSize) / 2f
                val logoTop = y * SCALE
                val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(circularLogo, logoLeft, logoTop, logoPaint)
                y += logoBaseSize + 10f
                if (!circularLogo.isRecycled) circularLogo.recycle()
                if (!rawLogo.isRecycled) rawLogo.recycle()
            }
        } catch (_: Exception) {
            y += 10f
        }

        // Scale canvas 3x for crisp typography & vector lines
        canvas.save()
        canvas.scale(SCALE, SCALE)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5C0A14")
            textSize = 28f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val taglinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F1916")
            textSize = 13f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        val normalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F1916")
            textSize = 14f
            textAlign = Paint.Align.CENTER
        }
        val leftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F1916")
            textSize = 14f
        }
        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F1916")
            textSize = 14f
            textAlign = Paint.Align.RIGHT
        }
        val boldLeft = Paint(leftPaint).apply { typeface = Typeface.DEFAULT_BOLD }
        val boldRight = Paint(rightPaint).apply { typeface = Typeface.DEFAULT_BOLD }
        val bigBoldLeft = Paint(boldLeft).apply { textSize = 18f }
        val bigBoldRight = Paint(boldRight).apply { textSize = 18f }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F1916")
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            strokeWidth = 2f
        }
        val dashedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GRAY
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(5f, 5f), 0f)
            style = Paint.Style.STROKE
        }

        val cx = BASE_WIDTH / 2f
        val colAmt = BASE_WIDTH - MARGIN

        // ── Cafe Name ──
        canvas.drawText("Khatirdari Cafe", cx, y + 28f, titlePaint)
        y += 36f

        canvas.drawText("A Multi-cuisine Family Restaurant", cx, y + 14f, taglinePaint)
        y += 22f

        canvas.drawLine(MARGIN, y, colAmt, y, linePaint)
        y += 8f

        // ── Address & Phone ──
        canvas.drawText("Sco 18 Huda market, Sector 10a,", cx, y + 14f, normalPaint)
        y += 18f
        canvas.drawText("Near Kadipur petrol pump, GURUGRAM", cx, y + 14f, normalPaint)
        y += 18f
        canvas.drawText("Ph: 9910923764, 8826283979", cx, y + 14f, normalPaint)
        y += 24f

        canvas.drawLine(MARGIN, y, colAmt, y, linePaint)
        y += 12f

        // ── Invoice details ──
        canvas.drawText("Invoice: ${invoice.invoiceNumber}", MARGIN, y + 14f, boldLeft)
        canvas.drawText(invoice.dateTime, colAmt, y + 14f, rightPaint)
        y += 20f
        canvas.drawText("Customer: ${invoice.customerName}", MARGIN, y + 14f, leftPaint)
        y += 18f
        if (invoice.customerPhone.isNotBlank()) {
            canvas.drawText("Phone: ${invoice.customerPhone}", MARGIN, y + 14f, leftPaint)
            y += 18f
        }
        y += 8f

        canvas.drawLine(MARGIN, y, colAmt, y, dashedPaint)
        y += 8f

        // ── Table Header ──
        val colItem = MARGIN
        val colQty = 340f
        val colRate = 420f

        canvas.drawText("Item", colItem, y + 14f, headerPaint)
        canvas.drawText("Qty", colQty, y + 14f, headerPaint)
        canvas.drawText("Rate", colRate, y + 14f, headerPaint)
        val amtHeaderPaint = Paint(headerPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("Amount", colAmt, y + 14f, amtHeaderPaint)
        y += 20f

        canvas.drawLine(MARGIN, y, colAmt, y, dashedPaint)
        y += 8f

        // ── Item rows ──
        val itemNamePaint = Paint(leftPaint).apply { textSize = 13f }
        val itemQtyPaint = Paint(leftPaint).apply {
            textSize = 13f; textAlign = Paint.Align.CENTER
        }
        val itemRatePaint = Paint(leftPaint).apply {
            textSize = 13f; textAlign = Paint.Align.CENTER
        }
        val itemAmtPaint = Paint(rightPaint).apply { textSize = 13f }

        for (item in items) {
            val displayName =
                if (item.variant != null) "${item.name} (${item.variant})" else item.name
            val maxNameWidth = colQty - colItem - 10f
            val truncated = truncateText(displayName, itemNamePaint, maxNameWidth)
            canvas.drawText(truncated, colItem, y + 14f, itemNamePaint)
            canvas.drawText("${item.quantity}", colQty + 20f, y + 14f, itemQtyPaint)
            canvas.drawText("\u20B9${item.rate}", colRate + 20f, y + 14f, itemRatePaint)
            canvas.drawText("\u20B9${item.amount}", colAmt, y + 14f, itemAmtPaint)
            y += lineHeight + 4f
        }

        y += 4f
        canvas.drawLine(MARGIN, y, colAmt, y, dashedPaint)
        y += 12f

        // ── Subtotal ──
        canvas.drawText("Subtotal:", MARGIN, y + 14f, boldLeft)
        canvas.drawText("\u20B9${invoice.subtotal.toInt()}", colAmt, y + 14f, boldRight)
        y += 22f

        // ── Discount ──
        if (invoice.discountValue > 0) {
            val discLabel = when (invoice.discountType) {
                "PERCENT" -> "Discount (${invoice.discountValue.toInt()}%):"
                else -> "Discount:"
            }
            val discAmount = when (invoice.discountType) {
                "PERCENT" -> (invoice.subtotal * invoice.discountValue / 100.0).toInt()
                else -> invoice.discountValue.toInt()
            }
            canvas.drawText(discLabel, MARGIN, y + 14f, leftPaint)
            canvas.drawText("-\u20B9$discAmount", colAmt, y + 14f, rightPaint)
            y += 22f
        }

        canvas.drawLine(MARGIN, y, colAmt, y, linePaint)
        y += 12f

        // ── Final Total ──
        canvas.drawText("TOTAL:", MARGIN, y + 18f, bigBoldLeft)
        canvas.drawText("\u20B9${invoice.finalAmount.toInt()}", colAmt, y + 18f, bigBoldRight)
        y += 30f

        canvas.drawLine(MARGIN, y, colAmt, y, linePaint)
        y += 20f

        // ── Footer ──
        val thankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5C0A14")
            textSize = 16f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Thank You! Visit Again", cx, y + 16f, thankPaint)
        y += 24f
        val footerNotePaint = Paint(normalPaint).apply { textSize = 11f }
        canvas.drawText(
            "Khatirdari Cafe \u2014 Where Every Guest is Family",
            cx, y + 12f, footerNotePaint
        )

        canvas.restore()

        val finalPixelHeight = ((y + 30f) * SCALE).toInt().coerceAtMost(totalPixelHeight)
        return Bitmap.createBitmap(bitmap, 0, 0, WIDTH, finalPixelHeight)
    }

    /**
     * Creates a high-resolution circular-clipped bitmap with a gold border ring
     * using bilinear filtering and anti-aliasing.
     */
    private fun createCircularBitmap(source: Bitmap, size: Int): Bitmap {
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val dstRect = RectF(0f, 0f, size.toFloat(), size.toFloat())
        val srcRect = Rect(0, 0, source.width, source.height)

        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, maskPaint)

        maskPaint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(source, srcRect, dstRect, maskPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.parseColor("#D4AF37")
            strokeWidth = 3f * SCALE
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - (1.5f * SCALE), borderPaint)

        return output
    }

    private fun truncateText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var truncated = text
        while (truncated.length > 3 && paint.measureText("$truncated...") > maxWidth) {
            truncated = truncated.dropLast(1)
        }
        return "$truncated..."
    }
}
