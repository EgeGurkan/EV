package com.example.ui

import androidx.compose.animation.animateColorAsState
import com.example.ui.components.EvChargingTypeIcon
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.theme.BrandEsarj

enum class Screen(val route: String) {
    List("list"),
    Favorites("favorites"),
    Campaigns("campaigns"),
    Settings("settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route ?: Screen.List.route

    var isSearchActive by remember { mutableStateOf(false) }

    // Synchronize closing search on screen changes
    LaunchedEffect(currentRoute) {
        isSearchActive = false
        viewModel.updateSearchQuery("")
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                TopAppBar(
                    navigationIcon = {
                        if (currentRoute == Screen.Settings.route) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                            }
                        }
                    },
                    title = {
                        if (isSearchActive && (currentRoute == Screen.List.route || currentRoute == Screen.Favorites.route)) {
                            // High fidelity, inline, non-blocking on-screen search text field
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = { viewModel.updateSearchQuery(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                placeholder = { Text("Firma veya istasyon ara...", fontSize = 14.sp) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(20.dp)) },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        isSearchActive = false
                                        viewModel.updateSearchQuery("")
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(100),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = Color.Transparent
                                )
                            )
                        } else if (currentRoute == Screen.Settings.route) {
                            // Empty title, just back button via navigationIcon
                        } else if (currentRoute == Screen.Campaigns.route) {
                            Text(
                                text = "Kampanyalar",
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            // EV Status Filter row with AC / DC / HPC icon indicators!
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterBadgeChip(
                                    selected = uiState.selectedFilters.contains(ChargeType.AC),
                                    onClick = { viewModel.toggleFilter(ChargeType.AC) },
                                    label = "AC",
                                    type = ChargeType.AC
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                FilterBadgeChip(
                                    selected = uiState.selectedFilters.contains(ChargeType.DC),
                                    onClick = { viewModel.toggleFilter(ChargeType.DC) },
                                    label = "DC",
                                    type = ChargeType.DC
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                FilterBadgeChip(
                                    selected = uiState.selectedFilters.contains(ChargeType.HPC),
                                    onClick = { viewModel.toggleFilter(ChargeType.HPC) },
                                    label = "HPC",
                                    type = ChargeType.HPC
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentRoute != Screen.Settings.route) {
                            if (!isSearchActive && (currentRoute == Screen.List.route || currentRoute == Screen.Favorites.route)) {
                                IconButton(
                                    onClick = { isSearchActive = true },
                                    modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(22.dp))
                                ) {
                                    Icon(Icons.Default.Search, contentDescription = "Ara", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            IconButton(onClick = { viewModel.refreshData() }, modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(22.dp))) {
                                Icon(Icons.Default.Refresh, contentDescription = "Yenile", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { navController.navigate(Screen.Settings.route) }, modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(22.dp))) {
                                Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
                if (currentRoute == Screen.List.route || currentRoute == Screen.Favorites.route) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (currentRoute == Screen.List.route) "Birim Fiyatlar" else "Favoriler", 
                            style = MaterialTheme.typography.headlineSmall, 
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        // Dynamic, real-time website last refresh date replaced CANLI badge!
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Güncellendi: ${uiState.lastUpdatedTime}", 
                                fontSize = 11.sp, 
                                fontWeight = FontWeight.Bold, 
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), tonalElevation = 0.dp) {
                // Interactive bottom tab buttons with delightful elastic kinetic bounce movement!
                AnimatedNavigationBarItem(
                    selected = currentRoute == Screen.List.route,
                    onClick = { 
                        viewModel.updateSearchQuery("")
                        navController.navigate(Screen.List.route) { launchSingleTop = true } 
                    },
                    icon = Icons.AutoMirrored.Filled.List,
                    label = "Liste"
                )
                AnimatedNavigationBarItem(
                    selected = currentRoute == Screen.Favorites.route,
                    onClick = { 
                        viewModel.updateSearchQuery("")
                        navController.navigate(Screen.Favorites.route) { launchSingleTop = true } 
                    },
                    icon = Icons.Default.Favorite,
                    label = "Favoriler"
                )
                AnimatedNavigationBarItem(
                    selected = currentRoute == Screen.Campaigns.route,
                    onClick = { 
                        viewModel.updateSearchQuery("")
                        navController.navigate(Screen.Campaigns.route) { launchSingleTop = true } 
                    },
                    icon = Icons.Default.Campaign,
                    label = "Kampanya",
                    badge = { if (uiState.hasUnreadCampaigns) Badge() }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.List.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.List.route) {
                StationListScreen(
                    stations = uiState.stations,
                    onToggleFavorite = viewModel::toggleFavorite,
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { viewModel.refreshData() }
                )
            }
            composable(Screen.Favorites.route) {
                StationListScreen(
                    stations = uiState.favoriteStations,
                    onToggleFavorite = viewModel::toggleFavorite,
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { viewModel.refreshData() }
                )
            }
            composable(Screen.Campaigns.route) {
                CampaignsScreen(
                    campaigns = uiState.campaigns,
                    onMarkAsRead = viewModel::markCampaignsRead,
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { viewModel.refreshData() }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    themeMode = uiState.themeMode,
                    onThemeModeChange = viewModel::setThemeMode,
                    refreshOnStartup = uiState.refreshOnStartup,
                    onRefreshOnStartupChange = viewModel::setRefreshOnStartup,
                    refreshInterval = uiState.refreshInterval,
                    onRefreshIntervalChange = viewModel::setRefreshInterval
                )
            }
        }
    }
}

// Interactive helper layout component for dynamic spring scale/rotating tab icons
@Composable
fun RowScope.AnimatedNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
    badge: @Composable (() -> Unit)? = null
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.25f else 1.0f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "tab_scale"
    )
    val rotation by animateFloatAsState(
        targetValue = if (selected) -6f else 0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow),
        label = "tab_rotation"
    )
    val activeColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "tab_color"
    )

    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Box(
                modifier = Modifier.graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    rotationZ = rotation
                )
            ) {
                if (badge != null) {
                    BadgedBox(badge = { badge() }) {
                        Icon(icon, contentDescription = label, tint = activeColor)
                    }
                } else {
                    Icon(icon, contentDescription = label, tint = activeColor)
                }
            }
        },
        label = {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = activeColor
            )
        },
        colors = NavigationBarItemDefaults.colors(
            indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    )
}

// Beautifully stylized custom Filter badges with cute micro rounded shapes
@Composable
fun FilterBadgeChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String,
    type: ChargeType
) {
    val containerCol by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        label = "chip_bg"
    )
    val labelCol by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        label = "chip_text"
    )

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(containerCol)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EvChargingTypeIcon(
            type = type,
            sizeDp = 16.dp
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, color = labelCol, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
    }
}

private fun Modifier.sizeModifier(): Modifier = this.size(20.dp)
