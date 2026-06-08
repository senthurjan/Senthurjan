package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.Student
import java.io.File
import java.io.FileOutputStream

object PdfExporter {
    fun exportToPdfAndShare(context: Context, student: Student, language: AppLanguage): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size Dimensions
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val titlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 20f
            color = Color.BLACK
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subTitlePaint = Paint().apply {
            isAntiAlias = true
            textSize = 11f
            color = Color.DKGRAY
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val boldTextPaint = Paint().apply {
            isAntiAlias = true
            textSize = 12f
            color = Color.BLACK
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val regularTextPaint = Paint().apply {
            isAntiAlias = true
            textSize = 11f
            color = Color.BLACK
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val tableHeaderPaint = Paint().apply {
            isAntiAlias = true
            textSize = 11f
            color = Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val fillPaint = Paint().apply {
            color = Color.parseColor("#1B5E20") // Primary Green Theme
            style = Paint.Style.FILL
        }
        val lightFillPaint = Paint().apply {
            color = Color.parseColor("#E8F5E9") // Very subtle light row fill
            style = Paint.Style.FILL
        }

        // Draw header background band
        canvas.drawRect(30f, 30f, 565f, 95f, fillPaint)

        // Draw Header Text (inside band)
        titlePaint.color = Color.WHITE
        val appTitleText = LanguageHelper.getString("app_title", language)
        val appSubText = LanguageHelper.getString("app_sub", language)
        canvas.drawText(appTitleText, 50f, 60f, titlePaint)
        
        paint.color = Color.WHITE
        paint.textSize = 10f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        canvas.drawText(appSubText, 50f, 80f, paint)

        // Draw Report Subtitle
        boldTextPaint.textSize = 14f
        canvas.drawText(LanguageHelper.getString("report_card", language), 50f, 125f, boldTextPaint)
        boldTextPaint.textSize = 12f // Reset

        // Draw student details block
        canvas.drawRect(30f, 140f, 565f, 210f, lightFillPaint)
        canvas.drawRect(30f, 140f, 565f, 210f, linePaint)

        // Details content
        canvas.drawText("${LanguageHelper.getString("student_name", language)}:", 50f, 165f, boldTextPaint)
        canvas.drawText(student.name, 170f, 165f, regularTextPaint)

        canvas.drawText("${LanguageHelper.getString("student_index", language)}:", 50f, 190f, boldTextPaint)
        canvas.drawText(student.indexNumber, 170f, 190f, regularTextPaint)

        canvas.drawText("${LanguageHelper.getString("student_grade", language)}:", 350f, 165f, boldTextPaint)
        canvas.drawText(student.gradeClass, 460f, 165f, regularTextPaint)

        // Draw Marks Table Headers
        val startY = 230f
        val rowHeight = 28f
        
        // Header background
        val headerFill = Paint().apply {
            color = Color.parseColor("#2E7D32")
            style = Paint.Style.FILL
        }
        canvas.drawRect(30f, startY, 565f, startY + rowHeight, headerFill)

        // Header Columns
        val col0X = 40f  // Subject
        val col1X = 220f // Term 1
        val col2X = 300f // Term 2
        val col3X = 380f // Term 3
        val col4X = 460f // Public Exam

        val subLabel = LanguageHelper.getString("subject", language)
        val t1Label = LanguageHelper.getString("term1", language)
        val t2Label = LanguageHelper.getString("term2", language)
        val t3Label = LanguageHelper.getString("term3", language)
        val peLabel = LanguageHelper.getString("public_exam", language)

        canvas.drawText(subLabel, col0X, startY + 18f, tableHeaderPaint)
        canvas.drawText(t1Label, col1X, startY + 18f, tableHeaderPaint)
        canvas.drawText(t2Label, col2X, startY + 18f, tableHeaderPaint)
        canvas.drawText(t3Label, col3X, startY + 18f, tableHeaderPaint)
        canvas.drawText(peLabel, col4X, startY + 18f, tableHeaderPaint)

        // Subjects rows
        val subjects = listOf(
            "lang_tamil" to listOf(student.t1Language, student.t2Language, student.t3Language, student.finalLanguage),
            "lang_english" to listOf(student.t1English, student.t2English, student.t3English, student.finalEnglish),
            "lang_math" to listOf(student.t1Math, student.t2Math, student.t3Math, student.finalMath),
            "lang_science" to listOf(student.t1Science, student.t2Science, student.t3Science, student.finalScience),
            "lang_history" to listOf(student.t1History, student.t2History, student.t3History, student.finalHistory),
            "lang_ict" to listOf(student.t1Ict, student.t2Ict, student.t3Ict, student.finalIct)
        )

        var currentY = startY + rowHeight
        subjects.forEachIndexed { index, (subKey, marksList) ->
            if (index % 2 == 1) {
                // Zebra row styling
                val rowBgPaint = Paint().apply {
                    color = Color.parseColor("#F1F8E9")
                    style = Paint.Style.FILL
                }
                canvas.drawRect(30f, currentY, 565f, currentY + rowHeight, rowBgPaint)
            }
            // Draw lines
            canvas.drawRect(30f, currentY, 565f, currentY + rowHeight, linePaint)
            
            // Draw Subject name
            val subjectName = LanguageHelper.getString(subKey, language)
            canvas.drawText(subjectName, col0X, currentY + 18f, regularTextPaint)

            // Draw marks
            canvas.drawText(marksList[0].toString(), col1X, currentY + 18f, regularTextPaint)
            canvas.drawText(marksList[1].toString(), col2X, currentY + 18f, regularTextPaint)
            canvas.drawText(marksList[2].toString(), col3X, currentY + 18f, regularTextPaint)
            canvas.drawText(marksList[3].toString(), col4X, currentY + 18f, regularTextPaint)

            currentY += rowHeight
        }

        // Draw Totals Row
        canvas.drawRect(30f, currentY, 565f, currentY + rowHeight, lightFillPaint)
        canvas.drawRect(30f, currentY, 565f, currentY + rowHeight, linePaint)

        val totalLabel = LanguageHelper.getString("total", language)
        canvas.drawText(totalLabel, col0X, currentY + 18f, boldTextPaint)
        canvas.drawText(student.getTerm1Total().toString(), col1X, currentY + 18f, boldTextPaint)
        canvas.drawText(student.getTerm2Total().toString(), col2X, currentY + 18f, boldTextPaint)
        canvas.drawText(student.getTerm3Total().toString(), col3X, currentY + 18f, boldTextPaint)
        canvas.drawText(student.getFinalTotal().toString(), col4X, currentY + 18f, boldTextPaint)

        currentY += rowHeight

        // Draw Average Row
        canvas.drawRect(30f, currentY, 565f, currentY + rowHeight, lightFillPaint)
        canvas.drawRect(30f, currentY, 565f, currentY + rowHeight, linePaint)

        val avgLabel = LanguageHelper.getString("average", language)
        canvas.drawText(avgLabel, col0X, currentY + 18f, boldTextPaint)
        canvas.drawText(String.format("%.1f", student.getTerm1Avg()), col1X, currentY + 18f, boldTextPaint)
        canvas.drawText(String.format("%.1f", student.getTerm2Avg()), col2X, currentY + 18f, boldTextPaint)
        canvas.drawText(String.format("%.1f", student.getTerm3Avg()), col3X, currentY + 18f, boldTextPaint)
        canvas.drawText(String.format("%.1f", student.getFinalAvg()), col4X, currentY + 18f, boldTextPaint)

        currentY += rowHeight + 35f

        // Class Teacher and Principal Signatures placeholders
        val signY = currentY + 40f
        canvas.drawLine(50f, signY, 200f, signY, boldTextPaint)
        canvas.drawText("Class Teacher / வகுப்பு ஆசிரியர்", 50f, signY + 15f, subTitlePaint)

        canvas.drawLine(380f, signY, 530f, signY, boldTextPaint)
        canvas.drawText("Principal / அதிபர்", 380f, signY + 15f, subTitlePaint)

        // Footer timestamp
        val footerDate = "Generated on: " + java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        canvas.drawText(footerDate, 50f, signY + 60f, subTitlePaint)

        pdfDocument.finishPage(page)

        // Save PDF to App Cache so it can be safely shared via FileProvider
        val cacheDir = context.cacheDir
        val outputDir = File(cacheDir, "reports")
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }
        val pdfFile = File(outputDir, "Report_${student.indexNumber}.pdf")
        try {
            val fileOutputStream = FileOutputStream(pdfFile)
            pdfDocument.writeTo(fileOutputStream)
            fileOutputStream.close()
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            return null
        }
        pdfDocument.close()
        
        return pdfFile
    }

    // Returns standard File share intent safely powered by FileProvider
    fun triggerSharePdf(context: Context, pdfFile: File) {
        val authority = "${context.packageName}.fileprovider"
        val pdfUri: Uri = FileProvider.getUriForFile(context, authority, pdfFile)

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, pdfUri)
            putExtra(Intent.EXTRA_SUBJECT, "Student Report Card (${pdfFile.nameWithoutExtension})")
            putExtra(Intent.EXTRA_TEXT, "Attached is the academic report card.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooserIntent = Intent.createChooser(shareIntent, "Save or Send PDF Report").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooserIntent)
    }
}
