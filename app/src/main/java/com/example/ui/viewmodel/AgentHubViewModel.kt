package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.local.AppDatabase
import com.example.data.local.ProjectItemEntity
import com.example.data.local.UserPlanEntity
import com.example.data.repository.AgentProjectRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed interface GenerationUiState {
    object Idle : GenerationUiState
    object Loading : GenerationUiState
    data class Success(val project: ProjectItemEntity) : GenerationUiState
    data class Error(val message: String) : GenerationUiState
}

class AgentHubViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AgentProjectRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = AgentProjectRepository(db.userPlanDao(), db.projectItemDao())
        
        // Initialize sample projects and starting Free plan in DB
        viewModelScope.launch {
            repository.initializeSampleProjectsIfEmpty()
            repository.getCurrentPlanDirect() // Triggers creation of plan if missing
        }
    }

    // Observing plans and projects
    val userPlan: StateFlow<UserPlanEntity> = repository.userPlan
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPlanEntity()
        )

    val allProjects: StateFlow<List<ProjectItemEntity>> = repository.allProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtering states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Filtered projects flow
    val filteredProjects: StateFlow<List<ProjectItemEntity>> = combine(
        repository.allProjects,
        _searchQuery,
        _selectedCategory
    ) { projects, query, category ->
        projects.filter { project ->
            val matchesSearch = project.title.contains(query, ignoreCase = true) ||
                    project.description.contains(query, ignoreCase = true) ||
                    project.techStack.contains(query, ignoreCase = true)
            
            val matchesCategory = category == "All" || project.category.equals(category, ignoreCase = true)
            
            matchesSearch && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current detail screen selection target
    private val _selectedProjectId = MutableStateFlow<String?>(null)
    val selectedProject: StateFlow<ProjectItemEntity?> = _selectedProjectId
        .flatMapLatest { id ->
            if (id == null) flowOf(null)
            else repository.getProjectById(id)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Generation state
    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSelectedProject(id: String?) {
        _selectedProjectId.value = id
    }

    fun toggleBookmark(id: String, currentStatus: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(id, !currentStatus)
        }
    }

    fun upgradePlan(planName: String) {
        viewModelScope.launch {
            repository.updateUserPlan(planName)
        }
    }

    fun clearGenerationState() {
        _generationState.value = GenerationUiState.Idle
    }

    fun deleteGeneratedProject(id: String) {
        viewModelScope.launch {
            repository.deleteProjectById(id)
            if (_selectedProjectId.value == id) {
                _selectedProjectId.value = null
            }
        }
    }

    fun generateCustomBlueprint(prompt: String) {
        if (prompt.trim().isEmpty()) return

        viewModelScope.launch {
            _generationState.value = GenerationUiState.Loading
            
            // Check quota restrictions
            val quotaAllowed = repository.incrementGenerationsUsed()
            if (!quotaAllowed) {
                _generationState.value = GenerationUiState.Error(
                    "Daily Quota Exceeded! Free users are capped at 3 daily generations. Please upgrade to Pro in the Subscription Tab to unlock unlimited custom Agent blueprints!"
                )
                return@launch
            }

            val generated = GeminiClient.generateCustomAgent(prompt)
            if (generated != null) {
                repository.insertProject(generated)
                _generationState.value = GenerationUiState.Success(generated)
            } else {
                _generationState.value = GenerationUiState.Error("An error occurred during blueprint generation. Please try again.")
            }
        }
    }

    fun toggleStepCompleted(projectId: String, stepIndex: Int) {
        viewModelScope.launch {
            val project = repository.getProjectByIdDirect(projectId) ?: return@launch
            val currentJsonStr = project.stepCompletionJson
            val json = try {
                JSONObject(currentJsonStr)
            } catch (e: Exception) {
                JSONObject()
            }

            val stepKey = "step_$stepIndex"
            val currentVal = json.optBoolean(stepKey, false)
            json.put(stepKey, !currentVal)

            // Calculate progress percentage
            val stepsList = project.workflowSteps.split("\n")
            val totalSteps = stepsList.size.coerceAtLeast(1)
            var completedCount = 0
            for (i in 0 until totalSteps) {
                if (json.optBoolean("step_$i", false)) {
                    completedCount++
                }
            }
            val progress = ((completedCount.toFloat() / totalSteps.toFloat()) * 100).toInt()

            repository.updateProjectProgress(projectId, progress, json.toString())
        }
    }

    // Live prompt refinement processing states
    private val _isRefining = MutableStateFlow(false)
    val isRefining: StateFlow<Boolean> = _isRefining.asStateFlow()

    fun refineProject(id: String, actionType: String, onCompleted: (String) -> Unit = {}) {
        viewModelScope.launch {
            _isRefining.value = true
            delay(1200) // Beautiful cinematic simulation delay for processing NLP parameters
            val project = repository.getProjectByIdDirect(id)
            if (project != null) {
                val updated = when (actionType) {
                    "Improve" -> {
                        project.copy(
                            description = project.description.trim() + " Highly detailed integration parameters mapped in core memory layers.",
                            systemPrompt = project.systemPrompt.trim() + "\n\n# METADATA ENHANCEMENTS AND RIGOROUS STANDARDS:\n- Strictly inspect incoming message context vectors.\n- Reject empty requests with secure error code schema.\n- Keep conversation memory logs encrypted.",
                            techStack = project.techStack.trim() + ", Redis Cache, Prometheus Sentinel",
                            apisList = project.apisList.trim() + ", Auth0, OpenTelemetry"
                        )
                    }
                    "Shorter" -> {
                        val firstSentence = project.description.split(".").firstOrNull() ?: project.description
                        val shortPrompt = project.systemPrompt.split("\n").take(3).joinToString("\n") { it }
                        project.copy(
                            description = "$firstSentence. (Brief Edition).",
                            systemPrompt = if (shortPrompt.isNotEmpty()) shortPrompt else "Be concise, secure, and fast in all processing actions."
                        )
                    }
                    "Professional" -> {
                        project.copy(
                            title = project.title.replace("Agent", "Enterprise Intelligence").replace("Bot", "System Core"),
                            description = "Enterprise-grade secure deployment blueprint engineered for strict regulatory compliance, low latency, and high scalability across Kubernetes clouds.",
                            systemPrompt = "ROLE: Senior Enterprise Systems Automation Analyst.\nINSTRUCTIONS: Execute zero-trust security audits on all payload states. Adhere strictly to dynamic validation schemas and enforce strict CORS policies.",
                            difficulty = "Advanced"
                        )
                    }
                    "Regenerate" -> {
                        // Dynamically swap and inject structural variables
                        val currentTS = System.currentTimeMillis()
                        project.copy(
                            description = "Regenerated blueprint version v2.$currentTS. Refined integration mappings optimized for modern serverless architectures.",
                            systemPrompt = project.systemPrompt.trim() + "\n- Ensure concurrent safety with thread locks if needed.\n- Process structured outputs.",
                            progressPercentage = 0,
                            stepCompletionJson = "{}"
                        )
                    }
                    else -> project
                }
                repository.insertProject(updated)
                // Force a detail recheck by resetting current selected ID
                _selectedProjectId.value = id
                onCompleted("Applied ${actionType.uppercase()} optimization!")
            }
            _isRefining.value = false
        }
    }
}
