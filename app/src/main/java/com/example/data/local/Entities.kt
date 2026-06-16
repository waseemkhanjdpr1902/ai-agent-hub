package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_plans")
data class UserPlanEntity(
    @PrimaryKey val id: Int = 1,
    val currentPlan: String = "Free", // Free, Pro, Enterprise
    val generationsUsedToday: Int = 0,
    val lastGenerationDate: Long = 0L
)

@Entity(tableName = "project_items")
data class ProjectItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val difficulty: String, // Beginner, Intermediate, Advanced
    val description: String,
    val systemPrompt: String,
    val techStack: String, // Comma separated
    val apisList: String, // Comma separated
    val workflowSteps: String, // New-line separated
    val isBookmarked: Boolean = false,
    val isUserGenerated: Boolean = false,
    val progressPercentage: Int = 0,
    val stepCompletionJson: String = "{}", // Store completion status of each step as JSON
    val timestamp: Long = System.currentTimeMillis()
)
