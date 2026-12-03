package com.khatirdaricafe.pos.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.khatirdaricafe.pos.data.entity.CustomerEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter

object CsvExporter {
    fun exportCustomers(context: Context, customers: List<CustomerEntity>): String {
        val csv = buildString {
            appendLine("Phone Number,Customer Name,Total Visits,Total Spent,Last Visit Date")
            customers.forEach { c ->
                appendLine(
                    "\"${c.phoneNumber}\",\"${c.customerName}\"," +
                            "${c.totalVisits},${c.totalSpent},\"${c.lastVisitDate}\""
                )
            }
        }

        val fileName = "KhatirdariCafe_Customers_${System.currentTimeMillis()}.csv"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                put(
                    MediaStore.MediaColumns.RELATIVE_PATH,
                    "Documents/KhatirdariCafe_Invoices"
                )
            }
            val uri = context.contentResolver.insert(
                MediaStore.Files.getContentUri("external"), contentValues
            )
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { os ->
                    OutputStreamWriter(os).use { writer -> writer.write(csv) }
                }
            }
            uri?.toString() ?: "Error saving CSV"
        } else {
            val dir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                "KhatirdariCafe_Invoices"
            )
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { fos ->
                OutputStreamWriter(fos).use { writer -> writer.write(csv) }
            }
            file.absolutePath
        }
    }
}
