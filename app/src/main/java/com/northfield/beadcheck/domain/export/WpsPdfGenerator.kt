package com.northfield.beadcheck.domain.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.beadcheck.domain.model.UnitSystem
import com.northfield.beadcheck.domain.model.WeldParameters
import com.northfield.beadcheck.domain.model.WeldSetupInput
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WpsPdfGenerator {

    fun generateWpsCard(
        context: Context,
        recipeTitle: String,
        input: WeldSetupInput,
        params: WeldParameters,
        units: UnitSystem,
        inspectionNotes: String,
    ): File {
        val dir = File(context.cacheDir, "wps_exports").apply { mkdirs() }
        val outFile = File(dir, "beadcheck_wps_${System.currentTimeMillis()}.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        drawWpsContent(page.canvas, recipeTitle, input, params, units, inspectionNotes)
        doc.finishPage(page)

        FileOutputStream(outFile).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        return outFile
    }

    private fun drawWpsContent(
        canvas: Canvas,
        recipeTitle: String,
        input: WeldSetupInput,
        params: WeldParameters,
        units: UnitSystem,
        inspectionNotes: String,
    ) {
        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val headerPaint = Paint().apply { color = Color.parseColor("#0F1318") }
        canvas.drawRect(28f, 28f, 567f, 112f, headerPaint)

        val accentPaint = Paint().apply { color = Color.parseColor("#2979FF") }
        canvas.drawRect(28f, 106f, 567f, 112f, accentPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9AA5B4")
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText("BEADCHECK // SHOP WELDING PROCEDURE CARD", 44f, 60f, titlePaint)
        val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        canvas.drawText("Title: $recipeTitle   |   Generated: $dateStr", 44f, 86f, subtitlePaint)

        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#10141B")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#424B57")
            textSize = 10.5f
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#10141B")
            textSize = 13.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }

        // Grid of 6 primary parameters
        val thicknessText = if (units == UnitSystem.IMPERIAL) {
            input.thickness.imperialLabel
        } else {
            input.thickness.metricLabel
        }
        val wfsText = if (params.wireFeedIpm == 0) {
            "N/A (Manual Rod)"
        } else if (units == UnitSystem.IMPERIAL) {
            "${params.wireFeedIpm} IPM"
        } else {
            "%.1f m/min".format(params.wireFeedMetersPerMin)
        }
        val gasText = if (params.gasCfh == 0) {
            "None (Self-Flux)"
        } else if (units == UnitSystem.IMPERIAL) {
            "${params.gasCfh} CFH (${params.shieldingGas})"
        } else {
            "%.1f L/min (${params.shieldingGas})".format(params.gasLitersPerMin)
        }

        val cells = listOf(
            "PROCESS & TRANSFER" to "${input.process.name} · ${params.transferMode}",
            "BASE ALLOY & GAUGE" to "${input.material.name} · $thicknessText",
            "JOINT & POSITION" to "${input.jointType.name} · ${input.position.name}",
            "AMPERAGE TARGET" to "${params.targetAmps} A (${params.ampsMin}–${params.ampsMax} A)",
            "ARC VOLTAGE" to "%.1f V".format(params.targetVolts),
            "WIRE FEED SPEED" to wfsText,
            "SHIELDING GAS" to gasText,
            "POLARITY" to params.polarity,
            "FILLER / CUP SPEC" to "${params.fillerSpec} · ${params.electrodeOrCupSize}",
            "MACHINE DIAL (${input.machineBrand.displayName})" to params.machineDialLabel,
        )

        var y = 136f
        cells.chunked(2).forEach { pair ->
            pair.forEachIndexed { idx, (label, value) ->
                val left = if (idx == 0) 28f else 304f
                val rect = RectF(left, y, left + 263f, y + 66f)
                canvas.drawRoundRect(rect, 6f, 6f, borderPaint)
                canvas.drawText(label, left + 12f, y + 22f, labelPaint)
                canvas.drawText(value.take(32), left + 12f, y + 46f, valuePaint)
            }
            y += 78f
        }

        y += 14f
        canvas.drawText("PASSES & TRAVEL TARGET", 28f, y, sectionPaint)
        y += 20f
        canvas.drawText(
            "Recommended Passes: ${params.passesRecommended}   |   Travel Speed: ${params.travelSpeedIpm} IPM",
            28f,
            y,
            valuePaint,
        )

        y += 32f
        canvas.drawText("INSPECTION & SHOP NOTES", 28f, y, sectionPaint)
        y += 12f
        val notesRect = RectF(28f, y, 567f, y + 140f)
        canvas.drawRoundRect(notesRect, 6f, 6f, borderPaint)
        val noteLine = inspectionNotes.ifBlank {
            "Verify clean bare metal 1 in back from weld toes. Check root fusion and uniform toe wetting without undercut."
        }
        noteLine.chunked(78).take(5).forEachIndexed { idx, chunk ->
            canvas.drawText(chunk, 42f, y + 26f + (idx * 20f), labelPaint)
        }
    }
}
