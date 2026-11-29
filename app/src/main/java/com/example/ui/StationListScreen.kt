package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Station
import com.example.ui.components.EvChargingTypeIcon
import com.example.ui.theme.*

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun StationListScreen(
    stations: List<Station>,
    onToggleFavorite: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {}
) {
    val state = rememberPullRefreshState(isRefreshing, onRefresh)
    
    Box(modifier = modifier.fillMaxSize().pullRefresh(state)) {
        if (stations.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Arama kriterine uygun istasyon bulunamadı.", 
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(stations, key = { it.id }) { station ->
                    StationCard(station, onToggleFavorite)
                }
            }
        }
        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = state,
            modifier = Modifier.align(Alignment.TopCenter),
            contentColor = MaterialTheme.colorScheme.primary,
            backgroundColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun StationCard(station: Station, onToggleFavorite: (String, Boolean) -> Unit) {
    val isTesla = station.id.startsWith("tesla")
    
    // Detect dark scheme dynamically based on background color luminance or simple triggers
    val isDark = MaterialTheme.colorScheme.background.red < 0.2f && MaterialTheme.colorScheme.background.blue < 0.2f
    val isOled = MaterialTheme.colorScheme.background == Color(0xFF000000)

    val cardBackground = when {
        isOled -> Color(0xFF000000) // OLED tam siyah
        isDark -> Color(0xFF0F172A) // Siyah temada siyah/koyu
        else -> Color.White // Beyaz temada beyaz
    }

    val cardBorder = when {
        isOled -> Color(0xFF1E293B)
        isDark -> Color(0xFF334155)
        else -> when (station.id) {
            "tesla", "tesla_other" -> Color(0xFFFECDD3)
            "zes" -> Color(0xFFFDE68A)
            "trugo" -> Color(0xFFCCFBF1)
            "esarj" -> Color(0xFFBFDBFE)
            "wat" -> Color(0xFFC7D2FE)
            "bessarj" -> Color(0xFFF5D0FE)
            "enyakit" -> Color(0xFFBBF7D0)
            "astor" -> Color(0xFFE2E8F0)
            "voltrun" -> Color(0xFFE9D5FF)
            "oncharge" -> Color(0xFFFFEDD5)
            "beefull" -> Color(0xFFFEF08A)
            "shell" -> Color(0xFFFECDD3)
            "aksa" -> Color(0xFFBAE6FD)
            "lumicle" -> Color(0xFFBBF7D0)
            else -> MaterialTheme.colorScheme.outlineVariant
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        border = BorderStroke(1.2.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    val logoAsset = when (station.id) {
                        "tesla" -> "logo_tesla.svg"
                        "tesla_other" -> "logo_tesla.svg"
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
                    
                    val logoBgColor = when {
                        isOled -> Color(0xFF000000)
                        isDark -> Color(0xFF000000)
                        else -> Color(0xFFFFFFFF)
                    }
                    val logoBorderColor = when {
                        isOled -> Color(0xFF1E293B)
                        isDark -> Color(0xFF334155)
                        else -> Color(0xFFE2E8F0)
                    }

                    if (logoAsset != null) {
                        coil.compose.AsyncImage(
                            model = "file:///android_asset/$logoAsset",
                            contentDescription = station.name,
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(logoBgColor)
                                .border(1.dp, logoBorderColor, CircleShape)
                                .padding(4.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        // Dynamic beautifully-colored circular initials badge
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .border(1.dp, logoBorderColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = station.name.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column {
                        Text(
                            text = station.name, 
                            style = MaterialTheme.typography.titleMedium, 
                            fontWeight = FontWeight.Bold, 
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isTesla) "Supercharger • 250kW+" else "Şarj İstasyonu", 
                            style = MaterialTheme.typography.bodySmall, 
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                IconButton(
                    onClick = { onToggleFavorite(station.id, !station.isFavorite) },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (station.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favoriye al",
                        tint = if (station.isFavorite) BrandTesla else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                    PriceMiniRow("AC", station.acPrice)
                    PriceMiniRow("DC", station.dcPrice)
                    PriceMiniRow("HPC", station.hpcPrice)
                }
                station.parkingFee?.let { ParkingFeeBadge(hasFee = it, isDark = isDark || isOled) }
            }
        }
    }
}

/** İşgaliye bedeli göstergesi: kartın sağ alt köşesinde "Var" (amber) veya "Yok" (yeşil). */
@Composable
fun ParkingFeeBadge(hasFee: Boolean, isDark: Boolean) {
    val bg = when {
        hasFee && isDark -> Color(0xFF3B2A0A)
        hasFee -> Color(0xFFFEF3C7)
        isDark -> Color(0xFF0B2E1A)
        else -> Color(0xFFDCFCE7)
    }
    val fg = when {
        hasFee && isDark -> Color(0xFFFCD34D)
        hasFee -> Color(0xFF92400E)
        isDark -> Color(0xFF86EFAC)
        else -> Color(0xFF166534)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .border(1.6.dp, fg, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "P", color = fg, fontSize = 13.sp, fontWeight = FontWeight.Black)
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(text = "İşgaliye", color = fg, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        Text(text = if (hasFee) "Var" else "Yok", color = fg, fontSize = 14.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
fun PriceMiniRow(type: String, price: String?) {
    if (price.isNullOrBlank()) return
    
    val chargeType = when (type) {
        "AC" -> ChargeType.AC
        "DC" -> ChargeType.DC
        else -> ChargeType.HPC
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        EvChargingTypeIcon(
            type = chargeType,
            sizeDp = 20.dp
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "$type: ", 
            fontSize = 12.sp, 
            fontWeight = FontWeight.Bold, 
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (price.contains("₺")) price else "₺$price", 
            fontSize = 14.sp, 
            fontWeight = FontWeight.Bold, 
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
