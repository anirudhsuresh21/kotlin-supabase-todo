
package com.example.my_todo_app

import java.sql.Timestamp

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: String? = null,
    val title: String,
    val description: String? = null,
    val isDone: Boolean = false,
    val userId: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null
)