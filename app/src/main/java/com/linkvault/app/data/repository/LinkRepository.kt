package com.linkvault.app.data.repository

import androidx.room.withTransaction
import com.linkvault.app.data.database.LinkDatabase
import com.linkvault.app.data.entity.LinkEntity
import kotlinx.coroutines.flow.Flow

data class SaveResult(val added: Int, val duplicates: Int)

class LinkRepository(private val db: LinkDatabase) {

    private val dao = db.linkDao()

    /** All links, newest first. */
    val links: Flow<List<LinkEntity>> = dao.observeAll()

    /** Saves already-normalised URLs. Duplicates are skipped by the unique index. */
    suspend fun saveUrls(urls: List<String>): SaveResult {
        var added = 0
        var duplicates = 0
        val now = System.currentTimeMillis()
        db.withTransaction {
            for (url in urls) {
                val rowId = dao.insert(LinkEntity(url = url, createdAt = now))
                if (rowId == -1L) duplicates++ else added++
            }
        }
        return SaveResult(added, duplicates)
    }

    /** Oldest first - the order in which links were collected. */
    suspend fun chronological(): List<LinkEntity> = dao.getAllChronological()

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun deleteMany(ids: Collection<Long>) {
        // Chunk to stay below SQLite's bound-variable limit.
        db.withTransaction {
            ids.toList().chunked(500).forEach { dao.deleteByIds(it) }
        }
    }

    suspend fun clear() = dao.deleteAll()
}
