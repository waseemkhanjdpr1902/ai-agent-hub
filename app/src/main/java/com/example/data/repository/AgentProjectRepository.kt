package com.example.data.repository

import com.example.data.local.ProjectItemDao
import com.example.data.local.ProjectItemEntity
import com.example.data.local.UserPlanDao
import com.example.data.local.UserPlanEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class AgentProjectRepository(
    private val userPlanDao: UserPlanDao,
    private val projectItemDao: ProjectItemDao
) {
    val userPlan: Flow<UserPlanEntity?> = userPlanDao.getUserPlan()
    val allProjects: Flow<List<ProjectItemEntity>> = projectItemDao.getAllProjects()

    fun getProjectById(id: String): Flow<ProjectItemEntity?> {
        return projectItemDao.getProjectById(id)
    }

    suspend fun getProjectByIdDirect(id: String): ProjectItemEntity? {
        return projectItemDao.getProjectByIdDirect(id)
    }

    suspend fun toggleBookmark(id: String, isBookmarked: Boolean) {
        projectItemDao.updateBookmark(id, isBookmarked)
    }

    suspend fun updateProjectProgress(id: String, progress: Int, stepCompletionJson: String) {
        projectItemDao.updateProgress(id, progress, stepCompletionJson)
    }

    suspend fun insertProject(project: ProjectItemEntity) {
        projectItemDao.insertProject(project)
    }

    suspend fun deleteProjectById(id: String) {
        projectItemDao.deleteProjectById(id)
    }

    suspend fun getCurrentPlanDirect(): UserPlanEntity {
        var plan = userPlanDao.getUserPlanDirect()
        if (plan == null) {
            plan = UserPlanEntity()
            userPlanDao.insertOrUpdatePlan(plan)
        }
        return plan
    }

    suspend fun updateUserPlan(plan: String) {
        val current = getCurrentPlanDirect()
        val updated = current.copy(currentPlan = plan)
        userPlanDao.insertOrUpdatePlan(updated)
    }

    suspend fun incrementGenerationsUsed(): Boolean {
        val current = getCurrentPlanDirect()
        val now = System.currentTimeMillis()
        val lastDate = current.lastGenerationDate
        
        // Reset quota count daily
        val isNewDay = (now - lastDate) > 24 * 60 * 60 * 1000L
        val resetGenerations = if (isNewDay) 0 else current.generationsUsedToday

        // Free plan has a limit of 3 content generations per day
        if (current.currentPlan == "Free" && resetGenerations >= 3) {
            return false // Quota full!
        }

        val updated = current.copy(
            generationsUsedToday = resetGenerations + 1,
            lastGenerationDate = now
        )
        userPlanDao.insertOrUpdatePlan(updated)
        return true
    }

    suspend fun initializeSampleProjectsIfEmpty() {
        val existing = projectItemDao.getAllProjects().firstOrNull()
        if (existing.isNullOrEmpty()) {
            val samples = getSampleProjects()
            projectItemDao.insertProjects(samples)
        }
    }

    private fun getSampleProjects(): List<ProjectItemEntity> {
        return listOf(
            ProjectItemEntity(
                id = "customer_support_autobot",
                title = "Customer Support AutoBot",
                category = "Customer Support",
                difficulty = "Beginner",
                description = "An autonomous primary support agent that resolves FAQs, manages order returns via custom APIs, and escalates unresolved disputes directly to Slack support desks.",
                systemPrompt = "You are customer support agent level 2. Use orderTrackingAPI and returnValidatorAPI to process refund eligibility. Follow strict polite company policies. If critical sentiment analysis is active and negative, push detailed logs to Slack channels and prompt the user for secure handover details.",
                techStack = "LangChain, Python, FastAPI, Slack Webhooks, OpenAI GPT-4o",
                apisList = "Plaid API, Slack Conversations API, Stripe Refund API",
                workflowSteps = "Configure core customer profile routing models\nDevelop integration middleware with order databases\nImplement Stripe refund policy compliance checklists\nCompose Slack escalations webhook listeners\nRun automated multi-turn conversation scenarios (Robolectric)"
            ),
            ProjectItemEntity(
                id = "ai_sales_sdr",
                title = "AI SDR (Sales Development Agent)",
                category = "Sales",
                difficulty = "Advanced",
                description = "Autonomous outbound prospect researcher that digests LinkedIn profiles, dynamically forms hyper-personalized cold outreach emails, and coordinates directly with calendar links to hook leads.",
                systemPrompt = "Analyze user profiles for dynamic paint-points. Generate professional cold drafts addressing exact target goals. Never include generic greetings or false accomplishments. Strictly follow spam regulation compliance directives (CAN-SPAM).",
                techStack = "CrewAI, PyPDF, Gemini 3.5 Flash, Google Calendly API",
                apisList = "LinkedIn Scraper API, Gmail SMTP, Google Calendar Router",
                workflowSteps = "Construct input raw link analyzer interface\nWire LinkedIn data parser middleware with LLM context prompts\nAdd dynamic email validation schemas (CAN-SPAM compliance check)\nLink scheduled appointments hook with client calendar slots\nIntegrate performance logging and feedback loop dashboards"
            ),
            ProjectItemEntity(
                id = "code_guard_agent",
                title = "CodeGuard: PR Code Reviewer",
                category = "Development",
                difficulty = "Intermediate",
                description = "Automated code reviewer that hooks directly as a GitHub Action. Inspects newly declared PR diffs, conducts security vulnerability checks, checks complexity, and leaves precise inline remarks.",
                systemPrompt = "Review git unified diff code changes. Focus exclusively on performance hotspots, security pitfalls (SQLi, XSS), syntax clarity, and style. Structure feedback in bulleted markdown comments directly addressing the exact source lines.",
                techStack = "GitHub Probot SDK, Node.js/Kotlin, Gemini Pro, Docker",
                apisList = "GitHub REST API v3, SonarQube Analyzer, Gemini API Pro",
                workflowSteps = "Establish repository webhook payload listener server\nCreate git diff line-selector parser\nInject code lines with security prompts into Gemini API\nParse JSON comments into GitHub Pull Request Review structure\nShip deployment recipe as an automated GitHub Action container"
            ),
            ProjectItemEntity(
                id = "smart_wealth_planner",
                title = "Smart Wealth Planner",
                category = "Finance",
                difficulty = "Advanced",
                description = "Personal finance intelligence agent that consumes statements safely, categorizes transactional streams dynamically, and designs customized weekly budgets with investment insights.",
                systemPrompt = "Identify unusual leaks, recursive bills, and optimize savings schedules based on user retirement target date. Do not offer official financial brokerage. Frame recommendations visually.",
                techStack = "LlamaIndex, SQLite, Streamlit, Plaid Sandbox Core",
                apisList = "Plaid Core Integration API, Yahoo Finance API",
                workflowSteps = "Build secure visual CSV bank-statement uploader\nRun transaction tagging NLP processes\nCompose individual target balance mathematical vectors\nAdd real-time portfolio price widgets via stock feed APIs\nConfigure automated weekly budget PDF digest generators"
            ),
            ProjectItemEntity(
                id = "cosmic_itinerary_concierge",
                title = "Cosmic Travel Planner",
                category = "Hospitality",
                difficulty = "Beginner",
                description = "Live hospitality buddy that designs localized travels based on budget, real-time local weather alerts, local public transits, and tailored cultural activities.",
                systemPrompt = "Craft optimized geographic routes minimizing transit congestion. Align schedules exactly with live season details. Output formatted day-wise collapsible timetables.",
                techStack = "AutoGen framework, Python, OpenStreetMap, WeatherAPI",
                apisList = "Amadeus Flight Search API, OpenWeatherMap, Google Places Core",
                workflowSteps = "Construct localized user preference quiz fields\nRun parallel search requests for flight and resort listings\nRun live weather forecasts analysis\nProduce sequential route paths in GeoJSON files\nIntegrate dynamic travel updates notifications"
            ),
            ProjectItemEntity(
                id = "health_scribe",
                title = "HealthScribe AI",
                category = "Healthcare",
                difficulty = "Advanced",
                description = "Safe medical co-pilot that consumes speech recordings of clinical consults, builds detailed structured soap notes, lists ICD-10 keys, and details pharmacy prescriptions.",
                systemPrompt = "Strictly follow HIPAA privacy regulations. Remove all direct patient identifiers (PII/PHI) before routing logs to AI model. Categorize SOAP notes rigorously. Highlight critical health risks prominently.",
                techStack = "Whisper API, Ktor Core client, Gemini Pro (HIPAA isolated)",
                apisList = "OpenAI Audio Transcription, FHIR Clinical Endpoint, UMLS API",
                workflowSteps = "Draft high-fidelity audio record controls with wave animation\nImplement local PII scrubbers using strict regex heuristics\nDeploy transcription models utilizing OpenAI Whisper API\nConvert transcripts into SOAP medical files via structured prompts\nIntegrate FHIR medical records database pipeline"
            ),
            ProjectItemEntity(
                id = "viral_copywriter_bot",
                title = "Viral Copywriter & Trend Agent",
                category = "Marketing",
                difficulty = "Intermediate",
                description = "Monitors viral hashtags across TikTok & X, structures social calendar grids, generates copywriting captions, and triggers automated image creation.",
                systemPrompt = "Format output content for high engagement metrics. Inject clever industry hashtags, and specify optimal publication hours based on target timezones.",
                techStack = "Python/Kotlin, Gemini 3.5 Flash, Buffer SDK, DALL-E 3 API",
                apisList = "TikTok Trends API, X API v2 standard, Buffer API",
                workflowSteps = "Establish continuous scraping loops for global trending terms\nGenerate daily high-impact social slogans using Gemini Flash\nIntegrate DALL-E 3 to assemble corresponding graphic attachments\nWire Buffer API calendar scheduling and publishing relays\nDeploy analytics reporting graphs to illustrate visual reach"
            ),
            ProjectItemEntity(
                id = "devops_incident_commander",
                title = "DevOps Incident Commander",
                category = "DevOps",
                difficulty = "Advanced",
                description = "Watchdog that listens to system logs, parses CPU/memory spikes, triggers mitigation scripts, restarts containers, and publishes root-cause logs on Slack.",
                systemPrompt = "You are DevOps AI on-call engineer. Inspect system telemetry data. If CPU is above 90%, locate hot thread IDs, execute standard safe graceful restarts, and format Slack payload alerts.",
                techStack = "LangGraph, Python Script, Docker Engine SDK, Prometheus",
                apisList = "Prometheus Webhook, Docker Engine Local Socket API, Slack REST API",
                workflowSteps = "Connect local application with Prometheus live metrics endpoint\nDesign condition logic using LangGraph to trigger state repairs\nDevelop local docker container shell helper functions\nInject dynamic alert payloads into standard Slack webhook adapters\nIntegrate log explorer console to view incidents safely"
            ),
            ProjectItemEntity(
                id = "real_estate_underwriter",
                title = "Real Estate Deal Underwriter",
                category = "Real Estate",
                difficulty = "Intermediate",
                description = "Analyzes dynamic housing stats, gathers comparative local property valuations, constructs financial models, and creates ready-to-sign purchase letters.",
                systemPrompt = "Conduct strict ROI evaluation factoring in loan interests, tax scales, and repair budgets. Always flag deals with an annual cap rate below 6.5%. Output structured mortgage charts.",
                techStack = "CrewAI, Retool Engine, Google Sheets CRM API Client, Excel Sheets",
                apisList = "Zillow API, Google Sheets API, US Census Bureau API",
                workflowSteps = "Create form inputs capturing target home sale listing data\nForm CrewAI search instances to crawl local neighborhood sales\nBuild financial balance calculators tracking mortgage rates\nAssemble customized purchase letter templates with legal placeholders\nConstruct simple activity records database for all past submissions"
            ),
            ProjectItemEntity(
                id = "legal_doc_auditor",
                title = "LexGuard: Legal Contract Auditor",
                category = "Legal",
                difficulty = "Advanced",
                description = "Corporate contract scanner that analyzes drafts to identify liabilities, missing standard elements, SLA breaches, and recommends revisions.",
                systemPrompt = "Act as corporate compliance examiner. Cross-examine lease contracts against standard commercial laws. Highlight risky termination delays or extreme indemnity requests in bold red alerts.",
                techStack = "LlamaIndex, Python, PDFBox, Gemini Pro Enterprise Studio",
                apisList = "Google Cloud Storage API, Docusign API Endpoint, Gemini API Pro",
                workflowSteps = "Construct local secure PDF converter pipeline\nBuild recursive vector search embeddings utilizing LlamaIndex\nConfigure query prompts targeting regulatory liability clauses\nGenerate structured legal review summaries detailing revisions\nProvide interactive side-by-side compliance report widgets"
            )
        )
    }
}
