package com.ismartcoding.plain.models

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
enum class TransferDirection { SENT, RECEIVED }

@Serializable
data class Transfer(
    val id: String,
    val direction: TransferDirection,
    /** Empty when the files left through a share link. */
    val deviceName: String,
    val name: String,
    val fileCount: Int,
    val failedCount: Int,
    val sizeBytes: Long,
    val createdAt: Instant,
    val updatedAt: Instant,
)
