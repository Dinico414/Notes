package com.xenonware.notes.viewmodel.classes

import kotlinx.serialization.Serializable

@Serializable
data class Label(
    val id: String = "",
    val text: String = "",
    val createdAt: Long = UNKNOWN_TIMESTAMP
) {
    companion object {
        const val UNKNOWN_TIMESTAMP: Long = 0L
    }
}
