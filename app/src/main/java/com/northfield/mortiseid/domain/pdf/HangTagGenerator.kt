package com.northfield.mortiseid.domain.pdf

import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream

data class HangTagSpec(
    val title: String,
    val walkthroughName: String,
    val eraLabel: String,
    val eraWindow: String,
    val confidencePercent: Int,
    val woodSpecies: String,
    val retailPriceUsd: Double,
    val proofChecklist: List<String>,
    val redFlags: List<String>,
)

object HangTagGenerator {
    fun formatTextSummary(spec: HangTagSpec): String = buildString {
        appendLine("MORTISEID GALLERY PROVENANCE TAG")
        appendLine("Piece: ${spec.title}")
        appendLine("Walkthrough: ${spec.walkthroughName}")
        appendLine("Attributed Era: ${spec.eraWindow} (${spec.eraLabel})")
        appendLine("Structural Confidence: ${spec.confidencePercent}%")
        appendLine("Primary Timber: ${spec.woodSpecies}")
        appendLine("Gallery Retail Tag: $${"%.0f".format(spec.retailPriceUsd)}")
        appendLine("Evidence Checklist:")
        spec.proofChecklist.forEach { appendLine("  [x] $it") }
        if (spec.redFlags.isNotEmpty()) {
            appendLine("Inspection Notes:")
            spec.redFlags.forEach { appendLine("  [!] $it") }
        }
    }.trimEnd()

    fun generatePdfBytes(spec: HangTagSpec): ByteArray {
        return runCatching {
            val doc = PdfDocument()
            try {
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                val page = doc.startPage(pageInfo)
                drawHangTagPage(page.canvas, spec)
                doc.finishPage(page)
                ByteArrayOutputStream().use { out ->
                    doc.writeTo(out)
                    out.toByteArray()
                }
            } finally {
                runCatching { doc.close() }
            }
        }.getOrElse {
            formatTextSummary(spec).toByteArray(Charsets.UTF_8)
        }
    }

    private fun drawHangTagPage(
        canvas: android.graphics.Canvas,
        spec: HangTagSpec,
    ) {
        val bgPaint = Paint().apply { color = Color.rgb(247, 242, 235) }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val borderPaint = Paint().apply {
            color = Color.rgb(140, 74, 39)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(36f, 36f, 559f, 806f, borderPaint)

        val titlePaint = Paint().apply {
            color = Color.rgb(30, 23, 18)
            textSize = 24f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = Color.rgb(140, 74, 39)
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 23, 18)
            textSize = 12.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        canvas.drawText("MORTISEID · PROVENANCE HANG-TAG", 56f, 82f, subPaint)
        canvas.drawText(spec.title.take(42), 56f, 118f, titlePaint)
        canvas.drawText("Era: ${spec.eraWindow} · ${spec.eraLabel}", 56f, 152f, bodyPaint)
        val summaryLine = "Timber: ${spec.woodSpecies} | Confidence: ${spec.confidencePercent}% | " +
            "Tag: $${"%.0f".format(spec.retailPriceUsd)}"
        canvas.drawText(summaryLine, 56f, 178f, bodyPaint)
        canvas.drawText("Walkthrough: ${spec.walkthroughName}", 56f, 204f, bodyPaint)

        var y = 250f
        canvas.drawText("STRUCTURAL PROOF CHECKLIST", 56f, y, subPaint)
        y += 26f
        spec.proofChecklist.take(8).forEach { line ->
            canvas.drawText("• ${line.take(76)}", 64f, y, bodyPaint)
            y += 24f
        }

        if (spec.redFlags.isNotEmpty()) {
            y += 16f
            canvas.drawText("RESTORATION & AUTHENTICITY FLAGS", 56f, y, subPaint)
            y += 26f
            spec.redFlags.take(4).forEach { flag ->
                canvas.drawText("! ${flag.take(76)}", 64f, y, bodyPaint)
                y += 24f
            }
        }
    }
}
