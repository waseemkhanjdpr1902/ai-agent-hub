package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPlanDao {
    @Query("SELECT * FROM user_plans WHERE id = 1 LIMIT 1")
    fun getUserPlan(): Flow<UserPlanEntity?>

    @Query("SELECT * FROM user_plans WHERE id = 1 LIMIT 1")
    suspend fun getUserPlanDirect(): UserPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePlan(plan: UserPlanEntity)
}

@Dao
interface ProjectItemDao {
    @Query("SELECT * FROM project_items ORDER BY timestamp DESC")
    fun getAllProjects(): Flow<List<ProjectItemEntity>>

    @Query("SELECT * FROM project_items WHERE id = :id LIMIT 1")
    fun getProjectById(id: String): Flow<ProjectItemEntity?>

    @Query("SELECT * FROM project_items WHERE id = :id LIMIT 1")
    suspend fun getProjectByIdDirect(id: String): ProjectItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectItemEntity>)

    @Query("UPDATE project_items SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmark(id: String, isBookmarked: Boolean)

    @Query("UPDATE project_items SET progressPercentage = :progress, stepCompletionJson = :stepJson WHERE id = :id")
    suspend fun updateProgress(id: String, progress: Int, stepJson: String)

    @Query("DELETE FROM project_items WHERE id = :id")
    suspend fun deleteProjectById(id: String)
}
