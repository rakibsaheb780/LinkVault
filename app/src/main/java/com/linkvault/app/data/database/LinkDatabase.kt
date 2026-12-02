package com.linkvault.app.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.linkvault.app.data.dao.LinkDao
import com.linkvault.app.data.entity.LinkEntity

@Database(entities = [LinkEntity::class], version = 1, exportSchema = false)
abstract class LinkDatabase : RoomDatabase() {

    abstract fun linkDao(): LinkDao

    companion object {
        @Volatile
        private var instance: LinkDatabase? = null

        fun get(context: Context): LinkDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LinkDatabase::class.java,
                    "linkvault.db"
                ).build().also { instance = it }
            }
    }
}
