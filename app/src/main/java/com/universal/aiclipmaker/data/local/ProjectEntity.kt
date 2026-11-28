package com.universal.aiclipmaker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val sourceUri: String,
    val exportedPath: String? = null,
    val thumbnailPath: String? = null,
    val durationMs: Long = 0L,
    val aspectRatio: String = "9:16",
    val category: String = "Short Clip",
    val isCloudSynced: Boolean = false,
    val isPublishedYouTube: Boolean = false,
    val isPublishedFacebook: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
