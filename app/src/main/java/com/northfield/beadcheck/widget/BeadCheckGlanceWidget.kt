package com.northfield.beadcheck.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.beadcheck.MainActivity
import com.northfield.beadcheck.R
import com.northfield.beadcheck.data.prefs.ShopPreferencesRepository
import com.northfield.beadcheck.domain.engine.WeldParameterEngine
import com.northfield.beadcheck.domain.model.UnitSystem
import com.northfield.beadcheck.domain.model.WeldParameters
import com.northfield.beadcheck.domain.model.WeldSetupInput

class BeadCheckGlanceWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = ShopPreferencesRepository(context).getSnapshot()
        val params = WeldParameterEngine.calculate(prefs.setupInput)

        provideContent {
            WidgetContent(
                context = context,
                input = prefs.setupInput,
                params = params,
                units = prefs.unitSystem,
            )
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        input: WeldSetupInput,
        params: WeldParameters,
        units: UnitSystem,
    ) {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val thicknessStr = if (units == UnitSystem.IMPERIAL) {
            input.thickness.imperialLabel
        } else {
            input.thickness.metricLabel
        }
        val wireStr = if (params.wireFeedIpm > 0) {
            if (units == UnitSystem.IMPERIAL) "${params.wireFeedIpm} IPM" else "%.1f m/m".format(params.wireFeedMetersPerMin)
        } else {
            params.polarity
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(Color(0xFF0F1318)))
                .padding(12.dp)
                .clickable(actionStartActivity(launchIntent)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "BEADCHECK // ${input.process.name}",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFF5B9BFF)),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "${input.material.name.replace('_', ' ')} · $thicknessStr",
                style = TextStyle(
                    color = ColorProvider(Color(0xFFE2E8F0)),
                    fontSize = 12.sp,
                ),
            )
            Spacer(modifier = GlanceModifier.height(8.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = "${params.targetAmps}A",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFFFFFFF)),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = "  ${"%.1f".format(params.targetVolts)}V",
                    style = TextStyle(
                        color = ColorProvider(Color(0xFFFF9E3D)),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = "$wireStr · ${if (params.gasCfh > 0) "${params.gasCfh} CFH" else params.fillerSpec}",
                style = TextStyle(
                    color = ColorProvider(Color(0xFF9AA5B4)),
                    fontSize = 11.sp,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = context.getString(R.string.widget_tap_to_tune),
                style = TextStyle(
                    color = ColorProvider(Color(0xFF5B9BFF)),
                    fontSize = 10.sp,
                ),
            )
        }
    }

    companion object {
        suspend fun refreshAll(context: Context) {
            runCatching {
                val manager = GlanceAppWidgetManager(context)
                val ids = manager.getGlanceIds(BeadCheckGlanceWidget::class.java)
                val widget = BeadCheckGlanceWidget()
                ids.forEach { glanceId ->
                    widget.update(context, glanceId)
                }
            }
        }
    }
}

class BeadCheckWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BeadCheckGlanceWidget()
}
