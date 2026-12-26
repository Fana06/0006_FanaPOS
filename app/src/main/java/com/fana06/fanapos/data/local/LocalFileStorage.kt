package com.fana06.fanapos.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import com.fana06.fanapos.data.model.TransaksiDetailDto
import com.fana06.fanapos.utils.Formatters
import java.io.File
import java.io.FileOutputStream

/**
 * Handles local device storage for product images and PDF transaction receipts (REQ-12, SRS 4.2).
 */
object LocalFileStorage {

    /**
     * Copies a picked image URI into app-internal storage so its local path stays valid.
     */
    fun saveProductImage(context: Context, sourceUri: Uri): Result<String> = runCatching {
        val dir = File(context.filesDir, "product_images").apply {
            if (!exists()) mkdirs()
        }
        val fileName = "produk_${System.currentTimeMillis()}.jpg"
        val destFile = File(dir, fileName)

        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        } ?: error("Gagal membaca berkas gambar yang dipilih")

        destFile.absolutePath
    }

    /**
     * Generates a PDF receipt for a completed transaction and stores it locally (REQ-12).
     */
    fun generateReceiptPdf(context: Context, trx: TransaksiDetailDto): Result<File> = runCatching {
        val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val receiptsDir = File(baseDir, "receipts").apply {
            if (!exists()) mkdirs()
        }

        val safeCode = trx.kodeTransaksi.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val pdfFile = File(receiptsDir, "Nota_$safeCode.pdf")

        val pageWidth = 360
        val lineHeight = 16
        val estimatedHeight = (320 + (trx.items.size * 36)).coerceAtLeast(440)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, estimatedHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }
        val labelPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.MONOSPACE
        }
        val boldPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val linePaint = Paint().apply {
            color = Color.GRAY
            strokeWidth = 1f
        }

        var y = 28f
        val margin = 20f
        val rightX = pageWidth - margin

        val storeTitle = trx.namaUsaha.ifBlank { "FanaPOS UMKM" }.let {
            if (it.length > 28) it.take(25) + "..." else it
        }
        val cashierName = trx.namaLengkap.ifBlank { "Pemilik UMKM" }.let {
            if (it.length > 28) it.take(25) + "..." else it
        }
        canvas.drawText(storeTitle, pageWidth / 2f, y, titlePaint)
        y += 15f
        canvas.drawText("Nota Transaksi Penjualan", pageWidth / 2f, y, subtitlePaint)
        y += 14f
        canvas.drawLine(margin, y, rightX, y, linePaint)
        y += 18f

        canvas.drawText("Kode    : ${trx.kodeTransaksi}", margin, y, labelPaint)
        y += lineHeight
        canvas.drawText("Tanggal : ${Formatters.formatDateTime(trx.tanggal)}", margin, y, labelPaint)
        y += lineHeight
        canvas.drawText("Kasir   : $cashierName", margin, y, labelPaint)
        y += lineHeight
        canvas.drawText("Metode  : ${trx.metodeBayar} (${trx.status.uppercase()})", margin, y, labelPaint)
        y += 10f
        canvas.drawLine(margin, y, rightX, y, linePaint)
        y += 18f

        for (item in trx.items) {
            val itemName = if (item.namaProduk.length > 30) {
                item.namaProduk.take(27) + "..."
            } else {
                item.namaProduk
            }
            canvas.drawText(itemName, margin, y, boldPaint)
            y += 14f

            val qtyPrice = "${item.jumlah} ${item.satuan} x ${Formatters.formatRupiah(item.hargaSatuan)}"
            val subtotalText = Formatters.formatRupiah(item.subtotal)
            canvas.drawText(qtyPrice, margin, y, labelPaint)
            val subtotalWidth = labelPaint.measureText(subtotalText)
            canvas.drawText(subtotalText, rightX - subtotalWidth, y, labelPaint)
            y += 18f
        }

        canvas.drawLine(margin, y, rightX, y, linePaint)
        y += 18f

        val totalLabel = "TOTAL"
        val totalValue = Formatters.formatRupiah(trx.totalHarga)
        canvas.drawText(totalLabel, margin, y, boldPaint)
        val totalWidth = boldPaint.measureText(totalValue)
        canvas.drawText(totalValue, rightX - totalWidth, y, boldPaint)
        y += lineHeight

        if (trx.jumlahBayar != null) {
            val bayarValue = Formatters.formatRupiah(trx.jumlahBayar)
            canvas.drawText("Bayar", margin, y, labelPaint)
            canvas.drawText(bayarValue, rightX - labelPaint.measureText(bayarValue), y, labelPaint)
            y += lineHeight
        }

        if (trx.kembalian != null) {
            val kembaliValue = Formatters.formatRupiah(trx.kembalian)
            canvas.drawText("Kembali", margin, y, labelPaint)
            canvas.drawText(kembaliValue, rightX - labelPaint.measureText(kembaliValue), y, labelPaint)
            y += lineHeight
        }

        y += 12f
        canvas.drawLine(margin, y, rightX, y, linePaint)
        y += 20f
        canvas.drawText("Terima kasih telah berbelanja!", pageWidth / 2f, y, subtitlePaint)
        y += 13f
        canvas.drawText("Dicetak oleh FanaPOS", pageWidth / 2f, y, subtitlePaint)

        document.finishPage(page)

        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()

        pdfFile
    }

    fun listSavedReceipts(context: Context): List<File> {
        val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
        val receiptsDir = File(baseDir, "receipts")
        if (!receiptsDir.exists()) return emptyList()
        return receiptsDir.listFiles { file -> file.extension.equals("pdf", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    fun openPdf(context: Context, file: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Buka Nota PDF"))
    }

    fun sharePdf(context: Context, file: File): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan Nota PDF"))
    }
}
