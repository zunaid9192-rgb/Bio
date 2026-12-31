package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLang
import com.example.data.L
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalBioColors
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun WetLabScreen(
    lang: AppLang,
    completedLabs: Set<String>,
    onMarkLabDone: (String) -> Unit
) {
    val labs = listOf(
        "osmosis" to L(lang, "অভিস্রবণ ল্যাব", "Osmosis"),
        "photo" to L(lang, "সালোকসংশ্লেষণ", "Photosynthesis"),
        "micro" to L(lang, "মাইক্রোস্কোপ", "Microscope"),
        "enzyme" to L(lang, "এনজাইম কার্ভ", "Enzyme & pH"),
        "genetics" to L(lang, "ব্লাড ও Punnett", "Genetics Lab")
    )
    var activeLab by remember { mutableStateOf("osmosis") }
    var showNotebook by remember { mutableStateOf(false) }
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current
    val previewBanner = if (LocalInspectionMode.current) painterResource(R.drawable.img_biobeans_lab_banner_1798734274624) else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_biobeans_lab_banner_1798734274624,
                    contentDescription = "Virtual Wet-Lab",
                    placeholder = previewBanner,
                    error = previewBanner,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.horizontalGradient(listOf(Color(0xD9031317), Color(0x66031317))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    BioBadgeChip(
                        "${completedLabs.size}/5 ${L(lang, "সম্পন্ন", "Complete")}",
                        Color(0xFF00E5A0)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        L(lang, "ভার্চুয়াল ওয়েট-ল্যাব ও সিমুলেটর", "Virtual Wet-Lab Simulator"),
                        style = MaterialTheme.typography.headlineMedium.copy(color = Color.White)
                    )
                    Text(
                        L(lang, "লাইভ গ্রাফ, প্র্যাকটিক্যাল খাতা ও Mistake Debugger", "Live graphs, auto lab notebook & mistake debugger"),
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFBCE8DF))
                    )
                }
            }
        }

        // Lab picker
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                labs.forEach { (id, label) ->
                    FilterChip(
                        selected = activeLab == id,
                        onClick = { activeLab = id },
                        label = { Text(label, maxLines = 1) },
                        leadingIcon = if (completedLabs.contains(id)) {
                            { Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        modifier = Modifier.testTag("wetlab_chip_$id")
                    )
                }
            }
        }

        // Active lab body
        item {
            when (activeLab) {
                "osmosis" -> OsmosisLabCard(lang)
                "photo" -> PhotosynthesisLabCard(lang)
                "micro" -> MicroscopeLabCard(lang)
                "enzyme" -> EnzymeLabCard(lang)
                else -> GeneticsBloodLabCard(lang)
            }
        }

        // Actions: Mark Complete + Auto Lab Notebook
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onMarkLabDone(activeLab) },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("complete_lab_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (completedLabs.contains(activeLab)) L(lang, "সম্পন্ন (+25 XP)", "Completed!")
                        else L(lang, "ল্যাব রেকর্ড করো", "Log Lab Done")
                    )
                }
                OutlinedButton(
                    onClick = { showNotebook = !showNotebook },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L(lang, "প্র্যাকটিক্যাল খাতা", "Lab Notebook"))
                }
            }
        }

        // Automated Lab Notebook & Mistake Debugger
        item {
            AnimatedVisibility(visible = showNotebook) {
                GlassCard(modifier = Modifier.fillMaxWidth(), borderColor = extras.amber.copy(alpha = 0.45f)) {
                    Text(L(lang, "স্বয়ংক্রিয় প্র্যাকটিক্যাল খাতা", "Automated Lab Notebook"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("• ${L(lang, "উদ্দেশ্য:", "Aim:")} ${L(lang, "চলক পরিবর্তনের সাথে জৈবিক বিক্রিয়ার হার পর্যবেক্ষণ।", "Observe biological response curves under changing variables.")}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${L(lang, "উপকরণ:", "Apparatus:")} ${L(lang, "বিকার, স্লাইড, কভারস্লিপ, থার্মোমিটার, লাইট সোর্স।", "Beaker, glass slide, thermometer, controllable light source.")}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${L(lang, "সিদ্ধান্ত:", "Conclusion:")} ${L(lang, "অপটিমাম তাপমাত্রা, ঘনত্ব বা তরঙ্গদৈর্ঘ্যে ফলাফল সর্বোচ্চ হয়।", "Biological rate peaks sharply at optimum physiological conditions.")}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(10.dp), color = extras.crimson.copy(alpha = 0.14f), border = BorderStroke(1.dp, extras.crimson.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.BugReport, contentDescription = null, tint = extras.crimson)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                L(lang, "Mistake Debugger: অতিরিক্ত তাপ (>60°C) দিলে এনজাইম বিকৃত হয়ে যায়; হাইপারটোনিক দ্রবণে কোষ সংকুচিত হয়।", "Mistake Debugger: Heating >60°C denatures enzymes; hypertonic solutions cause plasmolysis."),
                                style = MaterialTheme.typography.bodyMedium,
                                color = extras.crimson
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun OsmosisLabCard(lang: AppLang) {
    var concentration by remember { mutableFloatStateOf(0.5f) } // 0 = pure water (hypotonic), 1 = very salty (hypertonic)
    val stateLabel = when {
        concentration < 0.35f -> L(lang, "হাইপোটোনিক → কোষ স্ফীত (Turgid)", "Hypotonic → Turgid Cell")
        concentration > 0.65f -> L(lang, "হাইপারটোনিক → প্লাজমোলাইসিস (Plasmolyzed)", "Hypertonic → Plasmolysis")
        else -> L(lang, "আইসোটোনিক → সাম্যাবস্থা (Equilibrium)", "Isotonic → Equilibrium")
    }
    val cellScale = (1.15f - concentration * 0.45f).coerceIn(0.68f, 1.15f)
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(L(lang, "অভিস্রবণ ও প্লাজমোলাইসিস সিমুলেটর", "Osmosis & Plasmolysis Simulator"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = cs.onSurface)
        Spacer(Modifier.height(4.dp))
        Text(stateLabel, style = MaterialTheme.typography.labelLarge, color = if (concentration > 0.65f) extras.crimson else cs.primary)
        Spacer(Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF061B21))
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            // Rigid plant cell wall
            drawRoundRect(
                color = Color(0xFF00E5A0),
                topLeft = Offset(cx - 110f, cy - 95f),
                size = Size(220f, 190f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f),
                style = Stroke(width = 8f)
            )
            // Shrinking / swelling vacuole & cytoplasm
            drawCircle(
                color = Color(0xFF00D4FF).copy(alpha = 0.45f),
                radius = 78f * cellScale,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Color(0xFF00D4FF),
                radius = 78f * cellScale,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("${L(lang, "দ্রবণের ঘনত্ব (Solute Concentration):", "Solute Concentration:")} ${(concentration * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = concentration, onValueChange = { concentration = it })
    }
}

@Composable
private fun PhotosynthesisLabCard(lang: AppLang) {
    var light by remember { mutableFloatStateOf(0.7f) }
    var co2 by remember { mutableFloatStateOf(0.6f) }
    var temp by remember { mutableFloatStateOf(28f) }
    var wave by remember { mutableStateOf("red") }
    var tick by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(50L)
            tick += 0.08f
        }
    }

    val waveMul = when (wave) {
        "red" -> 1.0f
        "blue" -> 0.88f
        else -> 0.22f // green reflected
    }
    val tempFactor = exp(-((temp - 30f).pow(2) / 220f)).coerceIn(0.1f, 1f)
    val rate = (light * co2 * waveMul * tempFactor * 100f).coerceIn(0f, 100f)
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(L(lang, "সালোকসংশ্লেষণ হার ও O₂ বুদ্বুদ ল্যাব", "Photosynthesis Rate & O₂ Bubbles"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("${L(lang, "O₂ উৎপাদন হার:", "O₂ Rate:")} ${rate.toInt()}%", style = MaterialTheme.typography.titleMedium, color = cs.primary)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("red" to L(lang, "লাল", "Red"), "blue" to L(lang, "নীল", "Blue"), "green" to L(lang, "সবুজ", "Green")).forEach { (id, lbl) ->
                FilterChip(selected = wave == id, onClick = { wave = id }, label = { Text(lbl) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF04171A))
        ) {
            val tint = when (wave) {
                "red" -> Color(0x44FF4D6D)
                "blue" -> Color(0x4400B4D8)
                else -> Color(0x4422C55E)
            }
            drawRect(tint)
            val bubbleCount = (rate / 6f).toInt().coerceAtLeast(1)
            for (i in 0 until bubbleCount) {
                val bx = size.width * (0.15f + (i * 0.085f) % 0.7f)
                val by = size.height - (((tick * (25 + rate * 0.6f) + i * 37f)) % size.height)
                drawCircle(Color(0xCC9BFFF0), radius = 4f + (i % 3) * 2.5f, center = Offset(bx, by))
            }
            // Live rate curve along bottom
            val path = Path()
            for (x in 0..40) {
                val px = (x / 40f) * size.width
                val norm = x / 40f
                val yVal = (norm * co2 * waveMul * tempFactor)
                val py = size.height - yVal * size.height * 0.85f - 8f
                if (x == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            drawPath(path, color = Color(0xFF00E5A0), style = Stroke(width = 4f))
        }
        Spacer(Modifier.height(8.dp))
        Text("${L(lang, "আলোর তীব্রতা:", "Light:")} ${(light * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = light, onValueChange = { light = it })
        Text("CO₂: ${(co2 * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = co2, onValueChange = { co2 = it })
        Text("${L(lang, "তাপমাত্রা:", "Temp:")} ${temp.toInt()}°C", style = MaterialTheme.typography.labelLarge, color = if (temp > 45f) extras.crimson else cs.onSurface)
        Slider(value = temp, onValueChange = { temp = it }, valueRange = 5f..60f)
    }
}

@Composable
private fun MicroscopeLabCard(lang: AppLang) {
    var lens by remember { mutableIntStateOf(40) }
    var coarse by remember { mutableFloatStateOf(0.5f) }
    var fine by remember { mutableFloatStateOf(0.5f) }
    var specimen by remember { mutableStateOf("onion") }
    val idealCoarse = 0.62f
    val idealFine = 0.48f
    val blurScore = (abs(coarse - idealCoarse) * 2.2f + abs(fine - idealFine) * 1.4f).coerceIn(0f, 1f)
    val sharpness = ((1f - blurScore) * 100).toInt()
    val cs = MaterialTheme.colorScheme

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(L(lang, "ভার্চুয়াল কম্পাউন্ড মাইক্রোস্কোপ", "Virtual Compound Microscope"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf(4, 10, 40, 100).forEach { m ->
                FilterChip(selected = lens == m, onClick = { lens = m }, label = { Text("${m}x") })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            listOf(
                "onion" to L(lang, "পেঁয়াজ কোষ", "Onion"),
                "stomata" to L(lang, "পত্ররন্ধ্র", "Stomata"),
                "blood" to "RBC/WBC",
                "xylem" to L(lang, "জাইলেম", "Xylem")
            ).forEach { (id, lbl) ->
                FilterChip(selected = specimen == id, onClick = { specimen = id }, label = { Text(lbl) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .clip(RoundedCornerShape(90.dp))
                .background(Color(0xFF06161B))
        ) {
            val cellAlpha = (1f - blurScore * 0.72f).coerceIn(0.25f, 1f)
            val scale = when (lens) {
                4 -> 0.55f
                10 -> 0.85f
                40 -> 1.25f
                else -> 1.75f
            }
            when (specimen) {
                "onion" -> {
                    val w = 52f * scale
                    val h = 34f * scale
                    for (r in 0..8) for (c in 0..10) {
                        val x = c * w - 20f
                        val y = r * h - 10f
                        drawRect(Color(0xFF00E5A0).copy(alpha = cellAlpha * 0.2f), Offset(x, y), Size(w - 4, h - 4))
                        drawRect(Color(0xFF00E5A0).copy(alpha = cellAlpha), Offset(x, y), Size(w - 4, h - 4), style = Stroke(2f + blurScore * 4f))
                        drawCircle(Color(0xFFA78BFA).copy(alpha = cellAlpha), radius = 4f * scale, center = Offset(x + w * 0.45f, y + h * 0.5f))
                    }
                }
                "stomata" -> {
                    val cx = size.width / 2f; val cy = size.height / 2f
                    drawOval(Color(0xFF22C55E).copy(alpha = cellAlpha), Offset(cx - 50f * scale, cy - 28f * scale), Size(100f * scale, 56f * scale))
                    drawOval(Color(0xFF04171A), Offset(cx - 22f * scale, cy - 10f * scale), Size(44f * scale, 20f * scale))
                }
                "blood" -> {
                    for (i in 0..14) {
                        val bx = (size.width * 0.12f) + ((i * 63f) % (size.width * 0.78f))
                        val by = (size.height * 0.16f) + ((i * 47f) % (size.height * 0.68f))
                        val isWbc = i % 5 == 0
                        drawCircle(
                            if (isWbc) Color(0xFFE2E8F0).copy(alpha = cellAlpha) else Color(0xFFFF5E7E).copy(alpha = cellAlpha),
                            radius = (if (isWbc) 15f else 11f) * (0.7f + scale * 0.4f),
                            center = Offset(bx, by)
                        )
                    }
                }
                else -> {
                    for (i in 0..6) {
                        val x = size.width * 0.15f + i * 38f * scale
                        drawLine(Color(0xFFFFB84D).copy(alpha = cellAlpha), Offset(x, 0f), Offset(x, size.height), strokeWidth = 10f * scale)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("${L(lang, "ফোকাস স্পষ্টতা:", "Focus Sharpness:")} $sharpness% (${lens}x)", style = MaterialTheme.typography.labelLarge, color = cs.primary)
        Text(L(lang, "কোর্স ফোকাস নব (Coarse)", "Coarse Focus"), style = MaterialTheme.typography.labelSmall)
        Slider(value = coarse, onValueChange = { coarse = it })
        Text(L(lang, "ফাইন ফোকাস নব (Fine)", "Fine Focus"), style = MaterialTheme.typography.labelSmall)
        Slider(value = fine, onValueChange = { fine = it })
    }
}

@Composable
private fun EnzymeLabCard(lang: AppLang) {
    var ph by remember { mutableFloatStateOf(2.0f) }
    var temp by remember { mutableFloatStateOf(37f) }
    val pepsin = (exp(-((ph - 2.0f).pow(2) / 3.5f)) * exp(-((temp - 37f).pow(2) / 180f)) * 100f).coerceIn(0f, 100f)
    val trypsin = (exp(-((ph - 8.0f).pow(2) / 3.5f)) * exp(-((temp - 37f).pow(2) / 180f)) * 100f).coerceIn(0f, 100f)
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(L(lang, "এনজাইম ও হজম সিমুলেটর", "Enzyme & Digestion Simulator"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BioBadgeChip("Pepsin: ${pepsin.toInt()}%", extras.amber)
            BioBadgeChip("Trypsin: ${trypsin.toInt()}%", cs.primary)
        }
        Spacer(Modifier.height(10.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF04171A))
        ) {
            val pepPath = Path()
            val tryPath = Path()
            for (i in 0..56) {
                val p = (i / 56f) * 14f
                val px = (i / 56f) * size.width
                val yPep = size.height - (exp(-((p - 2f).pow(2) / 3.5f)) * exp(-((temp - 37f).pow(2) / 180f)) * (size.height - 20f)) - 10f
                val yTry = size.height - (exp(-((p - 8f).pow(2) / 3.5f)) * exp(-((temp - 37f).pow(2) / 180f)) * (size.height - 20f)) - 10f
                if (i == 0) {
                    pepPath.moveTo(px, yPep); tryPath.moveTo(px, yTry)
                } else {
                    pepPath.lineTo(px, yPep); tryPath.lineTo(px, yTry)
                }
            }
            drawPath(pepPath, Color(0xFFFFB84D), style = Stroke(4f))
            drawPath(tryPath, Color(0xFF00E5A0), style = Stroke(4f))
            val curX = (ph / 14f) * size.width
            drawLine(Color(0xFFFF5E7E), Offset(curX, 0f), Offset(curX, size.height), strokeWidth = 3f)
        }
        Spacer(Modifier.height(8.dp))
        Text("pH: ${"%.1f".format(ph)}", style = MaterialTheme.typography.labelLarge)
        Slider(value = ph, onValueChange = { ph = it }, valueRange = 1f..14f)
        Text("${L(lang, "তাপমাত্রা:", "Temperature:")} ${temp.toInt()}°C", style = MaterialTheme.typography.labelLarge, color = if (temp > 55f) extras.crimson else cs.onSurface)
        Slider(value = temp, onValueChange = { temp = it }, valueRange = 0f..80f)
    }
}

@Composable
private fun GeneticsBloodLabCard(lang: AppLang) {
    var donor by remember { mutableStateOf("O-") }
    var recipient by remember { mutableStateOf("AB+") }
    var p1 by remember { mutableStateOf("Aa") }
    var p2 by remember { mutableStateOf("Aa") }
    val groups = listOf("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+")

    fun isCompatible(d: String, r: String): Boolean {
        val dRh = d.endsWith("+")
        val rRh = r.endsWith("+")
        if (dRh && !rRh) return false
        val dAbo = d.dropLast(1)
        val rAbo = r.dropLast(1)
        return when (dAbo) {
            "O" -> true
            "A" -> rAbo == "A" || rAbo == "AB"
            "B" -> rAbo == "B" || rAbo == "AB"
            "AB" -> rAbo == "AB"
            else -> false
        }
    }

    val ok = isCompatible(donor, recipient)
    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    fun sortPair(a: Char, b: Char): String = if (a.isUpperCase() && b.isLowerCase()) "$a$b" else if (b.isUpperCase() && a.isLowerCase()) "$b$a" else "$a$b"
    val cells = listOf(
        sortPair(p1[0], p2[0]), sortPair(p1[1], p2[0]),
        sortPair(p1[0], p2[1]), sortPair(p1[1], p2[1])
    )
    val domPct = (cells.count { it.contains('A') } * 25)

    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Text(L(lang, "ব্লাড টাইপিং ও Punnett Square ল্যাব", "Blood Typing & Punnett Square"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("${L(lang, "দাতা (Donor):", "Donor:")} $donor", style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            groups.forEach { g -> FilterChip(selected = donor == g, onClick = { donor = g }, label = { Text(g) }) }
        }
        Text("${L(lang, "গ্রহীতা (Recipient):", "Recipient:")} $recipient", style = MaterialTheme.typography.labelLarge)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            groups.forEach { g -> FilterChip(selected = recipient == g, onClick = { recipient = g }, label = { Text(g) }) }
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = (if (ok) cs.primary else extras.crimson).copy(alpha = 0.16f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (ok) "✅ $donor → $recipient ${L(lang, "নিরাপদ রক্তদান!", "Compatible Transfusion!")}"
                else "⚠️ $donor → $recipient ${L(lang, "জমাট বাঁধবে (অনুপযুক্ত)!", "Incompatible (Agglutination)!")}",
                color = if (ok) cs.primary else extras.crimson,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(10.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text("Punnett Square (Parent Cross: $p1 × $p2)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("AA", "Aa", "aa").forEach { g -> FilterChip(selected = p1 == g, onClick = { p1 = g }, label = { Text("P1:$g") }) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("AA", "Aa", "aa").forEach { g -> FilterChip(selected = p2 == g, onClick = { p2 = g }, label = { Text("P2:$g") }) }
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0 to 1, 2 to 3).forEach { (i, j) ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(cells[i], cells[j]).forEach { geno ->
                        Surface(
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = cs.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(geno, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("${L(lang, "প্রকট বৈশিষ্ট্য (Dominant):", "Dominant:")} $domPct% • ${L(lang, "প্রচ্ছন্ন (Recessive):", "Recessive:")} ${100 - domPct}%", style = MaterialTheme.typography.labelMedium, color = cs.secondary)
    }
}
