package com.subtitle.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.subtitle.data.local.dao.ProjectDao
import com.subtitle.data.local.dao.SubtitleDao
import com.subtitle.model.project.Project
import com.subtitle.model.subtitle.SubtitleItem

@Database(
    entities = [Project::class, SubtitleItem::class],
    version = 1,
    exportSchema = false
)
abstract class SubtitleDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun subtitleDao(): SubtitleDao

    companion object {
        @Volatile
        private var INSTANCE: SubtitleDatabase? = null

        fun getInstance(context: Context): SubtitleDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SubtitleDatabase::class.java,
                    "subtitle_manager.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
