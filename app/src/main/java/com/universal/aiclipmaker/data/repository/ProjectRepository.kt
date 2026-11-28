package com.universal.aiclipmaker.data.repository

import com.universal.aiclipmaker.data.local.ProjectDao
import com.universal.aiclipmaker.data.local.ProjectEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(
    private val projectDao: ProjectDao
) {
    val allProjects: Flow<List<ProjectEntity>> = projectDao.getAllProjects()

    fun searchProjects(query: String): Flow<List<ProjectEntity>> = projectDao.searchProjects(query)

    suspend fun getProject(id: Long): ProjectEntity? = projectDao.getProjectById(id)

    suspend fun saveProject(project: ProjectEntity): Long = projectDao.insertProject(project)

    suspend fun updateProject(project: ProjectEntity) = projectDao.updateProject(project)

    suspend fun deleteProject(project: ProjectEntity) = projectDao.deleteProject(project)

    suspend fun markExported(id: Long, path: String) = projectDao.updateExportPath(id, path)

    suspend fun markCloudSynced(id: Long, synced: Boolean) = projectDao.updateCloudSyncStatus(id, synced)
}
