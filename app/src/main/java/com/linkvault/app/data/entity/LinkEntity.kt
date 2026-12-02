package com.linkvault.app.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** A single saved Facebook link. The URL column is unique to prevent duplicates. */
@Entity(
    tableName = "links",
    indices = [Index(value = ["url"], unique = true)]
)
data class LinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val url: String,
    val createdAt: Long
)
