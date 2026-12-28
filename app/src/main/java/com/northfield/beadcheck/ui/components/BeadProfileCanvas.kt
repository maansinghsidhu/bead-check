package com.northfield.beadcheck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.northfield.beadcheck.R
import com.northfield.beadcheck.domain.model.BeadProfileSimulation
import com.northfield.beadcheck.domain.model.BeadRiskStatus
import com.northfield.beadcheck.domain.model.JointType
import com.northfield.beadcheck.ui.theme.ArcBlueGraphic
import com.northfield.beadcheck.ui.theme.BeadCautionDark
import com.northfield.beadcheck.ui.theme.BeadCriticalDark
import com.northfield.beadcheck.ui.theme.BeadOptimalDark
import com.northfield.beadcheck.ui.theme.MoltenAmberGraphic

@Composable
fun BeadProfileCanvas(
    simulation: BeadProfileSimulation,
    jointType: JointType,
    modifier: Modifier = Modifier,
) {
    val crownAnim by animateFloatAsState(
        targetValue = simulation.crownHeightRatio,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.72f),
        label = "crownAnim",
    )
    val penAnim by animateFloatAsState(
        targetValue = simulation.penetrationRatio,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.72f),
        label = "penAnim",
    )
    val hazAnim by animateFloatAsState(
        targetValue = simulation.hazWidthRatio,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.75f),
        label = "hazAnim",
    )
    val widthAnim by animateFloatAsState(
        targetValue = simulation.beadWidthRatio,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.75f),
        label = "widthAnim",
    )
    val undercutAnim by animateFloatAsState(
        targetValue = simulation.undercutDepthRatio,
        animationSpec = spring(stiffness = 420f, dampingRatio = 0.75f),
        label = "undercutAnim",
    )

    val statusColor = when (simulation.riskStatus) {
        BeadRiskStatus.OPTIMAL -> BeadOptimalDark
        BeadRiskStatus.COLD_LAP, BeadRiskStatus.HIGH_SPATTER -> BeadCautionDark
        BeadRiskStatus.UNDERCUT, BeadRiskStatus.BURN_THROUGH -> BeadCriticalDark
    }

    val canvasDesc = when (simulation.riskStatus) {
        BeadRiskStatus.OPTIMAL -> stringResource(R.string.bead_status_nominal)
        BeadRiskStatus.COLD_LAP -> stringResource(R.string.bead_status_cold_lap)
        BeadRiskStatus.UNDERCUT -> stringResource(R.string.bead_status_undercut)
        BeadRiskStatus.BURN_THROUGH -> stringResource(R.string.bead_status_burn_through)
        BeadRiskStatus.HIGH_SPATTER -> stringResource(R.string.bead_status_spatter)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0C1016))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .semantics { contentDescription = canvasDesc },
        ) {
            val w = size.width
            val h = size.height
            val plateTop = h * 0.46f
            val plateBottom = h * 0.84f
            val plateThick = plateBottom - plateTop
            val cx = w * 0.5f

            // Subtle shop blueprint grid lines
            val gridColor = Color(0xFF1E293B)
            val stepX = w / 10f
            for (i in 1..9) {
                drawLine(gridColor, Offset(stepX * i, 0f), Offset(stepX * i, h), strokeWidth = 1f)
            }
            val stepY = h / 6f
            for (j in 1..5) {
                drawLine(gridColor, Offset(0f, stepY * j), Offset(w, stepY * j), strokeWidth = 1f)
            }

            // Heat-Affected Zone (HAZ) thermal gradient beneath weld pool
            val hazHalfW = (w * 0.20f) + (hazAnim * w * 0.16f)
            val hazDepth = plateThick * (0.55f + penAnim * 0.52f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MoltenAmberGraphic.copy(alpha = 0.42f),
                        Color(0xFF7C2D12).copy(alpha = 0.22f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, plateTop + plateThick * 0.35f),
                    radius = hazHalfW,
                ),
                topLeft = Offset(cx - hazHalfW, plateTop - 16f),
                size = Size(hazHalfW * 2f, hazDepth + 32f),
            )

            // Base Steel Plates (geometry adapts subtly to Butt vs Fillet/Lap/Corner)
            val gapHalf = if (jointType == JointType.BUTT) w * 0.028f else w * 0.014f
            val steelBrush = Brush.verticalGradient(
                colors = listOf(Color(0xFF64748B), Color(0xFF334155)),
                startY = plateTop,
                endY = plateBottom,
            )

            val leftPlate = Path().apply {
                moveTo(w * 0.06f, plateTop)
                lineTo(cx - gapHalf, plateTop)
                lineTo(cx - gapHalf * 0.4f, plateBottom)
                lineTo(w * 0.06f, plateBottom)
                close()
            }
            drawPath(leftPlate, brush = steelBrush)

            val rightPlate = Path().apply {
                val topOffset = if (jointType == JointType.LAP) -plateThick * 0.28f else 0f
                moveTo(cx + gapHalf, plateTop + topOffset)
                lineTo(w * 0.94f, plateTop + topOffset)
                lineTo(w * 0.94f, plateBottom)
                lineTo(cx + gapHalf * 0.4f, plateBottom)
                close()
            }
            drawPath(rightPlate, brush = steelBrush)

            // Undercut notches along plate toes when voltage is excessive
            if (undercutAnim > 0.08f) {
                val beadHalf = w * (0.11f + widthAnim * 0.13f)
                val notchR = (undercutAnim * 11f).coerceAtMost(12f)
                drawCircle(
                    color = Color(0xFF0C1016),
                    radius = notchR,
                    center = Offset(cx - beadHalf, plateTop + 2f),
                )
                drawCircle(
                    color = Color(0xFF0C1016),
                    radius = notchR,
                    center = Offset(cx + beadHalf, plateTop + 2f),
                )
            }

            // Weld Bead Cross-Section (Crown + Root Penetration)
            val beadHalfW = w * (0.11f + widthAnim * 0.13f)
            val crownPeakY = plateTop - (crownAnim * h * 0.25f)
            val rootDepthY = plateTop + (penAnim * plateThick * 1.08f)

            val weldPath = Path().apply {
                moveTo(cx - beadHalfW, plateTop)
                cubicTo(
                    cx - beadHalfW * 0.55f,
                    crownPeakY,
                    cx + beadHalfW * 0.55f,
                    crownPeakY,
                    cx + beadHalfW,
                    plateTop,
                )
                cubicTo(
                    cx + beadHalfW * 0.72f,
                    rootDepthY * 0.92f,
                    cx - beadHalfW * 0.72f,
                    rootDepthY * 0.92f,
                    cx - beadHalfW,
                    plateTop,
                )
                close()
            }

            drawPath(
                path = weldPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ArcBlueGraphic.copy(alpha = 0.95f),
                        Color(0xFF60A5FA),
                        statusColor.copy(alpha = 0.88f),
                    ),
                    startY = crownPeakY,
                    endY = rootDepthY,
                ),
            )
            drawPath(
                path = weldPath,
                color = Color.White.copy(alpha = 0.75f),
                style = Stroke(width = 2.2f, cap = StrokeCap.Round),
            )

            // Burn-through drip warning on underside
            if (simulation.riskStatus == BeadRiskStatus.BURN_THROUGH) {
                val drip = Path().apply {
                    moveTo(cx - w * 0.05f, plateBottom)
                    quadraticTo(cx, plateBottom + h * 0.14f, cx + w * 0.05f, plateBottom)
                    close()
                }
                drawPath(drip, color = BeadCriticalDark.copy(alpha = 0.85f))
            }

            // Parametric Spatter Droplets
            val spatterCount = (simulation.spatterIntensity * 12).toInt().coerceIn(0, 12)
            for (idx in 0 until spatterCount) {
                val side = if (idx % 2 == 0) -1f else 1f
                val dist = beadHalfW + 14f + (idx * 13f)
                val sx = (cx + side * dist).coerceIn(w * 0.08f, w * 0.92f)
                val sy = plateTop - 4f - ((idx % 3) * 5f)
                drawCircle(
                    color = MoltenAmberGraphic,
                    radius = 2.4f + (idx % 2) * 1.1f,
                    center = Offset(sx, sy),
                )
            }
        }

        // Diagnostic Status Strip + Legend
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(statusColor.copy(alpha = 0.16f))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(statusColor),
            )
            Text(
                text = canvasDesc,
                color = Color(0xFFF1F5F9),
                style = MaterialTheme.typography.labelLarge,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LegendItem(color = ArcBlueGraphic, label = stringResource(R.string.legend_crown))
            LegendItem(color = statusColor, label = stringResource(R.string.legend_penetration))
            LegendItem(color = MoltenAmberGraphic, label = stringResource(R.string.legend_haz))
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(
            text = label,
            color = Color(0xFF9AA5B4),
            style = MaterialTheme.typography.labelMedium,
        )
    }
}
