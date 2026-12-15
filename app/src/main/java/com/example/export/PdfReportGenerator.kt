package com.example.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.UserPreferencesState
import com.example.model.RoadmapTask
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    fun writeSummaryReportPdf(
        context: Context,
        uri: Uri,
        prefs: UserPreferencesState,
        roadmapTasks: List<RoadmapTask>
    ): Result<Unit> = runCatching {
        val document = PdfDocument()
        val dateStr = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date())

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val boldBodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0891B2")
            style = Paint.Style.FILL
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            style = Paint.Style.FILL
        }
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            style = Paint.Style.FILL
        }
        val barTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.FILL
        }
        val barFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0891B2")
            style = Paint.Style.FILL
        }
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            strokeWidth = 1f
        }

        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = 0f

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - MARGIN) {
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                canvas = page.canvas
                y = MARGIN
            }
        }

        // Top Header Banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 116f, headerBgPaint)
        canvas.drawRect(0f, 112f, PAGE_WIDTH.toFloat(), 116f, accentPaint)
        canvas.drawText("ITCrack AI — Interview Readiness Report", MARGIN, 38f, titlePaint)
        val candidateLine = listOfNotNull(
            prefs.displayName.takeIf { it.isNotBlank() }?.let { "Candidate: $it" },
            prefs.course.takeIf { it.isNotBlank() },
            prefs.collegeName.takeIf { it.isNotBlank() },
            prefs.location.takeIf { it.isNotBlank() },
            prefs.email.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifBlank { "Candidate Profile" }
        canvas.drawText(candidateLine.take(92), MARGIN, 60f, subtitlePaint)
        canvas.drawText(
            "Track: ${prefs.selectedDomain.title}  |  ${prefs.timeline.label}  |  ${prefs.companyTrack.label}",
            MARGIN,
            78f,
            subtitlePaint
        )
        canvas.drawText("Generated: $dateStr", MARGIN, 96f, subtitlePaint)
        y = 138f

        // 1. Streak & Study Summary Cards
        canvas.drawText("1. Study Streak & Activity Snapshot", MARGIN, y, sectionPaint)
        y += 12f
        val completedTasks = roadmapTasks.count { it.id in prefs.completedTaskIds }
        val completedPeerCount = prefs.peerSessions.count { it.isCompleted }
        val cardW = (PAGE_WIDTH - MARGIN * 2 - 20f) / 3f
        val metrics = listOf(
            Triple("Study Streak", "${prefs.streakDays} Day(s)", "Active daily momentum"),
            Triple("Roadmap Done", "$completedTasks / ${roadmapTasks.size}", "Custom plan tasks"),
            Triple("Peer & Quizzes", "${prefs.aptitudeCorrect}/${prefs.aptitudeSolved} Apt", "${prefs.techCorrect}/${prefs.techSolved} Tech • $completedPeerCount Peer")
        )
        metrics.forEachIndexed { idx, (label, bigVal, sub) ->
            val left = MARGIN + idx * (cardW + 10f)
            val rect = RectF(left, y, left + cardW, y + 66f)
            canvas.drawRoundRect(rect, 8f, 8f, cardBgPaint)
            canvas.drawText(label, left + 10f, y + 18f, bodyPaint)
            canvas.drawText(bigVal, left + 10f, y + 38f, sectionPaint)
            canvas.drawText(sub, left + 10f, y + 54f, bodyPaint)
        }
        y += 88f

        // 2. Completed Rounds & Roadmap Tasks
        canvas.drawText("2. Completed Rounds & Roadmap Checklist", MARGIN, y, sectionPaint)
        y += 16f
        roadmapTasks.forEach { task ->
            val done = task.id in prefs.completedTaskIds
            val prefix = if (done) "[DONE]" else "[TODO]"
            val lineText = "$prefix ${task.dayLabel} (${task.roundTag}) — ${task.title}"
            ensureSpace(22f)
            canvas.drawText(lineText.take(86), MARGIN, y, if (done) boldBodyPaint else bodyPaint)
            y += 16f
        }
        y += 8f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 22f

        // 3. Readiness Scorecards
        ensureSpace(60f)
        canvas.drawText("3. AI Mock Interview Readiness Scorecards", MARGIN, y, sectionPaint)
        y += 18f
        if (prefs.savedScorecards.isEmpty()) {
            canvas.drawText(
                "No Mock Interview Scorecards saved yet. Complete a Round 5 Mock Interview to populate scores.",
                MARGIN,
                y,
                bodyPaint
            )
            y += 22f
        } else {
            val scDateFmt = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
            prefs.savedScorecards.take(3).forEachIndexed { index, sc ->
                ensureSpace(170f)
                val scHeader = "#${index + 1} • ${sc.domainLabel.ifBlank { prefs.selectedDomain.shortTitle }} (${sc.personaLabel.ifBlank { "Mock Panel" }}) — Overall: ${sc.overallScore}%  [${scDateFmt.format(Date(sc.timestampMillis))}]"
                canvas.drawText(scHeader, MARGIN, y, boldBodyPaint)
                y += 14f

                val bars = listOf(
                    "Technical Depth" to sc.technicalDepth,
                    "Communication" to sc.communicationScore,
                    "Problem Solving" to sc.problemSolvingScore
                )
                bars.forEach { (label, score) ->
                    canvas.drawText("$label: $score%", MARGIN, y + 8f, bodyPaint)
                    val barLeft = MARGIN + 150f
                    val barWidth = PAGE_WIDTH - MARGIN - barLeft
                    canvas.drawRoundRect(RectF(barLeft, y, barLeft + barWidth, y + 8f), 4f, 4f, barTrackPaint)
                    canvas.drawRoundRect(
                        RectF(barLeft, y, barLeft + barWidth * (score / 100f), y + 8f),
                        4f,
                        4f,
                        barFillPaint
                    )
                    y += 16f
                }

                y = drawWrappedText(canvas, "Verdict: ${sc.verdict}", MARGIN, y + 2f, PAGE_WIDTH - MARGIN * 2, bodyPaint)
                sc.strengths.take(2).forEach { s ->
                    ensureSpace(18f)
                    y = drawWrappedText(canvas, "+ Strength: $s", MARGIN + 8f, y, PAGE_WIDTH - MARGIN * 2 - 8f, bodyPaint)
                }
                sc.improvements.take(2).forEach { imp ->
                    ensureSpace(18f)
                    y = drawWrappedText(canvas, "- Improve: $imp", MARGIN + 8f, y, PAGE_WIDTH - MARGIN * 2 - 8f, bodyPaint)
                }
                if (sc.nextAction.isNotBlank()) {
                    ensureSpace(18f)
                    y = drawWrappedText(canvas, "Next Action: ${sc.nextAction}", MARGIN, y, PAGE_WIDTH - MARGIN * 2, boldBodyPaint)
                }
                y += 12f
            }
        }

        // 4. Peer Practice Summary
        ensureSpace(50f)
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, dividerPaint)
        y += 20f
        canvas.drawText("4. Peer Practice & Challenge Board", MARGIN, y, sectionPaint)
        y += 16f
        canvas.drawText(
            "Peer Prompts Practiced: ${prefs.practicedPeerPromptIds.size}  |  Scheduled Peer Sessions: ${prefs.peerSessions.size} ($completedPeerCount completed)",
            MARGIN,
            y,
            bodyPaint
        )
        y += 16f
        prefs.peerSessions.take(4).forEach { ps ->
            ensureSpace(18f)
            val status = if (ps.isCompleted) "Completed" else "Scheduled"
            canvas.drawText(
                "• [$status] ${ps.slotLabel} — ${ps.formatLabel} with ${ps.partnerName} (${ps.roleLabel}, ${ps.domainTitle})",
                MARGIN,
                y,
                bodyPaint
            )
            y += 15f
        }

        document.finishPage(page)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            document.writeTo(out)
        } ?: error("Could not open output stream for selected PDF destination.")
        document.close()
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        val line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxWidth) {
                line.clear()
                line.append(candidate)
            } else {
                canvas.drawText(line.toString(), x, y, paint)
                y += 14f
                line.clear()
                line.append(word)
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line.toString(), x, y, paint)
            y += 14f
        }
        return y
    }
}
