package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.data.AnatomyModel3D
import com.example.data.AppLang
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawCrispLabel(
    text: String,
    anchor: Offset,
    labelCenter: Offset,
    accent: Color,
    isSelected: Boolean,
    showLine: Boolean = true
) {
    if (showLine) {
        drawLine(
            color = if (isSelected) Color.White else accent.copy(alpha = 0.88f),
            start = anchor,
            end = labelCenter,
            strokeWidth = if (isSelected) 3.5f else 2f,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (isSelected) Color.White else accent,
            radius = if (isSelected) 6f else 4.5f,
            center = anchor
        )
    }

    val canvas = drawContext.canvas.nativeCanvas
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.WHITE else android.graphics.Color.rgb(230, 250, 245)
        textSize = if (isSelected) 30f else 25f
        typeface = Typeface.create(Typeface.DEFAULT, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    val textW = paint.measureText(text)
    val padX = 14f
    val padY = 9f
    val bgRect = android.graphics.RectF(
        labelCenter.x - textW / 2f - padX,
        labelCenter.y - 22f - padY * 0.4f,
        labelCenter.x + textW / 2f + padX,
        labelCenter.y + 10f + padY * 0.6f
    )
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.argb(235, 0, 90, 70) else android.graphics.Color.argb(215, 5, 22, 28)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(
            if (isSelected) 255 else 190,
            (accent.red * 255).toInt(),
            (accent.green * 255).toInt(),
            (accent.blue * 255).toInt()
        )
        style = Paint.Style.STROKE
        strokeWidth = if (isSelected) 3.5f else 2f
    }
    canvas.drawRoundRect(bgRect, 14f, 14f, bgPaint)
    canvas.drawRoundRect(bgRect, 14f, 14f, borderPaint)
    canvas.drawText(text, labelCenter.x, labelCenter.y + 2f, paint)
}

internal fun DrawScope.drawDetailedAnatomyModel(
    model: AnatomyModel3D,
    lang: AppLang,
    selectedPartId: String,
    yaw: Float,
    pitch: Float,
    zoom: Float,
    explode: Float,
    slice: Float,
    xRay: Boolean,
    showLabels: Boolean,
    pulsePhase: Float,
    liteMode: Boolean
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val s = minOf(size.width, size.height) * 0.36f * zoom
    val ox = sin(yaw) * s * 0.14f
    val oy = sin(pitch) * s * 0.10f
    val bodyCenter = Offset(cx + ox, cy + oy)
    val alphaMul = if (xRay) 0.42f else 1f
    val exp = explode * s * 0.32f

    // Subtle scientific grid backdrop
    if (!liteMode) {
        val step = 40.dp.toPx()
        for (x in 0..(size.width / step).toInt()) {
            drawLine(Color(0x1600E5A0), Offset(x * step, 0f), Offset(x * step, size.height), 1f)
        }
        for (y in 0..(size.height / step).toInt()) {
            drawLine(Color(0x1600E5A0), Offset(0f, y * step), Offset(size.width, y * step), 1f)
        }
    }

    fun isSel(id: String) = id == selectedPartId
    fun partName(id: String) = model.parts.firstOrNull { it.id == id }?.name?.get(lang).orEmpty()

    when (model.id) {
        "plant_cell" -> {
            // Hexagonal Cellulose Cell Wall
            val hexOuter = Path().apply {
                for (i in 0..5) {
                    val a = (i * 60f - 30f) * Math.PI / 180.0
                    val px = bodyCenter.x + cos(a).toFloat() * s * 1.15f
                    val py = bodyCenter.y + sin(a).toFloat() * s * 0.96f
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            val hexInner = Path().apply {
                for (i in 0..5) {
                    val a = (i * 60f - 30f) * Math.PI / 180.0
                    val px = bodyCenter.x + cos(a).toFloat() * s * 0.98f
                    val py = bodyCenter.y + sin(a).toFloat() * s * 0.80f
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(hexOuter, Color(0xFF00E5A0).copy(alpha = 0.22f * alphaMul))
            drawPath(hexOuter, Color(0xFF00E5A0).copy(alpha = 0.95f), style = Stroke(width = if (isSel("pc_wall")) 12f else 8f))
            drawPath(hexInner, Color(0xFF07312E).copy(alpha = 0.88f * alphaMul))
            drawPath(hexInner, Color(0xFF7CFCD0).copy(alpha = 0.8f), style = Stroke(width = 3f))

            // Large Central Vacuole
            val vacCenter = Offset(bodyCenter.x - s * 0.28f - exp * 0.3f, bodyCenter.y + s * 0.08f)
            drawRoundRect(
                brush = Brush.radialGradient(listOf(Color(0xFF9DF0FF).copy(alpha = 0.6f * alphaMul), Color(0xFF00A8CC).copy(alpha = 0.45f * alphaMul)), center = vacCenter, radius = s * 0.6f),
                topLeft = Offset(vacCenter.x - s * 0.44f, vacCenter.y - s * 0.38f),
                size = Size(s * 0.84f, s * 0.72f * slice.coerceAtLeast(0.4f)),
                cornerRadius = CornerRadius(42f, 42f)
            )
            drawRoundRect(
                color = if (isSel("pc_vac")) Color.White else Color(0xFF00D4FF),
                topLeft = Offset(vacCenter.x - s * 0.44f, vacCenter.y - s * 0.38f),
                size = Size(s * 0.84f, s * 0.72f * slice.coerceAtLeast(0.4f)),
                cornerRadius = CornerRadius(42f, 42f),
                style = Stroke(width = if (isSel("pc_vac")) 5.5f else 3f)
            )

            // Nucleus + Nucleolus
            val nucCenter = Offset(bodyCenter.x + s * 0.42f + exp * 0.35f, bodyCenter.y - s * 0.18f - exp * 0.2f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFD8B4FE).copy(alpha = alphaMul), Color(0xFF6D28D9).copy(alpha = 0.85f * alphaMul)), center = Offset(nucCenter.x - 10f, nucCenter.y - 10f), radius = s * 0.3f),
                radius = s * 0.26f,
                center = nucCenter
            )
            drawCircle(Color(0xFFEDE9FE), radius = s * 0.09f, center = Offset(nucCenter.x + 4f, nucCenter.y - 3f))
            drawCircle(if (isSel("pc_nuc")) Color.White else Color(0xFFC4B5FD), radius = s * 0.26f, center = nucCenter, style = Stroke(if (isSel("pc_nuc")) 5.5f else 3f))

            // Chloroplast (detailed oval with grana discs)
            val chlCenter = Offset(bodyCenter.x + s * 0.36f + exp * 0.3f, bodyCenter.y + s * 0.36f + exp * 0.2f)
            drawOval(Color(0xFF15803D).copy(alpha = alphaMul), Offset(chlCenter.x - s * 0.26f, chlCenter.y - s * 0.14f), Size(s * 0.52f, s * 0.28f))
            drawOval(if (isSel("pc_chl")) Color.White else Color(0xFF4ADE80), Offset(chlCenter.x - s * 0.26f, chlCenter.y - s * 0.14f), Size(s * 0.52f, s * 0.28f), style = Stroke(if (isSel("pc_chl")) 5f else 2.8f))
            for (g in -1..1) {
                for (st in 0..2) {
                    drawRoundRect(Color(0xFF86EFAC), Offset(chlCenter.x + g * s * 0.13f - 10f, chlCenter.y - 10f + st * 7f), Size(20f, 4.5f), CornerRadius(3f, 3f))
                }
            }

            // Mitochondria (bean shape with zigzag cristae)
            val mitCenter = Offset(bodyCenter.x - s * 0.36f - exp * 0.3f, bodyCenter.y - s * 0.44f - exp * 0.2f)
            rotate(-20f, mitCenter) {
                drawOval(Color(0xFFC2410C).copy(alpha = alphaMul), Offset(mitCenter.x - s * 0.22f, mitCenter.y - s * 0.11f), Size(s * 0.44f, s * 0.22f))
                drawOval(if (isSel("pc_mit")) Color.White else Color(0xFFFFB84D), Offset(mitCenter.x - s * 0.22f, mitCenter.y - s * 0.11f), Size(s * 0.44f, s * 0.22f), style = Stroke(if (isSel("pc_mit")) 5f else 2.8f))
                val cristae = Path().apply {
                    moveTo(mitCenter.x - s * 0.15f, mitCenter.y)
                    lineTo(mitCenter.x - s * 0.08f, mitCenter.y - s * 0.06f)
                    lineTo(mitCenter.x, mitCenter.y + s * 0.06f)
                    lineTo(mitCenter.x + s * 0.08f, mitCenter.y - s * 0.06f)
                    lineTo(mitCenter.x + s * 0.15f, mitCenter.y)
                }
                drawPath(cristae, Color(0xFFFDE68A), style = Stroke(3f, cap = StrokeCap.Round))
            }

            if (showLabels) {
                drawCrispLabel(partName("pc_wall"), Offset(bodyCenter.x - s * 0.92f, bodyCenter.y - s * 0.45f), Offset(cx - size.width * 0.30f, cy - size.height * 0.39f), Color(0xFF00E5A0), isSel("pc_wall"))
                drawCrispLabel(partName("pc_mit"), mitCenter, Offset(cx + size.width * 0.28f, cy - size.height * 0.38f), Color(0xFFFFB84D), isSel("pc_mit"))
                drawCrispLabel(partName("pc_vac"), vacCenter, Offset(cx - size.width * 0.31f, cy + size.height * 0.35f), Color(0xFF00D4FF), isSel("pc_vac"))
                drawCrispLabel(partName("pc_nuc"), nucCenter, Offset(cx + size.width * 0.31f, cy - size.height * 0.08f), Color(0xFFA78BFA), isSel("pc_nuc"))
                drawCrispLabel(partName("pc_chl"), chlCenter, Offset(cx + size.width * 0.28f, cy + size.height * 0.36f), Color(0xFF4ADE80), isSel("pc_chl"))
            }
        }

        "animal_cell" -> {
            val r = s * 0.98f
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF0F3D4C).copy(alpha = 0.8f * alphaMul), Color(0xFF061E26).copy(alpha = 0.9f * alphaMul)), center = bodyCenter, radius = r),
                radius = r,
                center = bodyCenter
            )
            drawCircle(if (isSel("ac_mem")) Color.White else Color(0xFF00D4FF), radius = r, center = bodyCenter, style = Stroke(if (isSel("ac_mem")) 9f else 6f))

            // Central Nucleus
            val nuc = Offset(bodyCenter.x, bodyCenter.y)
            drawCircle(Brush.radialGradient(listOf(Color(0xFFE9D5FF), Color(0xFF7C3AED)), center = Offset(nuc.x - 12f, nuc.y - 12f), radius = s * 0.34f), radius = s * 0.30f, center = nuc)
            drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.85f), radius = s * 0.10f, center = Offset(nuc.x + 6f, nuc.y - 4f))
            drawCircle(if (isSel("ac_nuc")) Color.White else Color(0xFFA78BFA), radius = s * 0.30f, center = nuc, style = Stroke(if (isSel("ac_nuc")) 5.5f else 3f))

            // Golgi stacked arcs
            val gol = Offset(bodyCenter.x - s * 0.50f - exp * 0.25f, bodyCenter.y + s * 0.28f)
            for (i in 0..3) {
                drawArc(
                    color = if (isSel("ac_gol")) Color.White else Color(0xFFFF5E7E),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(gol.x - 36f - i * 8f, gol.y - 26f + i * 11f),
                    size = Size(72f + i * 16f, 24f),
                    style = Stroke(5.5f, cap = StrokeCap.Round)
                )
            }

            // Mitochondria
            val mit = Offset(bodyCenter.x + s * 0.48f + exp * 0.25f, bodyCenter.y - s * 0.28f)
            rotate(25f, mit) {
                drawOval(Color(0xFFD97706).copy(alpha = alphaMul), Offset(mit.x - 38f, mit.y - 20f), Size(76f, 40f))
                drawOval(if (isSel("ac_mit")) Color.White else Color(0xFFFFB84D), Offset(mit.x - 38f, mit.y - 20f), Size(76f, 40f), style = Stroke(3.5f))
                val cr = Path().apply {
                    moveTo(mit.x - 24f, mit.y); lineTo(mit.x - 10f, mit.y - 10f); lineTo(mit.x + 6f, mit.y + 10f); lineTo(mit.x + 22f, mit.y - 4f)
                }
                drawPath(cr, Color(0xFFFFF7ED), style = Stroke(2.8f, cap = StrokeCap.Round))
            }

            // Centrosome star
            val cen = Offset(bodyCenter.x - s * 0.42f - exp * 0.2f, bodyCenter.y - s * 0.40f)
            drawCircle(if (isSel("ac_cen")) Color.White else Color(0xFF00E5A0), radius = 14f, center = cen)
            for (k in 0..7) {
                val a = k * 45f * Math.PI / 180.0
                drawLine(Color(0xFF00E5A0), cen, Offset(cen.x + cos(a).toFloat() * 28f, cen.y + sin(a).toFloat() * 28f), strokeWidth = 3f)
            }

            if (showLabels) {
                drawCrispLabel(partName("ac_mem"), Offset(bodyCenter.x + r * 0.72f, bodyCenter.y + r * 0.65f), Offset(cx + size.width * 0.29f, cy + size.height * 0.36f), Color(0xFF00D4FF), isSel("ac_mem"))
                drawCrispLabel(partName("ac_nuc"), nuc, Offset(cx + size.width * 0.28f, cy + size.height * 0.14f), Color(0xFFA78BFA), isSel("ac_nuc"))
                drawCrispLabel(partName("ac_mit"), mit, Offset(cx + size.width * 0.29f, cy - size.height * 0.34f), Color(0xFFFFB84D), isSel("ac_mit"))
                drawCrispLabel(partName("ac_gol"), gol, Offset(cx - size.width * 0.30f, cy + size.height * 0.34f), Color(0xFFFF5E7E), isSel("ac_gol"))
                drawCrispLabel(partName("ac_cen"), cen, Offset(cx - size.width * 0.30f, cy - size.height * 0.34f), Color(0xFF00E5A0), isSel("ac_cen"))
            }
        }

        "mitochondria" -> {
            val w = s * 2.05f
            val h = s * 1.08f
            // Outer capsule
            drawOval(Color(0xFF7C2D12).copy(alpha = alphaMul), Offset(bodyCenter.x - w / 2f, bodyCenter.y - h / 2f), Size(w, h))
            drawOval(if (isSel("m_out")) Color.White else Color(0xFFFFB84D), Offset(bodyCenter.x - w / 2f, bodyCenter.y - h / 2f), Size(w, h), style = Stroke(if (isSel("m_out")) 10f else 7f))
            // Inner Matrix chamber
            drawOval(Color(0xFF451A03).copy(alpha = 0.9f * alphaMul), Offset(bodyCenter.x - w * 0.43f, bodyCenter.y - h * 0.38f), Size(w * 0.86f, h * 0.76f))
            // Prominent folded Cristae ridges
            val crPath = Path().apply {
                val left = bodyCenter.x - w * 0.38f
                val step = (w * 0.76f) / 8f
                moveTo(left, bodyCenter.y)
                for (i in 1..7) {
                    val x = left + i * step
                    val yOff = if (i % 2 == 1) -h * 0.28f - exp * 0.15f else h * 0.28f + exp * 0.15f
                    lineTo(x, bodyCenter.y + yOff)
                }
                lineTo(left + 8 * step, bodyCenter.y)
            }
            drawPath(crPath, if (isSel("m_cri")) Color.White else Color(0xFFFF5E7E), style = Stroke(width = 14f, cap = StrokeCap.Round))
            drawPath(crPath, Color(0xFFFDE68A), style = Stroke(width = 5f, cap = StrokeCap.Round))
            // F1 Oxysome dots
            for (i in 0..5) {
                val oxp = Offset(bodyCenter.x - w * 0.26f + i * (w * 0.11f), bodyCenter.y + if (i % 2 == 0) -h * 0.17f else h * 0.17f)
                drawCircle(Color(0xFF00D4FF), radius = if (isSel("m_oxy")) 10f else 7f, center = oxp)
            }
            // mtDNA ring
            drawCircle(Color(0xFF00E5A0), radius = s * 0.14f, center = Offset(bodyCenter.x + w * 0.2f, bodyCenter.y), style = Stroke(4f))

            if (showLabels) {
                drawCrispLabel(partName("m_out"), Offset(bodyCenter.x - w * 0.32f, bodyCenter.y - h * 0.44f), Offset(cx - size.width * 0.30f, cy - size.height * 0.36f), Color(0xFFFFB84D), isSel("m_out"))
                drawCrispLabel(partName("m_cri"), Offset(bodyCenter.x - w * 0.14f, bodyCenter.y - h * 0.24f), Offset(cx + size.width * 0.26f, cy - size.height * 0.36f), Color(0xFFFF5E7E), isSel("m_cri"))
                drawCrispLabel(partName("m_mat"), Offset(bodyCenter.x + w * 0.20f, bodyCenter.y), Offset(cx + size.width * 0.30f, cy + size.height * 0.34f), Color(0xFF00E5A0), isSel("m_mat"))
                drawCrispLabel(partName("m_oxy"), Offset(bodyCenter.x - w * 0.15f, bodyCenter.y + h * 0.18f), Offset(cx - size.width * 0.28f, cy + size.height * 0.34f), Color(0xFF00D4FF), isSel("m_oxy"))
            }
        }

        "chloroplast" -> {
            val w = s * 2.05f
            val h = s * 1.15f
            drawOval(Color(0xFF064E3B).copy(alpha = alphaMul), Offset(bodyCenter.x - w / 2f, bodyCenter.y - h / 2f), Size(w, h))
            drawOval(if (isSel("c_env")) Color.White else Color(0xFF00E5A0), Offset(bodyCenter.x - w / 2f, bodyCenter.y - h / 2f), Size(w, h), style = Stroke(if (isSel("c_env")) 10f else 6f))
            // Inner stroma fluid
            drawOval(Color(0xFF065F46).copy(alpha = 0.7f * alphaMul), Offset(bodyCenter.x - w * 0.44f, bodyCenter.y - h * 0.40f), Size(w * 0.88f, h * 0.80f))
            // Lamellae connecting bridges
            val stackXs = listOf(-0.28f, 0f, 0.28f)
            drawLine(Color(0xFFFFB84D), Offset(bodyCenter.x - w * 0.28f, bodyCenter.y), Offset(bodyCenter.x + w * 0.28f, bodyCenter.y), strokeWidth = 6f)
            drawLine(Color(0xFFFFB84D), Offset(bodyCenter.x - w * 0.28f, bodyCenter.y + 18f), Offset(bodyCenter.x + w * 0.28f, bodyCenter.y - 12f), strokeWidth = 5f)
            // 3 Tall Grana coin stacks
            stackXs.forEachIndexed { idx, fx ->
                val sx = bodyCenter.x + w * fx
                val discs = if (idx == 1) 6 else 5
                for (d in 0 until discs) {
                    val dy = bodyCenter.y + (d - discs / 2f) * (15f + exp * 0.08f)
                    drawRoundRect(
                        color = if (isSel("c_gra")) Color(0xFF86EFAC) else Color(0xFF22C55E),
                        topLeft = Offset(sx - 34f, dy - 6f),
                        size = Size(68f, 12f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = Color(0xFFDCFCE7),
                        topLeft = Offset(sx - 34f, dy - 6f),
                        size = Size(68f, 12f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(1.8f)
                    )
                }
            }
            if (showLabels) {
                drawCrispLabel(partName("c_env"), Offset(bodyCenter.x - w * 0.3f, bodyCenter.y - h * 0.45f), Offset(cx - size.width * 0.30f, cy - size.height * 0.36f), Color(0xFF00E5A0), isSel("c_env"))
                drawCrispLabel(partName("c_gra"), Offset(bodyCenter.x, bodyCenter.y - 30f), Offset(cx + size.width * 0.28f, cy - size.height * 0.36f), Color(0xFF22C55E), isSel("c_gra"))
                drawCrispLabel(partName("c_lam"), Offset(bodyCenter.x + w * 0.14f, bodyCenter.y + 4f), Offset(cx + size.width * 0.30f, cy + size.height * 0.34f), Color(0xFFFFB84D), isSel("c_lam"))
                drawCrispLabel(partName("c_str"), Offset(bodyCenter.x - w * 0.14f, bodyCenter.y + h * 0.28f), Offset(cx - size.width * 0.28f, cy + size.height * 0.34f), Color(0xFF00D4FF), isSel("c_str"))
            }
        }

        "dna" -> {
            val s1 = Path()
            val s2 = Path()
            val rungs = 14
            val halfH = s * 0.96f
            val amp = s * (0.48f + explode * 0.28f)
            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
            for (i in 0..rungs) {
                val frac = i.toFloat() / rungs
                if (frac > slice) break
                val y = bodyCenter.y - halfH + frac * halfH * 2f
                val angle = frac * 3.8f * Math.PI.toFloat() + yaw * 1.6f
                val x1 = bodyCenter.x + cos(angle) * amp
                val x2 = bodyCenter.x - cos(angle) * amp
                if (i == 0) {
                    s1.moveTo(x1, y); s2.moveTo(x2, y)
                } else {
                    s1.lineTo(x1, y); s2.lineTo(x2, y)
                }
                val isAT = i % 2 == 0
                val col = if (isAT) Color(0xFF00E5A0) else Color(0xFFFFB84D)
                val midX = (x1 + x2) / 2f
                drawLine(col, Offset(x1, y), Offset(midX - 10f, y), strokeWidth = 6f)
                drawLine(col.copy(alpha = 0.85f), Offset(midX + 10f, y), Offset(x2, y), strokeWidth = 6f)
                // Dashed hydrogen bond bridge
                drawLine(Color.White.copy(alpha = 0.85f), Offset(midX - 12f, y), Offset(midX + 12f, y), strokeWidth = 3f, pathEffect = dash)
                drawCircle(Color(0xFF00D4FF), radius = 9f, center = Offset(x1, y))
                drawCircle(Color(0xFFA78BFA), radius = 9f, center = Offset(x2, y))
            }
            drawPath(s1, if (isSel("d_back")) Color.White else Color(0xFF00D4FF), style = Stroke(width = 8f, cap = StrokeCap.Round))
            drawPath(s2, if (isSel("d_back")) Color.White else Color(0xFFA78BFA), style = Stroke(width = 8f, cap = StrokeCap.Round))
            if (showLabels) {
                drawCrispLabel(partName("d_back"), Offset(bodyCenter.x - amp * 0.8f, bodyCenter.y - halfH * 0.55f), Offset(cx - size.width * 0.28f, cy - size.height * 0.36f), Color(0xFF00D4FF), isSel("d_back"))
                drawCrispLabel(partName("d_at"), Offset(bodyCenter.x, bodyCenter.y - halfH * 0.14f), Offset(cx + size.width * 0.30f, cy - size.height * 0.14f), Color(0xFF00E5A0), isSel("d_at"))
                drawCrispLabel(partName("d_gc"), Offset(bodyCenter.x, bodyCenter.y + halfH * 0.30f), Offset(cx + size.width * 0.30f, cy + size.height * 0.26f), Color(0xFFFFB84D), isSel("d_gc"))
            }
        }

        "heart" -> {
            val beat = if (!liteMode) 1f + sin(pulsePhase) * 0.045f else 1f
            val hs = s * beat
            // Aortic Arch (thick red curve at top)
            drawArc(
                color = if (isSel("h_ao")) Color.White else Color(0xFFFF5E7E),
                startAngle = 190f,
                sweepAngle = 165f,
                useCenter = false,
                topLeft = Offset(bodyCenter.x - hs * 0.22f, bodyCenter.y - hs * 0.96f - exp * 0.2f),
                size = Size(hs * 0.55f, hs * 0.65f),
                style = Stroke(width = 24f, cap = StrokeCap.Round)
            )
            // Vena Cava (blue pipe left)
            drawLine(Color(0xFF38BDF8), Offset(bodyCenter.x - hs * 0.42f, bodyCenter.y - hs * 0.92f), Offset(bodyCenter.x - hs * 0.42f, bodyCenter.y - hs * 0.28f), strokeWidth = 22f, cap = StrokeCap.Round)
            // Muscular Heart Silhouette
            val heartPath = Path().apply {
                moveTo(bodyCenter.x, bodyCenter.y + hs * 0.88f)
                cubicTo(bodyCenter.x - hs * 1.15f, bodyCenter.y + hs * 0.25f, bodyCenter.x - hs * 0.92f, bodyCenter.y - hs * 0.65f, bodyCenter.x, bodyCenter.y - hs * 0.26f)
                cubicTo(bodyCenter.x + hs * 0.92f, bodyCenter.y - hs * 0.65f, bodyCenter.x + hs * 1.15f, bodyCenter.y + hs * 0.25f, bodyCenter.x, bodyCenter.y + hs * 0.88f)
                close()
            }
            drawPath(heartPath, Brush.horizontalGradient(listOf(Color(0xFF0C4A6E).copy(alpha = alphaMul), Color(0xFF9F1239).copy(alpha = alphaMul))), )
            drawPath(heartPath, Color(0xFFFDA4AF), style = Stroke(width = 5.5f))
            // Septum & Chambers dividers
            drawLine(Color.White.copy(alpha = 0.85f), Offset(bodyCenter.x, bodyCenter.y - hs * 0.28f), Offset(bodyCenter.x, bodyCenter.y + hs * 0.78f), strokeWidth = 7f)
            drawLine(Color.White.copy(alpha = 0.7f), Offset(bodyCenter.x - hs * 0.62f, bodyCenter.y - hs * 0.02f), Offset(bodyCenter.x + hs * 0.62f, bodyCenter.y - hs * 0.02f), strokeWidth = 5f)
            // Highlight active chamber
            val chambers = listOf(
                Triple("h_ra", Offset(bodyCenter.x - hs * 0.34f, bodyCenter.y - hs * 0.22f), Color(0xFF38BDF8)),
                Triple("h_rv", Offset(bodyCenter.x - hs * 0.28f, bodyCenter.y + hs * 0.32f), Color(0xFF0EA5E9)),
                Triple("h_la", Offset(bodyCenter.x + hs * 0.34f, bodyCenter.y - hs * 0.22f), Color(0xFFFF5E7E)),
                Triple("h_lv", Offset(bodyCenter.x + hs * 0.28f, bodyCenter.y + hs * 0.32f), Color(0xFFEF4444))
            )
            chambers.forEach { (id, pt, col) ->
                if (isSel(id)) drawCircle(col.copy(alpha = 0.55f), radius = hs * 0.22f, center = pt)
                drawCircle(col, radius = 8f, center = pt)
            }
            if (showLabels) {
                drawCrispLabel(partName("h_ao"), Offset(bodyCenter.x + hs * 0.14f, bodyCenter.y - hs * 0.84f), Offset(cx + size.width * 0.28f, cy - size.height * 0.38f), Color(0xFFFFB84D), isSel("h_ao"))
                drawCrispLabel(partName("h_ra"), Offset(bodyCenter.x - hs * 0.34f, bodyCenter.y - hs * 0.22f), Offset(cx - size.width * 0.31f, cy - size.height * 0.24f), Color(0xFF38BDF8), isSel("h_ra"))
                drawCrispLabel(partName("h_rv"), Offset(bodyCenter.x - hs * 0.28f, bodyCenter.y + hs * 0.32f), Offset(cx - size.width * 0.31f, cy + size.height * 0.32f), Color(0xFF0EA5E9), isSel("h_rv"))
                drawCrispLabel(partName("h_la"), Offset(bodyCenter.x + hs * 0.34f, bodyCenter.y - hs * 0.22f), Offset(cx + size.width * 0.31f, cy - size.height * 0.12f), Color(0xFFFF5E7E), isSel("h_la"))
                drawCrispLabel(partName("h_lv"), Offset(bodyCenter.x + hs * 0.28f, bodyCenter.y + hs * 0.32f), Offset(cx + size.width * 0.31f, cy + size.height * 0.32f), Color(0xFFEF4444), isSel("h_lv"))
            }
        }

        "nephron" -> {
            // Bowman's Capsule C-cup
            val cap = Offset(bodyCenter.x - s * 0.56f, bodyCenter.y - s * 0.36f)
            drawArc(Color(0xFFFFB84D), 40f, 280f, false, Offset(cap.x - 42f, cap.y - 42f), Size(84f, 84f), style = Stroke(if (isSel("n_bow")) 14f else 10f, cap = StrokeCap.Round))
            // Glomerulus coiled red ball
            drawCircle(Color(0xFFFF5E7E).copy(alpha = 0.85f), radius = 24f, center = cap)
            drawCircle(Color(0xFFFDA4AF), radius = 16f, center = cap, style = Stroke(3.5f))
            // U-shaped Loop of Henle
            val tub = Path().apply {
                moveTo(cap.x + 36f, cap.y + 18f)
                cubicTo(bodyCenter.x - s * 0.1f, bodyCenter.y - s * 0.6f, bodyCenter.x - s * 0.1f, bodyCenter.y + s * 0.8f, bodyCenter.x + s * 0.06f, bodyCenter.y + s * 0.8f)
                cubicTo(bodyCenter.x + s * 0.24f, bodyCenter.y + s * 0.8f, bodyCenter.x + s * 0.24f, bodyCenter.y - s * 0.35f, bodyCenter.x + s * 0.54f, bodyCenter.y - s * 0.35f)
            }
            drawPath(tub, if (isSel("n_hen")) Color.White else Color(0xFF00D4FF), style = Stroke(width = 14f, cap = StrokeCap.Round))
            // Collecting Duct vertical pipe
            drawLine(if (isSel("n_cd")) Color.White else Color(0xFF00E5A0), Offset(bodyCenter.x + s * 0.56f, bodyCenter.y - s * 0.66f), Offset(bodyCenter.x + s * 0.56f, bodyCenter.y + s * 0.72f), strokeWidth = 22f, cap = StrokeCap.Round)
            if (showLabels) {
                drawCrispLabel(partName("n_glo"), cap, Offset(cx - size.width * 0.28f, cy - size.height * 0.38f), Color(0xFFFF5E7E), isSel("n_glo"))
                drawCrispLabel(partName("n_bow"), Offset(cap.x - 10f, cap.y + 40f), Offset(cx - size.width * 0.28f, cy + size.height * 0.04f), Color(0xFFFFB84D), isSel("n_bow"))
                drawCrispLabel(partName("n_hen"), Offset(bodyCenter.x + s * 0.06f, bodyCenter.y + s * 0.66f), Offset(cx - size.width * 0.18f, cy + size.height * 0.37f), Color(0xFF00D4FF), isSel("n_hen"))
                drawCrispLabel(partName("n_cd"), Offset(bodyCenter.x + s * 0.56f, bodyCenter.y + s * 0.1f), Offset(cx + size.width * 0.29f, cy + size.height * 0.32f), Color(0xFF00E5A0), isSel("n_cd"))
            }
        }

        "neuron" -> {
            val soma = Offset(bodyCenter.x - s * 0.52f, bodyCenter.y)
            // Dendrite branches
            for (k in 0..5) {
                val a = (110f + k * 28f) * Math.PI / 180.0
                val end = Offset(soma.x + cos(a).toFloat() * s * 0.45f, soma.y + sin(a).toFloat() * s * 0.45f)
                drawLine(if (isSel("nr_den")) Color.White else Color(0xFF00D4FF), soma, end, strokeWidth = 5.5f, cap = StrokeCap.Round)
                drawLine(Color(0xFF00D4FF), end, Offset(end.x + cos(a - 0.5).toFloat() * 18f, end.y + sin(a - 0.5).toFloat() * 18f), strokeWidth = 3f)
            }
            // Axon core line
            drawLine(Color(0xFF99F6E4), soma, Offset(bodyCenter.x + s * 0.58f, bodyCenter.y), strokeWidth = 8f)
            // Segmented Myelin sheaths
            for (i in 0..3) {
                val mx = soma.x + s * 0.24f + i * s * 0.22f
                drawRoundRect(
                    color = if (isSel("nr_ax")) Color.White else Color(0xFF00E5A0),
                    topLeft = Offset(mx, bodyCenter.y - 16f),
                    size = Size(s * 0.17f, 32f),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }
            // Soma cell body + nucleus
            drawCircle(Brush.radialGradient(listOf(Color(0xFFD8B4FE), Color(0xFF6D28D9)), center = soma, radius = s * 0.24f), radius = s * 0.22f, center = soma)
            drawCircle(Color.White, radius = s * 0.08f, center = soma)
            drawCircle(if (isSel("nr_cb")) Color.White else Color(0xFFA78BFA), radius = s * 0.22f, center = soma, style = Stroke(if (isSel("nr_cb")) 5.5f else 3f))
            // Axon terminals
            val axEnd = Offset(bodyCenter.x + s * 0.58f, bodyCenter.y)
            listOf(-35f, 0f, 35f).forEach { dy ->
                val tip = Offset(axEnd.x + s * 0.28f, axEnd.y + dy)
                drawLine(if (isSel("nr_syn")) Color.White else Color(0xFFFFB84D), axEnd, tip, strokeWidth = 5f)
                drawCircle(Color(0xFFFFB84D), radius = 8f, center = tip)
            }
            if (showLabels) {
                drawCrispLabel(partName("nr_den"), Offset(soma.x - s * 0.34f, soma.y - s * 0.26f), Offset(cx - size.width * 0.30f, cy - size.height * 0.34f), Color(0xFF00D4FF), isSel("nr_den"))
                drawCrispLabel(partName("nr_cb"), soma, Offset(cx - size.width * 0.26f, cy + size.height * 0.32f), Color(0xFFA78BFA), isSel("nr_cb"))
                drawCrispLabel(partName("nr_ax"), Offset(bodyCenter.x + s * 0.05f, bodyCenter.y - 16f), Offset(cx + size.width * 0.06f, cy - size.height * 0.34f), Color(0xFF00E5A0), isSel("nr_ax"))
                drawCrispLabel(partName("nr_syn"), Offset(axEnd.x + s * 0.26f, axEnd.y), Offset(cx + size.width * 0.30f, cy + size.height * 0.32f), Color(0xFFFFB84D), isSel("nr_syn"))
            }
        }

        else -> {
            // Human Skeleton
            val skull = Offset(bodyCenter.x, bodyCenter.y - s * 0.72f)
            drawCircle(if (isSel("sk_sk")) Color.White else Color(0xFFE2E8F0), radius = s * 0.20f, center = skull)
            drawCircle(Color(0xFF071A1F), radius = 6f, center = Offset(skull.x - 10f, skull.y - 4f))
            drawCircle(Color(0xFF071A1F), radius = 6f, center = Offset(skull.x + 10f, skull.y - 4f))
            // Spine vertebrae
            for (v in 0..7) {
                val vy = bodyCenter.y - s * 0.44f + v * s * 0.11f
                drawRoundRect(if (isSel("sk_sp")) Color.White else Color(0xFF00E5A0), Offset(bodyCenter.x - 10f, vy), Size(20f, 11f), CornerRadius(4f, 4f))
            }
            // Ribcage
            for (r in 0..4) {
                val ry = bodyCenter.y - s * 0.38f + r * s * 0.095f
                val rw = s * (0.48f - r * 0.04f)
                drawArc(if (isSel("sk_rib")) Color.White else Color(0xFF00D4FF), 10f, 160f, false, Offset(bodyCenter.x - rw, ry - 10f), Size(rw * 2f, 26f), style = Stroke(5f, cap = StrokeCap.Round))
            }
            // Pelvis + Arms + Femur Legs
            drawOval(Color(0xFFCBD5E1), Offset(bodyCenter.x - s * 0.28f, bodyCenter.y + s * 0.18f), Size(s * 0.56f, s * 0.20f), style = Stroke(9f))
            drawLine(Color(0xFFE2E8F0), Offset(bodyCenter.x - s * 0.34f, bodyCenter.y - s * 0.38f), Offset(bodyCenter.x - s * 0.56f, bodyCenter.y + s * 0.22f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(Color(0xFFE2E8F0), Offset(bodyCenter.x + s * 0.34f, bodyCenter.y - s * 0.38f), Offset(bodyCenter.x + s * 0.56f, bodyCenter.y + s * 0.22f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(if (isSel("sk_fem")) Color.White else Color(0xFFFFB84D), Offset(bodyCenter.x - s * 0.18f, bodyCenter.y + s * 0.36f), Offset(bodyCenter.x - s * 0.24f, bodyCenter.y + s * 0.90f), strokeWidth = 12f, cap = StrokeCap.Round)
            drawLine(if (isSel("sk_fem")) Color.White else Color(0xFFFFB84D), Offset(bodyCenter.x + s * 0.18f, bodyCenter.y + s * 0.36f), Offset(bodyCenter.x + s * 0.24f, bodyCenter.y + s * 0.90f), strokeWidth = 12f, cap = StrokeCap.Round)
            if (showLabels) {
                drawCrispLabel(partName("sk_sk"), skull, Offset(cx + size.width * 0.29f, cy - size.height * 0.36f), Color(0xFFE2E8F0), isSel("sk_sk"))
                drawCrispLabel(partName("sk_rib"), Offset(bodyCenter.x - s * 0.28f, bodyCenter.y - s * 0.22f), Offset(cx - size.width * 0.30f, cy - size.height * 0.16f), Color(0xFF00D4FF), isSel("sk_rib"))
                drawCrispLabel(partName("sk_sp"), Offset(bodyCenter.x, bodyCenter.y + s * 0.02f), Offset(cx + size.width * 0.30f, cy + size.height * 0.02f), Color(0xFF00E5A0), isSel("sk_sp"))
                drawCrispLabel(partName("sk_fem"), Offset(bodyCenter.x + s * 0.20f, bodyCenter.y + s * 0.62f), Offset(cx + size.width * 0.28f, cy + size.height * 0.35f), Color(0xFFFFB84D), isSel("sk_fem"))
            }
        }
    }
}
