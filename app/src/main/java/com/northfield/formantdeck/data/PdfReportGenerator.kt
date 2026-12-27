package com.northfield.formantdeck.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.northfield.formantdeck.domain.DrillCsvRow
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {
    fun generateProgressSheet(
        context: Context,
        rows: List<DrillCsvRow>,
        takesCount: Int,
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "formantdeck-progress-sheet.pdf")

        val nativeOk = runCatching {
            writeWithAndroidPdfDocument(outFile, rows, takesCount)
        }.isSuccess

        if (!nativeOk || !outFile.exists() || outFile.length() == 0L) {
            writeMinimalPdf(outFile, rows, takesCount)
        }
        return outFile
    }

    private fun writeWithAndroidPdfDocument(
        outFile: File,
        rows: List<DrillCsvRow>,
        takesCount: Int,
    ) {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.rgb(30, 26, 22)
            textSize = 20f
            isFakeBoldText = true
        }
        val accentPaint = Paint().apply {
            color = Color.rgb(180, 60, 35)
            textSize = 12f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(60, 52, 45)
            textSize = 11f
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(210, 198, 182)
            strokeWidth = 1f
        }

        canvas.drawText("FormantDeck — Acoustic & Ear-Drill Progress Sheet", 40f, 52f, titlePaint)
        canvas.drawText("Shadowing Takes Recorded: $takesCount  |  Pairs Tracked: ${rows.size}", 40f, 74f, accentPaint)
        canvas.drawLine(40f, 88f, 555f, 88f, dividerPaint)

        var y = 112f
        canvas.drawText("Language  |  Contrast  |  IPA  |  Accuracy  |  Streak", 40f, y, accentPaint)
        y += 18f

        rows.take(28).forEach { row ->
            val line = "${row.languageFamily}  •  ${row.contrast} (${row.ipaA} / ${row.ipaB})  —  " +
                "${row.accuracyPercent}% (${row.correct}/${row.attempts})  •  Streak ${row.streak}"
            canvas.drawText(line.take(86), 40f, y, bodyPaint)
            y += 20f
        }

        doc.finishPage(page)
        FileOutputStream(outFile).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
    }

    private fun writeMinimalPdf(
        outFile: File,
        rows: List<DrillCsvRow>,
        takesCount: Int,
    ) {
        val lines = buildList {
            add("FormantDeck Progress Sheet (Takes: $takesCount, Pairs: ${rows.size})")
            rows.take(25).forEach { r ->
                add("${r.languageFamily} | ${r.contrast} | ${r.accuracyPercent}% (${r.correct}/${r.attempts})")
            }
        }
        val streamBody = buildString {
            append("BT\n/F1 11 Tf\n40 780 Td\n16 TL\n")
            lines.forEach { line ->
                val escaped = line.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")
                append("($escaped) Tj T*\n")
            }
            append("ET\n")
        }
        val pdf = buildString {
            append("%PDF-1.4\n")
            append("1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n")
            append("2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n")
            append(
                "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] " +
                    "/Contents 4 0 R /Resources << /Font << /F1 5 0 R >> >> >> endobj\n",
            )
            append("4 0 obj << /Length ${streamBody.length} >> stream\n${streamBody}endstream endobj\n")
            append("5 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n")
            append("trailer << /Root 1 0 R >>\n%%EOF\n")
        }
        outFile.writeText(pdf, Charsets.US_ASCII)
    }
}
