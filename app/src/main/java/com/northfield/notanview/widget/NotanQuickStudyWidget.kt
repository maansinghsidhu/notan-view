package com.northfield.notanview.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.notanview.MainActivity
import com.northfield.notanview.R
import com.northfield.notanview.data.local.UserPreferencesRepository

class NotanWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NotanQuickStudyWidget()
}

class NotanQuickStudyWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = UserPreferencesRepository(context).getSnapshot()
        provideContent {
            GlanceTheme {
                WidgetContent(
                    context = context,
                    lightPct = prefs.lastLightPercent,
                    shadowPct = prefs.lastShadowPercent,
                )
            }
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        lightPct: Int,
        shadowPct: Int,
    ) {
        val bgColor = ColorProvider(Color(0xFF121412))
        val textColor = ColorProvider(Color(0xFFF2F0EC))
        val accentColor = ColorProvider(Color(0xFF7BC4AC))
        val pillBg = ColorProvider(Color(0xFF2D5A4C))
        val secondaryBg = ColorProvider(Color(0xFF242824))

        val summaryText = if (lightPct == 0 && shadowPct == 0) {
            context.getString(R.string.widget_empty_study)
        } else {
            context.getString(R.string.hud_light_shadow_split, lightPct, shadowPct)
        }

        val notanIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_MODE_NOTAN_2
        }
        val munsellIntent = Intent(context, MainActivity::class.java).apply {
            action = MainActivity.ACTION_MODE_MUNSELL_5
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(bgColor)
                .padding(12.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
            Text(
                text = context.getString(R.string.widget_title),
                style = TextStyle(
                    color = accentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(4.dp))
            Text(
                text = summaryText,
                style = TextStyle(
                    color = textColor,
                    fontSize = 12.sp,
                ),
            )
            Spacer(modifier = GlanceModifier.height(10.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = context.getString(R.string.widget_cta_notan),
                    modifier = GlanceModifier
                        .background(pillBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable(actionStartActivity(notanIntent)),
                    style = TextStyle(color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = GlanceModifier.width(8.dp))
                Text(
                    text = context.getString(R.string.widget_cta_munsell),
                    modifier = GlanceModifier
                        .background(secondaryBg)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .clickable(actionStartActivity(munsellIntent)),
                    style = TextStyle(color = textColor, fontSize = 12.sp, fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}
