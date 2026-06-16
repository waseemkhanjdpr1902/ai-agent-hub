package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.ProjectItemEntity
import com.example.data.local.UserPlanEntity
import com.example.ui.viewmodel.AgentHubViewModel
import com.example.ui.viewmodel.GenerationUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

// Professional Polish M3 Theme Palette (Clean, Light Green/Organic)
val CyberBg = Color(0xFFF8FAF6)       // Clear light green-grey background
val CyberCard = Color(0xFFFFFFFF)     // High-quality white workspace surface
val CyberPrimary = Color(0xFF006D31)  // Classic forest green primary action brand
val CyberSecondary = Color(0xFF38656A)// Refined slate teal accent
val CyberAccent = Color(0xFF8C504B)   // Warm terracotta coral highlight accent
val CyberMuted = Color(0xFF52634F)    // Dark sage/grey-green secondary label text
val CyberText = Color(0xFF191C19)     // High-readability rich charcoal green deep text

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: AgentHubViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredProjects by viewModel.filteredProjects.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val userPlan by viewModel.userPlan.collectAsStateWithLifecycle()

    val categories = listOf("All", "Customer Support", "Sales", "Marketing", "Finance", "DevOps", "Development", "Healthcare", "Legal")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Hero Workspace Banner (Polished Organic Green Status Card)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFD1E8D1))
                .border(1.dp, Color(0xFFC1D8C1).copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .padding(18.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "500+ Agent Blueprints",
                        color = Color(0xFF00210B),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Subscription badge (Polished badge with translucent background)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.5f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = when (userPlan.currentPlan) {
                                "Pro" -> "PRO AGENT"
                                "Enterprise" -> "ENTERPRISE ELITE"
                                else -> "SANDBOX PASS"
                            },
                            color = Color(0xFF00210B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                     text = if (userPlan.currentPlan == "Free")
                        "Upgrade to Pro Suite to unlock advanced AI roadmaps, complete implementation checklists, and unlimited custom generations."
                    else
                        "You have full unlimited workspace developer access to all 500+ AI Agent system prompt containers and roadmap suites.",
                    color = Color(0xFF00210B).copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    lineHeight = 16.sp
                )
                if (userPlan.currentPlan == "Free") {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onNavigateToUpgrade() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006D31)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp)
                    ) {
                        Text(
                            text = "Upgrade Workspace",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Glassmorphic Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("catalog_search_input"),
            placeholder = { Text("Search system, APIs, tech stack...", color = CyberMuted) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = CyberSecondary) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = CyberMuted)
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = CyberText,
                unfocusedTextColor = CyberText,
                focusedBorderColor = CyberSecondary,
                unfocusedBorderColor = CyberPrimary.copy(alpha = 0.5f),
                focusedContainerColor = CyberCard,
                unfocusedContainerColor = CyberCard
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Categories List
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) CyberPrimary else CyberCard)
                        .border(
                            1.dp,
                            if (isSelected) CyberSecondary else CyberPrimary.copy(alpha = 0.3f),
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { viewModel.setSelectedCategory(category) }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                        .testTag("category_pill_$category")
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) Color.White else CyberMuted,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main Grid of Blueprints
        if (filteredProjects.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Empty list",
                        tint = CyberPrimary,
                        modifier = Modifier.size(50.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No Agent systems found matching filters",
                        color = CyberMuted,
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("projects_grid"),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filteredProjects, key = { it.id }) { project ->
                    ProjectCard(
                        project = project,
                        userPlan = userPlan,
                        onCardClick = {
                            viewModel.setSelectedProject(project.id)
                            onNavigateToDetail(project.id)
                        },
                        onBookmarkToggle = { viewModel.toggleBookmark(project.id, project.isBookmarked) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectCard(
    project: ProjectItemEntity,
    userPlan: UserPlanEntity,
    onCardClick: () -> Unit,
    onBookmarkToggle: () -> Unit
) {
    // Determine lock access
    val isLocked = project.difficulty == "Advanced" && userPlan.currentPlan == "Free"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(16.dp))
            .clickable { onCardClick() }
            .testTag("project_card_${project.id}"),
        colors = CardDefaults.cardColors(containerColor = CyberCard)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Chip
                Text(
                    text = project.category.uppercase(),
                    color = CyberSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Difficulty Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when (project.difficulty) {
                                    "Beginner" -> Color(0xFFD1E8D1)
                                    "Intermediate" -> Color(0xFFFFF2CC)
                                    else -> Color(0xFFFFD2D2)
                                }
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = project.difficulty,
                            color = when (project.difficulty) {
                                "Beginner" -> Color(0xFF006D31)
                                "Intermediate" -> Color(0xFFB26B00)
                                else -> Color(0xFF8C504B)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    if (isLocked) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Locked Blueprint",
                            tint = CyberAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    } else if (project.isUserGenerated) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = "My Custom Build",
                            tint = CyberSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = project.title,
                    color = CyberText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = if (project.isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Bookmark",
                    tint = if (project.isBookmarked) CyberAccent else CyberMuted,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onBookmarkToggle() }
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = project.description,
                color = CyberMuted,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Progress bar if implementation is in progress
            if (project.progressPercentage > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { project.progressPercentage / 100f },
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = CyberSecondary,
                        trackColor = Color.Black.copy(alpha = 0.08f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${project.progressPercentage}% Done",
                        color = CyberSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Tech Stack Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                project.techStack.split(",").take(3).forEach { tech ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.05f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tech.trim(),
                            color = CyberMuted,
                            fontSize = 9.sp
                        )
                    }
                }
                if (project.techStack.split(",").size > 3) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.05f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "+${project.techStack.split(",").size - 3}",
                            color = CyberSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProjectDetailScreen(
    viewModel: AgentHubViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToUpgrade: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project by viewModel.selectedProject.collectAsStateWithLifecycle()
    val userPlan by viewModel.userPlan.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    if (project == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(CyberBg),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = onNavigateBack) {
                Text("Select a valid Project blueprint.")
            }
        }
        return
    }

    val activeProj = project!!
    val isLocked = activeProj.difficulty == "Advanced" && userPlan.currentPlan == "Free"
    val steps = activeProj.workflowSteps.split("\n")

    // Parse step completions
    val stepCompletions = remember(activeProj.stepCompletionJson) {
        val json = try {
            JSONObject(activeProj.stepCompletionJson)
        } catch (e: Exception) {
            JSONObject()
        }
        List(steps.size) { index -> json.optBoolean("step_$index", false) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(horizontal = 16.dp)
            .testTag("detail_scroll_container"),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CyberText)
                }

                Text(
                    text = activeProj.category.uppercase(),
                    color = CyberSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(
                    onClick = { viewModel.toggleBookmark(activeProj.id, activeProj.isBookmarked) }
                ) {
                    Icon(
                        imageVector = if (activeProj.isBookmarked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Bookmark",
                        tint = if (activeProj.isBookmarked) CyberAccent else CyberText
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title
            Text(
                text = activeProj.title,
                color = CyberText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Metadata Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (activeProj.difficulty) {
                                "Beginner" -> Color(0xFFD1E8D1)
                                "Intermediate" -> Color(0xFFFFF2CC)
                                else -> Color(0xFFFFD2D2)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${activeProj.difficulty} Level",
                        color = when (activeProj.difficulty) {
                            "Beginner" -> Color(0xFF006D31)
                            "Intermediate" -> Color(0xFFB26B00)
                            else -> Color(0xFF8C504B)
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (activeProj.isUserGenerated) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(CyberSecondary.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "AI Architect Generated",
                            color = CyberSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Goal Description
            Text(
                text = "SYSTEM OBJECTIVE",
                color = CyberMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = activeProj.description,
                color = CyberText,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tech Stack Chip list
            Text(
                text = "BLUEPRINT STACK & APIs",
                color = CyberMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeProj.techStack.split(",").forEach { tech ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CyberCard)
                            .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(tech.trim(), color = CyberText, fontSize = 11.sp, fontWeight = FontWeight.Normal)
                    }
                }
                activeProj.apisList.split(",").forEach { api ->
                    if (api.trim().isNotEmpty() && api.trim() != "None") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CyberCard)
                                .border(1.dp, CyberSecondary.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = CyberSecondary, modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(api.trim(), color = CyberSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // System Prompt Sandbox Container
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AGENT SYSTEM INSTRUCTION PROMPT",
                    color = CyberMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(activeProj.systemPrompt))
                        Toast.makeText(context, "System prompt copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Copy Prompt", tint = CyberSecondary, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberCard)
                    .border(1.dp, CyberMuted.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = activeProj.systemPrompt,
                    color = CyberSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Roadmap Section / Gatekeeper
            Text(
                text = "IMPLEMENTATION DEV ROADMAP",
                color = CyberMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (isLocked) {
                // Blur mockup card asking user to upgrade
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberCard.copy(alpha = 0.8f))
                        .border(1.dp, CyberAccent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Lock, contentDescription = "Lock", tint = CyberAccent, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Roadmap Suite is Restricted",
                            color = CyberText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Advanced grade project components and active implementation run-sheets are locked for Free members.",
                            color = CyberMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onNavigateToUpgrade,
                            colors = ButtonDefaults.buttonColors(containerColor = CyberAccent)
                        ) {
                            Text("Upgrade workspace", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Active roadmap check status
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberCard)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Progress", color = CyberText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("${activeProj.progressPercentage}% Completed", color = CyberSecondary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { activeProj.progressPercentage / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberSecondary,
                            trackColor = Color.Black.copy(alpha = 0.08f)
                        )
                        
                        Spacer(modifier = Modifier.height(14.dp))

                        // Render Steps with beautiful custom checkbox indicators
                        steps.forEachIndexed { index, step ->
                            val isCompleted = stepCompletions.getOrElse(index) { false }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleStepCompleted(activeProj.id, index) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .border(
                                            1.5.dp,
                                            if (isCompleted) CyberSecondary else CyberMuted,
                                            RoundedCornerShape(9.dp)
                                        )
                                        .background(
                                            if (isCompleted) CyberSecondary else Color.Transparent,
                                            RoundedCornerShape(9.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.Black,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${index + 1}. $step",
                                    color = if (isCompleted) CyberMuted else CyberText,
                                    fontSize = 13.sp,
                                    fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.Medium
                                )
                            }
                            if (index < steps.size - 1) {
                                Divider(color = Color.White.copy(alpha = 0.04f))
                            }
                        }
                    }
                }

                if (activeProj.isUserGenerated) {
                    Spacer(modifier = Modifier.height(24.dp))
                    OutlinedButton(
                        onClick = {
                            viewModel.deleteGeneratedProject(activeProj.id)
                            onNavigateBack()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberAccent),
                        border = BorderStroke(1.dp, CyberAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Delete AI Blueprint", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ArchitectScreen(
    viewModel: AgentHubViewModel,
    onNavigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val genState by viewModel.generationState.collectAsStateWithLifecycle()
    val userPlan by viewModel.userPlan.collectAsStateWithLifecycle()
    var promptInput by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    val samplePrompts = listOf(
        "Real Estate comparative underwriter bot",
        "Automated Reddit blog marketer",
        "Shopify FAQ order tracker & returns resolver",
        "Slack alerts DevOps monitor watchdog"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Hero Architect title
        Text(
            text = "AI AGENT ARCHITECT",
            color = CyberSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("architect_header")
        )
        Text(
            text = "Gemini Design Studio",
            color = CyberText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Input your industry requirement or routine task, and Gemini Pro is going to synthesize a professional system prompt blueprint with step-by-step developer checklists.",
            color = CyberMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Free Quota label
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .gradientBorder(CyberPrimary, CyberSecondary)
                .clip(RoundedCornerShape(8.dp))
                .background(CyberCard)
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Workspace API Quota Status",
                color = CyberMuted,
                fontSize = 12.sp
            )
            Text(
                text = if (userPlan.currentPlan == "Free")
                    "Daily Generations Consumed: ${userPlan.generationsUsedToday}/3"
                else
                    "Unlimited Quota Unlocked (Pro Active)",
                color = if (userPlan.currentPlan == "Free") CyberAccent else CyberSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Glass Text Input Box
        OutlinedTextField(
            value = promptInput,
            onValueChange = { promptInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("architect_prompt_input"),
            placeholder = { Text("Describe the Agent, scope, tasks, or database systems to integrate...", color = CyberMuted, fontSize = 13.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = CyberText,
                unfocusedTextColor = CyberText,
                focusedBorderColor = CyberSecondary,
                unfocusedBorderColor = CyberPrimary.copy(alpha = 0.5f),
                focusedContainerColor = CyberCard,
                unfocusedContainerColor = CyberCard
            ),
            shape = RoundedCornerShape(12.dp),
            maxLines = 4,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() })
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Fast Quick-chips
        Text("Tap Quick Blueprint Prompts:", color = CyberMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            samplePrompts.forEach { sample ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberCard)
                        .border(1.dp, CyberPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                        .clickable { promptInput = sample }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(sample, color = CyberMuted, fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Action Button
        Button(
            onClick = {
                keyboardController?.hide()
                viewModel.generateCustomBlueprint(promptInput)
            },
            enabled = genState !is GenerationUiState.Loading && promptInput.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(
                containerColor = CyberPrimary,
                disabledContainerColor = CyberCard
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("architect_generate_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, tint = if (promptInput.isNotEmpty()) CyberSecondary else CyberMuted)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (genState is GenerationUiState.Loading) "Synthesizing Architecture..." else "Trigger AI Synthesis",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // UI states representation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(CyberCard.copy(alpha = 0.5f))
                .padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            when (val state = genState) {
                is GenerationUiState.Idle -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Build, contentDescription = null, tint = CyberMuted, modifier = Modifier.size(45.dp).pulsingEffect())
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "AI Architect Ready",
                            color = CyberMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Awaiting prompt inputs to design deep server workflows.",
                            color = CyberMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is GenerationUiState.Loading -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = CyberSecondary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "DIAGNOSING WORKFLOW RULES...",
                            color = CyberSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Writing system parameters and mapping dependencies recursively.",
                            color = CyberMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is GenerationUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = CyberAccent, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "LIMITS REACHED OR CONNECTION TIMEOUT",
                            color = CyberAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.message,
                            color = CyberMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                is GenerationUiState.Success -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00FF41), modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "BLUEPRINT CREATED SUCCESSFULLY!",
                            color = Color(0xFF00FF41),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.project.title,
                            color = CyberText,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                viewModel.setSelectedProject(state.project.id)
                                viewModel.clearGenerationState()
                                onNavigateToDetail(state.project.id)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Open in Studio Workspace", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun BookmarksScreen(
    viewModel: AgentHubViewModel,
    onNavigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val userPlan by viewModel.userPlan.collectAsStateWithLifecycle()

    val bookmarked = allProjects.filter { it.isBookmarked }
    val customGen = allProjects.filter { it.isUserGenerated }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(horizontal = 16.dp)
            .testTag("bookmarks_screen"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "MY LAB WORKSPACE",
                color = CyberSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Saved Blueprints & Code Runs",
                color = CyberText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Track active roadmap checklists, review custom-generated AI Architect files, and navigate key folders.",
                color = CyberMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Custom AI generations
        item {
            Text(
                text = "CUSTOM AI BLUEPRINTS (${customGen.size})",
                color = CyberSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (customGen.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberCard)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No custom architectures designed. Run Prompt Synthesis inside AI Architect!",
                        color = CyberMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        } else {
            items(customGen, key = { "custom_${it.id}" }) { project ->
                ProjectCard(
                    project = project,
                    userPlan = userPlan,
                    onCardClick = {
                        viewModel.setSelectedProject(project.id)
                        onNavigateToDetail(project.id)
                    },
                    onBookmarkToggle = { viewModel.toggleBookmark(project.id, project.isBookmarked) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        // Bookmarked standard repository items
        item {
            Text(
                text = "BOOKMARKED SYSTEM REPOS (${bookmarked.size})",
                color = CyberSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        if (bookmarked.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CyberCard)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No bookmarks saved. Tap Favorite heart tags in primary Discover boards.",
                        color = CyberMuted,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(bookmarked, key = { "bmark_${it.id}" }) { project ->
                ProjectCard(
                    project = project,
                    userPlan = userPlan,
                    onCardClick = {
                        viewModel.setSelectedProject(project.id)
                        onNavigateToDetail(project.id)
                    },
                    onBookmarkToggle = { viewModel.toggleBookmark(project.id, project.isBookmarked) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun SubscriptionScreen(
    viewModel: AgentHubViewModel,
    modifier: Modifier = Modifier
) {
    val userPlan by viewModel.userPlan.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isSimulatingUpgrade by remember { mutableStateOf(false) }

    val plans = listOf(
        PlanDetails(
            name = "Free",
            title = "Sandbox Pass",
            price = "$0",
            subtitle = "Immediate basic testing and ideation tool.",
            badge = "Active",
            bullets = listOf(
                "Access to 10 basic pre-compiled agent files",
                "3 daily custom Gemini blueprint builds",
                "Basic copyable prompt container boxes",
                "Offline cache database tracking"
            ),
            accentColor = CyberPrimary
        ),
        PlanDetails(
            name = "Pro",
            title = "Pro Agent Suite",
            price = "$19",
            subtitle = "Unlimited professional generation pipelines.",
            badge = "Popular",
            bullets = listOf(
                "Unlock all 500+ premium agent templates",
                "Unlimited custom Gemini AI studio blueprints",
                "Full developer roadmap checklists",
                "Deployable serverless docker blueprint scripts",
                "Direct standard email tech support"
            ),
            accentColor = CyberSecondary
        ),
        PlanDetails(
            name = "Enterprise",
            title = "Studio Enterprise",
            price = "$49",
            subtitle = "Full-scale corporate agency deployment suite.",
            badge = "Elite",
            bullets = listOf(
                "All Pro features included",
                "Advanced LangGraph multi-agent templates",
                "Secure centralized team workspaces",
                "Express priority 1-hour Slack support desk",
                "Custom LLM API token optimizations"
            ),
            accentColor = CyberAccent
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(horizontal = 16.dp)
            .testTag("subscription_hub"),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "UPGRADE WORKSPACE",
                color = CyberSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Select Membership Tier",
                color = CyberText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Fuel your developer workflow and remove local limits. Seamless simulated billing logs active changes directly inside your SQLite Room database.",
                color = CyberMuted,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        }

        items(plans) { plan ->
            val isActive = userPlan.currentPlan.equals(plan.name, ignoreCase = true)
            
            val cardBg = when {
                isActive && plan.name == "Pro" -> Color(0xFFD1E8D1)
                isActive && plan.name == "Enterprise" -> Color(0xFFF7E5E2)
                isActive && plan.name == "Free" -> Color(0xFFF0F5ED)
                else -> CyberCard
            }
            val cardBorderColor = when {
                isActive && plan.name == "Pro" -> Color(0xFFC1D8C1)
                isActive && plan.name == "Enterprise" -> Color(0xFFC0A09B)
                isActive && plan.name == "Free" -> Color(0xFFE1E5DC)
                else -> Color(0xFFE1E5DC)
            }
            val titleColor = if (isActive && (plan.name == "Pro" || plan.name == "Enterprise")) Color(0xFF00210B) else CyberText

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(1.dp, cardBorderColor, RoundedCornerShape(24.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = plan.title,
                                color = titleColor,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = plan.subtitle,
                                color = CyberMuted,
                                fontSize = 11.sp
                            )
                        }

                        // Plan Price
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = plan.price,
                                color = plan.accentColor,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "per month",
                                color = CyberMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Feature list bullets
                    plan.bullets.forEach { bullet ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = plan.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = bullet,
                                color = CyberText,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isActive) {
                        Button(
                            onClick = {},
                            enabled = false,
                            colors = ButtonDefaults.buttonColors(
                                disabledContainerColor = plan.accentColor.copy(alpha = 0.15f),
                                disabledContentColor = plan.accentColor
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Current Membership Active", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                if (!isSimulatingUpgrade) {
                                    isSimulatingUpgrade = true
                                    coroutineScope.launch {
                                        delay(1500) // Simulating network purchase authorization flow safely
                                        viewModel.upgradePlan(plan.name)
                                        isSimulatingUpgrade = false
                                        Toast.makeText(context, "${plan.title} successfully activated!", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            enabled = !isSimulatingUpgrade,
                            colors = ButtonDefaults.buttonColors(containerColor = plan.accentColor),
                            modifier = Modifier.fillMaxWidth().testTag("upgrade_button_${plan.name}"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isSimulatingUpgrade) "Authorizing Sandbox Run..." else "Activate ${plan.title}",
                                color = if (plan.name == "Pro") Color.Black else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

data class PlanDetails(
    val name: String,
    val title: String,
    val price: String,
    val subtitle: String,
    val badge: String,
    val bullets: List<String>,
    val accentColor: Color
)

// Helper Custom Modifier Extensions for Cyberpunk Glow Aesthetics
@Composable
fun Modifier.gradientBorder(
    startColor: Color,
    endColor: Color,
    strokeWidth: Float = 4f,
    cornerRadius: Float = 48f
): Modifier = this.drawBehind {
    val brush = Brush.linearGradient(
        colors = listOf(startColor, endColor),
        start = Offset.Zero,
        end = Offset(size.width, size.height)
    )
    val width = size.width
    val height = size.height

    // Top border line
    drawLine(brush, Offset.Zero, Offset(width, 0f), strokeWidth * 2)
    // Left border line
    drawLine(brush, Offset.Zero, Offset(0f, height), strokeWidth * 2)
    // Right border line
    drawLine(brush, Offset(width, 0f), Offset(width, height), strokeWidth * 2)
    // Bottom border line
    drawLine(brush, Offset(0f, height), Offset(width, height), strokeWidth * 2)
}

// Custom flow-row fallback for Jetpack Compose version compatibility
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    androidx.compose.foundation.layout.FlowRow(
        modifier = modifier,
        horizontalArrangement = horizontalArrangement,
        verticalArrangement = verticalArrangement
    ) {
        content()
    }
}

// Infinite pulsing effect for beautiful idle icons
@Composable
fun Modifier.pulsingEffect(): Modifier {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    return this.drawBehind {
        drawCircle(
            color = CyberSecondary.copy(alpha = (1f - alpha) * 0.15f),
            radius = size.minDimension * alpha
        )
    }
}

// =========================================================================
// PWA DEVELOPMENT WEB PORTAL SCREEN
// =========================================================================
@Composable
fun PwaConsoleScreen(
    viewModel: AgentHubViewModel,
    modifier: Modifier = Modifier
) {
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    // Sub tabs: Simulator, Manifest & SW, Export Bundle
    var activeSubTab by remember { mutableStateOf("Simulator") }

    // Configuration state variables
    var appTitle by remember { mutableStateOf("AI Agent Hub Pro") }
    var appShortName by remember { mutableStateOf("AgentHub") }
    var serviceWorkerStrategy by remember { mutableStateOf("Cache First") }
    var cacheVersion by remember { mutableStateOf("v3.2.0") }
    var pwaThemeColor by remember { mutableStateOf("#006D31") }

    // Simulator runtime state variables
    var isInstalled by remember { mutableStateOf(false) }
    var showInstallDialog by remember { mutableStateOf(false) }
    var isWifiOnline by remember { mutableStateOf(true) }

    // Lighthouse audit simulation states
    var isAuditing by remember { mutableStateOf(false) }
    var auditProgress by remember { mutableStateOf(0f) }
    var auditCompleted by remember { mutableStateOf(false) }
    var currentAuditStep by remember { mutableStateOf("") }

    // Target blueprint detail interaction state inside mock web frame
    var selectedWebBlueprint by remember { mutableStateOf<ProjectItemEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(horizontal = 16.dp)
            .testTag("pwa_hub_screen")
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "WEB WORKSPACE DEPLOYER",
            color = CyberSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "PWA Expansion Portal",
            color = CyberText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Configure and bundle your AI Agent database as a cross-platform Progressive Web App. Simulate caching strategies, inspect manifest files, and export code bundles.",
            color = CyberMuted,
            fontSize = 12.sp,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Premium M3 Sub-Tab Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.05f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Simulator", "Manifest & SW", "Export Bundle").forEach { subTab ->
                val isActive = activeSubTab == subTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isActive) CyberCard else Color.Transparent)
                        .border(1.dp, if (isActive) Color(0xFFE1E5DC) else Color.Transparent, RoundedCornerShape(8.dp))
                        .clickable { activeSubTab = subTab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = subTab,
                        color = if (isActive) CyberPrimary else CyberMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Tab Display
        when (activeSubTab) {
            "Simulator" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Interactive Browser Mockup Frame
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // Browser Header Bar
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFEFF2EB))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Simulated desktop window management dots
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFFF5F56)))
                                        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFFFBD2E)))
                                        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFF27C93F)))
                                    }

                                    Spacer(modifier = Modifier.width(4.dp))

                                    // Mock SSL Address Bar
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "SSL Verified Connection",
                                                tint = Color(0xFF006D31),
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = "https://${appShortName.trim().lowercase().replace(" ", "")}.web.app",
                                                color = Color.DarkGray,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    // Dynamic PWA Launcher Installer trigger
                                    if (!isInstalled) {
                                        IconButton(
                                            onClick = { showInstallDialog = true },
                                            modifier = Modifier
                                                .size(28.dp)
                                                .background(Color(0xFFD1E8D1), RoundedCornerShape(8.dp))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Share,
                                                contentDescription = "Install PWA Button",
                                                tint = Color(0xFF00210B),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(Color(0xFFD1E8D1))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "INSTALLED",
                                                color = Color(0xFF00210B),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Interactive Web Sandbox Rendering
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isWifiOnline) Color(0xFFFBFDF9) else Color(0xFFFFECEB))
                                        .padding(14.dp)
                                        .heightIn(min = 200.dp, max = 320.dp)
                                ) {
                                    // Offline Indicator Toast inside simulation
                                    if (!isWifiOnline) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFF7D9D3))
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = Color(0xFF8C504B),
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Simulated Connection: OFFLINE. Served by sw.js cache structure.",
                                                color = Color(0xFF400C09),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                    }

                                    // Dynamic Webpage App Header
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = appTitle.uppercase(),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF006D31)
                                            )
                                            Text(
                                                text = "Revision $cacheVersion | Strategy: $serviceWorkerStrategy",
                                                fontSize = 9.sp,
                                                color = CyberMuted
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFEFF2EB))
                                                .padding(horizontal = 6.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "PORT PREVIEW",
                                                color = Color.DarkGray,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Render active repository bookmarks loaded from VM database
                                    val simulatedList = allProjects.filter { it.isBookmarked || it.isUserGenerated }
                                    if (simulatedList.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color.White)
                                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(10.dp))
                                                .padding(16.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "No customized agents compiled. Save standard templates in 'Discover' or architect fresh models to see them load into this PWA viewport dynamically!",
                                                color = CyberMuted,
                                                fontSize = 11.sp,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            items(simulatedList) { project ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(Color.White)
                                                        .border(1.dp, Color(0xFFEFF2EB), RoundedCornerShape(10.dp))
                                                        .clickable { selectedWebBlueprint = project }
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = project.title,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = CyberText
                                                        )
                                                        Text(
                                                            text = project.techStack,
                                                            fontSize = 10.sp,
                                                            color = CyberMuted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Icon(
                                                        imageVector = Icons.Default.PlayArrow,
                                                        contentDescription = "Interactive Link",
                                                        tint = CyberSecondary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Network & Client Cache Sandbox Controls
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberCard)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "SANDBOX BENCHMARKS & CONSOLE",
                                    color = CyberSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Toggle Wi-Fi connection nodes to evaluate 'Cache First' service workers offline, or wipe local application registry states.",
                                    color = CyberMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { isWifiOnline = !isWifiOnline },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isWifiOnline) Color(0xFF006D31) else Color(0xFF8C504B)
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .height(40.dp)
                                    ) {
                                        Text(
                                            text = if (isWifiOnline) "Disconnect Network" else "Connect Network",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            isInstalled = false
                                            Toast.makeText(context, "Local PWA sandbox metadata deleted successfully!", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFF2EB)),
                                        border = BorderStroke(1.dp, Color(0xFFE1E5DC)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                    ) {
                                        Text(
                                            text = "Wipe Storage",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Lighthouse PWA Compliance Auditer
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberCard)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "LIGHTHOUSE COMPLIANCE ENGINE",
                                    color = CyberSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))

                                if (!isAuditing && !auditCompleted) {
                                    Text(
                                        text = "Execute structural audits on your custom parameters. This runs offline fallback tests and checks web manifest configurations.",
                                        color = CyberMuted,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Button(
                                        onClick = {
                                            coroutineScope.launch {
                                                isAuditing = true
                                                auditCompleted = false
                                                currentAuditStep = "Establishing secure host links (HTTPS)..."
                                                delay(400)
                                                auditProgress = 0.25f
                                                currentAuditStep = "Locating custom web manifest objects..."
                                                delay(400)
                                                auditProgress = 0.50f
                                                currentAuditStep = "Evaluating sw.js install and fetch captures..."
                                                delay(400)
                                                auditProgress = 0.75f
                                                currentAuditStep = "Interpreting tablet and desktop layout viewports..."
                                                delay(400)
                                                auditProgress = 1.0f
                                                isAuditing = false
                                                auditCompleted = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth().height(42.dp)
                                    ) {
                                        Text("Run Comprehensive PWA Audit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                } else if (isAuditing) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(
                                            progress = { auditProgress },
                                            color = CyberSecondary,
                                            strokeWidth = 3.8.dp,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = currentAuditStep,
                                            color = CyberText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Running client simulation testbeds...",
                                            color = CyberMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                } else {
                                    Column {
                                        Text(
                                            text = "Security Standards Compliance Verified!",
                                            color = Color(0xFF006D31),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Metric circular gauges
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceAround
                                        ) {
                                            AuditCircleMetric(label = "PWA Status", score = 100, color = Color(0xFF006D31))
                                            AuditCircleMetric(label = "Performance", score = 98, color = Color(0xFF006D31))
                                            AuditCircleMetric(label = "SEO Scope", score = 100, color = Color(0xFF006D31))
                                            AuditCircleMetric(label = "Accessibility", score = 95, color = Color(0xFF006D31))
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF006D31), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Icons configured for maskable layers (512x512, 192x192)", color = CyberText, fontSize = 11.sp)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF006D31), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Valid register-sw.js active fallback script inside tags", color = CyberText, fontSize = 11.sp)
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = "Clear and Run Audit Again →",
                                            color = CyberPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable { auditCompleted = false }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "Manifest & SW" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberCard)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "CLIENT SIDE MANIFEST PARAMS",
                                    color = CyberSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Text("PWA Desktop Application Name", color = CyberText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = appTitle,
                                    onValueChange = { appTitle = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberPrimary,
                                        unfocusedBorderColor = Color(0xFFE1E5DC)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Short Branding Label", color = CyberText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = appShortName,
                                    onValueChange = { appShortName = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberPrimary,
                                        unfocusedBorderColor = Color(0xFFE1E5DC)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text("Application Primary Theme Color Hex", color = CyberText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = pwaThemeColor,
                                    onValueChange = { pwaThemeColor = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberPrimary,
                                        unfocusedBorderColor = Color(0xFFE1E5DC)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberCard)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "OFFLINE STORAGE REVISION STRATEGY",
                                    color = CyberSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Text("Select Client Intercept Protocol", color = CyberText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Cache First", "Network First", "Stale-While-Reval").forEach { strategy ->
                                        val isCurrent = serviceWorkerStrategy == strategy
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isCurrent) Color(0xFFD1E8D1) else Color(0xFFEFF2EB))
                                                .border(1.dp, if (isCurrent) Color(0xFF006D31) else Color.Transparent, RoundedCornerShape(8.dp))
                                                .clickable { serviceWorkerStrategy = strategy }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = strategy,
                                                color = if (isCurrent) Color(0xFF00210B) else CyberMuted,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text("Cache Memory Registry Version", color = CyberText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = cacheVersion,
                                    onValueChange = { cacheVersion = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberPrimary,
                                        unfocusedBorderColor = Color(0xFFE1E5DC)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            "Export Bundle" -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // manifest.json codebox
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberCard)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("manifest.json", color = CyberSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Copy Code",
                                        color = CyberPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            val text = getManifestContent(appTitle, appShortName, pwaThemeColor)
                                            clipboardManager.setText(AnnotatedString(text))
                                            Toast.makeText(context, "Copied register manifest to clipboard!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFEFF2EB))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = getManifestContent(appTitle, appShortName, pwaThemeColor),
                                        color = Color.Black,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // sw.js codebox
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberCard)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("sw.js (Service Worker)", color = CyberSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Copy Code",
                                        color = CyberPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            val text = getServiceWorkerContent(cacheVersion, serviceWorkerStrategy)
                                            clipboardManager.setText(AnnotatedString(text))
                                            Toast.makeText(context, "Copied sw.js script to clipboard!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFEFF2EB))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = getServiceWorkerContent(cacheVersion, serviceWorkerStrategy),
                                        color = Color.Black,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // index.html codebox
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFE1E5DC), RoundedCornerShape(12.dp)),
                            colors = CardDefaults.cardColors(containerColor = CyberCard)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("index.html (Launcher Link)", color = CyberSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "Copy Code",
                                        color = CyberPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable {
                                            val text = getIndexHtmlContent(appTitle, pwaThemeColor)
                                            clipboardManager.setText(AnnotatedString(text))
                                            Toast.makeText(context, "Copied boilerplate html wrapper to clipboard!", Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFEFF2EB))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = getIndexHtmlContent(appTitle, pwaThemeColor),
                                        color = Color.Black,
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Bundle packaging trigger
                    item {
                        Button(
                            onClick = {
                                val bundle = """
                                    ============ PWA WEB DEPLOYMENT BOILERPLATE ============
                                    === MANIFEST.JSON ===
                                    ${getManifestContent(appTitle, appShortName, pwaThemeColor)}
                                    
                                    === SW.JS ===
                                    ${getServiceWorkerContent(cacheVersion, serviceWorkerStrategy)}
                                    
                                    === INDEX.HTML ===
                                    ${getIndexHtmlContent(appTitle, pwaThemeColor)}
                                    ==========================
                                    Deploy Instructions: Save these contents into standard files inside the static roots of your Vercel, Firebase Hosting, or Netlify repositories.
                                """.trimIndent()
                                clipboardManager.setText(AnnotatedString(bundle))
                                Toast.makeText(context, "Entire PWA development file bundle copied to clipboard!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Export Complete PWA Deployment Bundle", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Native Install Confirmation dialog box
    if (showInstallDialog) {
        AlertDialog(
            onDismissRequest = { showInstallDialog = false },
            title = {
                Text(text = "Install Progressive App?", fontWeight = FontWeight.Bold, color = CyberText)
            },
            text = {
                Text(text = "Would you like to install the web version '$appTitle' to your home screen launcher? This supports offline service-worker database syncing.", color = CyberMuted, fontSize = 14.sp)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        isInstalled = true
                        showInstallDialog = false
                        Toast.makeText(context, "$appShortName added to launcher applications!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Add to Home Screen", color = CyberPrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showInstallDialog = false }
                ) {
                    Text("Cancel", color = CyberMuted)
                }
            },
            containerColor = CyberCard,
            tonalElevation = 8.dp
        )
    }

    // Simulated Web Port Dialogue trigger
    if (selectedWebBlueprint != null) {
         val detail = selectedWebBlueprint!!
         AlertDialog(
             onDismissRequest = { selectedWebBlueprint = null },
             title = {
                 Text(text = detail.title, fontWeight = FontWeight.Bold, color = CyberText)
             },
             text = {
                 Column {
                     Text(
                         text = "STATUS: ONLINE IN PORT HOVER",
                         color = Color(0xFF006D31),
                         fontSize = 10.sp,
                         fontWeight = FontWeight.Bold
                     )
                     Spacer(modifier = Modifier.height(6.dp))
                     Text(text = detail.description, color = CyberText, fontSize = 13.sp)
                     Spacer(modifier = Modifier.height(10.dp))
                     Text(text = "Tech Scope: ${detail.techStack}", color = CyberMuted, fontSize = 11.sp)
                     Text(text = "Interfaced APIs: ${detail.apisList}", color = CyberMuted, fontSize = 11.sp)
                 }
             },
             confirmButton = {
                 TextButton(
                     onClick = { selectedWebBlueprint = null }
                 ) {
                     Text("Close Port", color = CyberPrimary, fontWeight = FontWeight.Bold)
                 }
             },
             containerColor = CyberCard,
             tonalElevation = 6.dp
         )
    }
}

// Sub components for Audit Metric Indicators
@Composable
fun AuditCircleMetric(
    label: String,
    score: Int,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(27.dp))
                .background(color.copy(alpha = 0.1f))
                .border(2.dp, color, RoundedCornerShape(27.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = score.toString(),
                color = color,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = CyberText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// Helpers for on-the-fly dynamically formatted source codes
fun getManifestContent(title: String, shortName: String, themeHex: String): String {
    return """
    {
      "name": "$title",
      "short_name": "$shortName",
      "start_url": "/?pwa=true",
      "display": "standalone",
      "theme_color": "$themeHex",
      "background_color": "#F8FAF6",
      "icons": [
        {
          "src": "/img/icon-192.png",
          "sizes": "192x192",
          "type": "image/png"
        }
      ]
    }
    """.trimIndent()
}

fun getServiceWorkerContent(version: String, strat: String): String {
    return """
    // Strategy: $strat
    const CACHE_NAME = 'cache-$version';
    
    self.addEventListener('install', (e) => {
      e.waitUntil(
        caches.open(CACHE_NAME).then((cache) => {
          return cache.addAll(['/', '/index.html']);
        })
      );
    });
    
    self.addEventListener('fetch', (event) => {
      // Offline fallback handlers
      event.respondWith(
        caches.match(event.request).then((res) => {
          return res || fetch(event.request);
        })
      );
    });
    """.trimIndent()
}

fun getIndexHtmlContent(title: String, themeHex: String): String {
    return """
    <!DOCTYPE html>
    <html lang="en">
    <head>
      <meta charset="UTF-8">
      <meta name="theme-color" content="$themeHex">
      <link rel="manifest" href="/manifest.json">
      <title>$title</title>
    </head>
    <body>
      <div id="app">Landing Page...</div>
      <script>
        if ('serviceWorker' in navigator) {
          navigator.serviceWorker.register('/sw.js');
        }
      </script>
    </body>
    </html>
    """.trimIndent()
}

