package com.ultron.assistant.tools.pdf

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream

class PdfCompilerEngine(private val context: Context) {
    fun compileMonochromePdf(title: String, bodyText: String): String {
        val pdf = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 48f
        val lineHeight = 16f

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#262626")
            strokeWidth = 1f
        }

        val wrappedLines = wrapLines(bodyText, maxChars = 72)
        var pageNum = 1
        var lineIndex = 0

        while (lineIndex < wrappedLines.size || pageNum == 1) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            var y = margin + 20f
            if (pageNum == 1) {
                canvas.drawText(title, margin, y, titlePaint)
                y += 14f
                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 24f
            }

            while (lineIndex < wrappedLines.size && y < pageHeight - margin) {
                canvas.drawText(wrappedLines[lineIndex], margin, y, bodyPaint)
                y += lineHeight
                lineIndex++
            }
            pdf.finishPage(page)
            pageNum++
            if (lineIndex >= wrappedLines.size) break
        }

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "ultron_doc" }
        val outFile = File(dir, "${safeName}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return "Compiled monochrome PDF: ${outFile.absolutePath} (${pageNum - 1} page(s))."
    }

    private fun wrapLines(text: String, maxChars: Int): List<String> {
        val result = mutableListOf<String>()
        text.lines().forEach { raw ->
            if (raw.length <= maxChars) {
                result.add(raw)
            } else {
                var remaining = raw
                while (remaining.length > maxChars) {
                    val split = remaining.lastIndexOf(' ', maxChars).takeIf { it > 0 } ?: maxChars
                    result.add(remaining.substring(0, split))
                    remaining = remaining.substring(split).trimStart()
                }
                if (remaining.isNotEmpty()) result.add(remaining)
            }
        }
        return result
    }
}
