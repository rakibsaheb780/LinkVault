package com.linkvault.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.linkvault.app.data.entity.LinkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LinkDao {

    /** Newest first, used for display. */
    @Query("SELECT * FROM links ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<LinkEntity>>

    /** Oldest first (collection order), used for Copy / Export. */
    @Query("SELECT * FROM links ORDER BY createdAt ASC, id ASC")
    suspend fun getAllChronological(): List<LinkEntity>

    /** Returns the new row id, or -1 when the URL already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(link: LinkEntity): Long

    @Query("DELETE FROM links WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM links WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM links")
    suspend fun deleteAll()
}
