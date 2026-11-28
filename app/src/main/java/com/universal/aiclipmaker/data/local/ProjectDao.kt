package com.universal.aiclipmaker.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getProjectById(id: Long): ProjectEntity?

    @Query("SELECT * FROM projects WHERE title LIKE '%' || :query || '%' ORDER BY updatedAt DESC")
    fun searchProjects(query: String): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: ProjectEntity): Long

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Query("UPDATE projects SET exportedPath = :path, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateExportPath(id: Long, path: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE projects SET isCloudSynced = :synced, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateCloudSyncStatus(id: Long, synced: Boolean, timestamp: Long = System.currentTimeMillis())
}
