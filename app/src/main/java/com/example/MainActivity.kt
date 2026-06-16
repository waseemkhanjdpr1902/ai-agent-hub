package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AgentHubViewModel

enum class NavigationTab {
    Discover,
    Architect,
    Bookmarks,
    PwaHub,
    Membership
}

class MainActivity : ComponentActivity() {
    private val viewModel: AgentHubViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle native back presses nicely for detail overlay
        val dispatcher = onBackPressedDispatcher
        val backCallback = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() {
                viewModel.setSelectedProject(null)
            }
        }
        dispatcher.addCallback(this, backCallback)

        setContent {
            MyApplicationTheme {
                val userPlan by viewModel.userPlan.collectAsState()
                var currentTab by remember { mutableStateOf(NavigationTab.Discover) }
                val selectedProject by viewModel.selectedProject.collectAsState()

                // Dynamically enable/disable system back button handler
                LaunchedEffect(selectedProject) {
                    backCallback.isEnabled = selectedProject != null
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Only render bottom nav if no active full-screen detail is selected
                        if (selectedProject == null) {
                            CyberpunkBottomNavigation(
                                currentTab = currentTab,
                                onTabSelected = { currentTab = it }
                            )
                        }
                    },
                    containerColor = CyberBg
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Screen router with beautiful slide-transition alignments
                        Crossfade(targetState = currentTab, label = "tab_transition") { tab ->
                            when (tab) {
                                NavigationTab.Discover -> {
                                    DashboardScreen(
                                        viewModel = viewModel,
                                        onNavigateToDetail = { viewModel.setSelectedProject(it) },
                                        onNavigateToUpgrade = { currentTab = NavigationTab.Membership }
                                    )
                                }
                                NavigationTab.Architect -> {
                                    ArchitectScreen(
                                        viewModel = viewModel,
                                        onNavigateToDetail = { viewModel.setSelectedProject(it) }
                                    )
                                }
                                NavigationTab.Bookmarks -> {
                                    BookmarksScreen(
                                        viewModel = viewModel,
                                        onNavigateToDetail = { viewModel.setSelectedProject(it) }
                                    )
                                }
                                NavigationTab.PwaHub -> {
                                    PwaConsoleScreen(
                                        viewModel = viewModel
                                    )
                                }
                                NavigationTab.Membership -> {
                                    SubscriptionScreen(
                                        viewModel = viewModel
                                    )
                                }
                            }
                        }

                        // Seamless animated detail screen overlay
                        AnimatedVisibility(
                            visible = selectedProject != null,
                            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                        ) {
                            ProjectDetailScreen(
                                viewModel = viewModel,
                                onNavigateBack = { viewModel.setSelectedProject(null) },
                                onNavigateToUpgrade = {
                                    viewModel.setSelectedProject(null)
                                    currentTab = NavigationTab.Membership
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CyberpunkBottomNavigation(
    currentTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp))
            .testTag("cyberpunk_bottom_nav"),
        color = Color(0xFFEFF2EB),
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Default.Search,
                label = "Discover",
                isSelected = currentTab == NavigationTab.Discover,
                onClick = { onTabSelected(NavigationTab.Discover) },
                modifier = Modifier.testTag("nav_tab_discover")
            )
            BottomNavItem(
                icon = Icons.Default.PlayArrow,
                label = "Architect",
                isSelected = currentTab == NavigationTab.Architect,
                onClick = { onTabSelected(NavigationTab.Architect) },
                modifier = Modifier.testTag("nav_tab_architect")
            )
            BottomNavItem(
                icon = Icons.Default.Favorite,
                label = "My Lab",
                isSelected = currentTab == NavigationTab.Bookmarks,
                onClick = { onTabSelected(NavigationTab.Bookmarks) },
                modifier = Modifier.testTag("nav_tab_bookmarks")
            )
            BottomNavItem(
                icon = Icons.Default.Share,
                label = "PWA Portal",
                isSelected = currentTab == NavigationTab.PwaHub,
                onClick = { onTabSelected(NavigationTab.PwaHub) },
                modifier = Modifier.testTag("nav_tab_pwa")
            )
            BottomNavItem(
                icon = Icons.Default.Star,
                label = "Pro Hub",
                isSelected = currentTab == NavigationTab.Membership,
                onClick = { onTabSelected(NavigationTab.Membership) },
                modifier = Modifier.testTag("nav_tab_membership")
            )
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) Color(0xFFD1E8D1) else Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color(0xFF00210B) else Color(0xFF424940),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isSelected) Color(0xFF00210B) else Color(0xFF424940),
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
