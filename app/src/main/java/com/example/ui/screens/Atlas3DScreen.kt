package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLang
import com.example.data.BioSeedAtlasAndLabs
import com.example.data.L
import com.example.ui.components.BioBadgeChip
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalBioColors
import kotlinx.coroutines.delay
import kotlin.math.PI

@Composable
fun Atlas3DScreen(
    lang: AppLang,
    liteMode: Boolean
) {
    val models = BioSeedAtlasAndLabs.models3D
    var selectedModelId by remember { mutableStateOf(models.first().id) }
    val model = models.first { it.id == selectedModelId }
    var selectedPart by remember(selectedModelId) { mutableStateOf(model.parts.first()) }

    var yaw by remember { mutableFloatStateOf(0.0f) }
    var pitch by remember { mutableFloatStateOf(0.0f) }
    var zoom by remember { mutableFloatStateOf(1.0f) }
    var explode by remember { mutableFloatStateOf(0.0f) }
    var slice by remember { mutableFloatStateOf(1.0f) }
    var xRay by remember { mutableStateOf(false) }
    var showLabels by remember { mutableStateOf(true) }
    var autoRotate by remember { mutableStateOf(false) }
    var pulsePhase by remember { mutableFloatStateOf(0f) }

    val cs = MaterialTheme.colorScheme
    val extras = LocalBioColors.current

    LaunchedEffect(autoRotate, liteMode, selectedModelId) {
        while (true) {
            delay(if (liteMode) 80L else 33L)
            if (autoRotate && !liteMode) {
                yaw += 0.025f
            }
            pulsePhase = (pulsePhase + 0.12f) % (2f * PI.toFloat())
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                models.forEach { m ->
                    FilterChip(
                        selected = m.id == selectedModelId,
                        onClick = {
                            selectedModelId = m.id
                            yaw = 0.0f
                            pitch = 0.0f
                        },
                        label = { Text(m.title.get(lang), maxLines = 1) },
                        modifier = Modifier.testTag("atlas_model_${m.id}")
                    )
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 12.dp,
                borderColor = cs.secondary.copy(alpha = 0.4f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(model.title.get(lang), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = cs.onSurface)
                        Text(model.subtitle.get(lang), style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                    }
                    Row {
                        IconButton(onClick = { showLabels = !showLabels }, modifier = Modifier.testTag("atlas_labels_btn")) {
                            Icon(Icons.Filled.Label, contentDescription = "Labels", tint = if (showLabels) cs.primary else cs.onSurfaceVariant)
                        }
                        IconButton(onClick = { autoRotate = !autoRotate }, modifier = Modifier.testTag("atlas_autorotate_btn")) {
                            Icon(if (autoRotate) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Auto Rotate", tint = cs.primary)
                        }
                        IconButton(onClick = {
                            yaw = 0f; pitch = 0f; zoom = 1f; explode = 0f; slice = 1f; xRay = false; showLabels = true
                        }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reset View", tint = cs.secondary)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(355.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF0C2E38), Color(0xFF030F13)))
                        )
                        .pointerInput(Unit) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                yaw += drag.x * 0.012f
                                pitch = (pitch + drag.y * 0.01f).coerceIn(-1.2f, 1.2f)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawDetailedAnatomyModel(
                            model = model,
                            lang = lang,
                            selectedPartId = selectedPart.id,
                            yaw = yaw,
                            pitch = pitch,
                            zoom = zoom,
                            explode = explode,
                            slice = slice,
                            xRay = xRay,
                            showLabels = showLabels,
                            pulsePhase = pulsePhase,
                            liteMode = liteMode
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xAA031014),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = L(lang, "HD স্পষ্ট চিত্র • ড্র্যাগ করে ঘোরাও • নিচের চিপে ট্যাপ করো", "HD Labeled Model • Drag to tilt • Tap chips below"),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9DFEE4),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    L(lang, "অংশ হাইলাইট করো ও পরীক্ষার তথ্য দেখো:", "Highlight Part & Exam Fact:"),
                    style = MaterialTheme.typography.labelLarge,
                    color = cs.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    model.parts.forEach { part ->
                        val pColor = Color(part.colorHex)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedPart.id == part.id) pColor.copy(alpha = 0.28f) else Color.Transparent,
                            border = BorderStroke(1.2.dp, if (selectedPart.id == part.id) pColor else extras.glassBorder),
                            modifier = Modifier.clickable { selectedPart = part }
                        ) {
                            Text(
                                text = part.name.get(lang),
                                color = if (selectedPart.id == part.id) pColor else cs.onSurface,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            val partColor = Color(selectedPart.colorHex)
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = partColor.copy(alpha = 0.55f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BioBadgeChip("Layer ${selectedPart.layerIndex + 1}", partColor)
                    Text(
                        selectedPart.name.get(lang),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = partColor
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "${L(lang, "কাজ:", "Function:")} ${selectedPart.function.get(lang)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = cs.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "🎯 ${L(lang, "SSC পরীক্ষার তথ্য:", "Exam Fact:")} ${selectedPart.examFact.get(lang)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.amber
                )
            }
        }

        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, tint = cs.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(L(lang, "X-Ray স্বচ্ছ মোড", "X-Ray Mode"), style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
                    }
                    Switch(checked = xRay, onCheckedChange = { xRay = it }, modifier = Modifier.testTag("atlas_xray_switch"))
                }
                Spacer(Modifier.height(8.dp))
                AtlasSliderControl(L(lang, "অংশ আলাদা করো (Explode Layers)", "Explode Layers"), explode, { explode = it }, 0f..1f)
                AtlasSliderControl(L(lang, "জুম (Zoom)", "Zoom"), zoom, { zoom = it }, 0.7f..1.4f)
                AtlasSliderControl(L(lang, "Cross-Section স্লাইস", "Cross-Section Slice"), slice, { slice = it }, 0.25f..1.0f)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun AtlasSliderControl(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
    range: ClosedFloatingPointRange<Float>
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
            Text("${((value - range.start) / (range.endInclusive - range.start) * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = cs.primary)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
