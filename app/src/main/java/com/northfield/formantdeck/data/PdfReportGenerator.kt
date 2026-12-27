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
        return outFile
    }
}
