package com.example.widget

import android.content.Context
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalContext
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.text.TextAlign
import androidx.glance.unit.ColorProvider
import com.example.App
import com.example.data.Station
import com.example.data.Campaign
import androidx.compose.runtime.remember
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import androidx.glance.Image
import androidx.glance.ImageProvider
import com.example.R

class StationWidget(private val isDark: Boolean) : GlanceAppWidget() {

    override val sizeMode = androidx.glance.appwidget.SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as App
        val repository = app.stationRepository
        
        provideContent {
            val currentTab = currentState(key = intPreferencesKey("currentTab")) ?: 0
            val allStations by repository.allStations.collectAsState(initial = emptyList())
            val favoriteStations by repository.favoriteStations.collectAsState(initial = emptyList())
            val allCampaigns by repository.allCampaigns.collectAsState(initial = emptyList())
            
            val bgColor = if (isDark) Color(0xFF161616) else Color(0xFFF8F9FA)
            val textColor = if (isDark) Color.White else Color(0xFF1A1A1A)
            
            val size = androidx.glance.LocalSize.current
            val useIcons = size.width < 180.dp
            
            Column(
                modifier = GlanceModifier.fillMaxSize().background(bgColor).padding(12.dp)
            ) {
                // Top Navigation Row with 3 tabs side by side
                Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TabItem("Tümü", currentTab == 0, 0, isDark, textColor, GlanceModifier.defaultWeight(), useIcons, R.drawable.ic_list)
                    Spacer(modifier = GlanceModifier.width(4.dp))
                    TabItem("Favoriler", currentTab == 1, 1, isDark, textColor, GlanceModifier.defaultWeight(), useIcons, R.drawable.ic_favorite)
                    Spacer(modifier = GlanceModifier.width(4.dp))
                    TabItem("Kampanya", currentTab == 2, 2, isDark, textColor, GlanceModifier.defaultWeight(), useIcons, R.drawable.ic_campaign)
                }
                Spacer(modifier = GlanceModifier.height(12.dp))
                
                when (currentTab) {
                    0 -> StationListWidget(allStations, isDark)
                    1 -> StationListWidget(favoriteStations, isDark)
                    2 -> CampaignListWidget(allCampaigns, isDark)
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun TabItem(label: String, isSelected: Boolean, tabIndex: Int, isDark: Boolean, textColor: Color, modifier: GlanceModifier = GlanceModifier, useIcons: Boolean = false, iconRes: Int = 0) {
    val weight = if (isSelected) FontWeight.Bold else FontWeight.Normal
    val bg = if (isDark) {
        if (isSelected) R.drawable.widget_card_bg_active else R.drawable.widget_card_bg
    } else {
        if (isSelected) R.drawable.widget_card_bg_light_active else R.drawable.widget_card_bg_light
    }

    Column(
        modifier = modifier
            .background(ImageProvider(bg))
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .clickable(actionRunCallback<ChangeTabAction>(actionParametersOf(
                ChangeTabAction.tabKey to tabIndex, ChangeTabAction.isDarkKey to isDark
            ))),
        verticalAlignment = Alignment.CenterVertically,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (useIcons && iconRes != 0) {
            val iconTint = if (isSelected) ColorProvider(textColor) else ColorProvider(Color.Gray)
            Image(
                provider = ImageProvider(iconRes),
                contentDescription = label,
                modifier = GlanceModifier.size(18.dp),
                colorFilter = androidx.glance.ColorFilter.tint(iconTint)
            )
        } else {
            Text(
                text = label,
                style = TextStyle(color = ColorProvider(textColor), fontWeight = weight, fontSize = 12.sp)
            )
        }
    }
}

@androidx.compose.runtime.Composable
fun StationListWidget(stations: List<Station>, isDark: Boolean) {
    val cardBg = if (isDark) R.drawable.widget_card_bg else R.drawable.widget_card_bg_light
    val primaryText = if (isDark) Color.White else Color(0xFF1A1A1A)
    val context = LocalContext.current
    
    if (stations.isEmpty()) {
        Text("İstasyon bulunamadı.", style = TextStyle(color = ColorProvider(Color.Gray)))
    } else {
        LazyColumn(modifier = GlanceModifier.fillMaxWidth()) {
            items(stations) { station ->
                Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(ImageProvider(cardBg))
                            .padding(12.dp)
                    ) {
                        val bitmap = remember(station.id) {
                            try {
                                val assetName = when(station.id) {
                                "tesla", "tesla_other" -> "logo_tesla.svg"
                                "zes" -> "logo_zes.webp"
                                "wat" -> "logo_wat.webp"
                                "trugo" -> "logo_trugo.jpg"
                                "shell" -> "logo_shell.svg"
                                "oncharge" -> "logo_oncharge.webp"
                                "voltrun" -> "logo_voltrun.webp"
                                "esarj" -> "logo_esarj.jpg"
                                "enyakit" -> "logo_enyakit.webp"
                                "beefull" -> "logo_beefull.webp"
                                "bessarj" -> "logo_bessarj.webp"
                                "astor" -> "logo_astor.png"
                                "aksa" -> "logo_aksa.jpg"
                                "lumicle" -> "logo_lumicle.png"
                                else -> null
                            }
                            assetName?.let {
                                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                                val bmp = BitmapFactory.decodeStream(context.assets.open(it), null, opts)
                                bmp?.let { Bitmap.createScaledBitmap(it, 64, 64, true) }
                            }
                        } catch (e: Exception) { null }
                    }

                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        if (bitmap != null) {
                            Image(provider = ImageProvider(bitmap), contentDescription = station.name, modifier = GlanceModifier.size(32.dp).background(Color.White).padding(4.dp))
                        } else {
                            val brandColor = if (isDark) Color(0xFF333333) else Color(0xFFE0E0E0)
                            Column(modifier = GlanceModifier.size(32.dp).background(brandColor), verticalAlignment = Alignment.CenterVertically, horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(station.name.take(1).uppercase(), style = TextStyle(color = ColorProvider(Color.White), fontWeight = FontWeight.Bold, fontSize = 14.sp))
                            }
                        }
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Text(station.name, style = TextStyle(color = ColorProvider(primaryText), fontWeight = FontWeight.Bold, fontSize = 14.sp), modifier = GlanceModifier.defaultWeight())
                        if (station.isFavorite) {
                            Text("⭐", style = TextStyle(color = ColorProvider(Color(0xFFFFC107))))
                        }
                    }
                    Spacer(modifier = GlanceModifier.height(8.dp))
                    Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        if (station.acPrice != null) {
                            Image(provider = ImageProvider(R.drawable.ic_ac), contentDescription = "AC", modifier = GlanceModifier.size(16.dp))
                            Spacer(modifier = GlanceModifier.width(4.dp))
                            Text("₺${station.acPrice}  ", style = TextStyle(color = ColorProvider(Color(0xFF64B5F6))))
                        }
                        if (station.dcPrice != null) {
                            Image(provider = ImageProvider(R.drawable.ic_dc), contentDescription = "DC", modifier = GlanceModifier.size(16.dp))
                            Spacer(modifier = GlanceModifier.width(4.dp))
                            Text("₺${station.dcPrice}  ", style = TextStyle(color = ColorProvider(Color(0xFF81C784))))
                        }
                        if (station.hpcPrice != null) {
                            Image(provider = ImageProvider(R.drawable.ic_hpc), contentDescription = "HPC", modifier = GlanceModifier.size(16.dp))
                            Spacer(modifier = GlanceModifier.width(4.dp))
                            Text("₺${station.hpcPrice}", style = TextStyle(color = ColorProvider(Color(0xFFB39DDB))))
                        }
                    }
                }
                }
            }
        }
    }
}

@androidx.compose.runtime.Composable
fun CampaignListWidget(campaigns: List<Campaign>, isDark: Boolean) {
    val cardBg = if (isDark) R.drawable.widget_card_bg else R.drawable.widget_card_bg_light
    val primaryText = if (isDark) Color.White else Color(0xFF1A1A1A)
    val descText = if (isDark) Color(0xFFE0E0E0) else Color(0xFF424242)
    val promoText = if (isDark) Color(0xFFCE93D8) else Color(0xFF8E24AA)

    if (campaigns.isEmpty()) {
        Text("Kampanya bulunamadı.", style = TextStyle(color = ColorProvider(Color.Gray)))
    } else {
        LazyColumn(modifier = GlanceModifier.fillMaxWidth()) {
            items(campaigns) { campaign ->
                Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Column(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .background(ImageProvider(cardBg))
                            .padding(12.dp)
                    ) {
                        Text(campaign.title, style = TextStyle(color = ColorProvider(primaryText), fontWeight = FontWeight.Bold))
                        Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(campaign.description, style = TextStyle(color = ColorProvider(descText)))
                    if (campaign.promoCode != null) {
                        Spacer(modifier = GlanceModifier.height(8.dp))
                        Text("Kod: ${campaign.promoCode}", style = TextStyle(color = ColorProvider(promoText), fontWeight = FontWeight.Bold))
                    }
                }
                }
            }
        }
    }
}

class ChangeTabAction : ActionCallback {
    companion object {
        val tabKey = ActionParameters.Key<Int>("tabActionKey")
        val isDarkKey = ActionParameters.Key<Boolean>("isDarkKey")
    }
    
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val newTab = parameters[tabKey] ?: 0
        val isDark = parameters[isDarkKey] ?: true
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[intPreferencesKey("currentTab")] = newTab
        }
        StationWidget(isDark).update(context, glanceId)
    }
}

class StationLightWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StationWidget(isDark = false)
}

class StationDarkWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = StationWidget(isDark = true)
}
