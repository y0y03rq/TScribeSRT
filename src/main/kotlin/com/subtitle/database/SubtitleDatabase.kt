package com.subtitle.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.subtitle.model.project.Project
import com.subtitle.model.subtitle.SubtitleItem

@Database(entities = [Project::class, SubtitleItem::class], version = 1, exportSchemas = false)
abstract class SubtitleDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun subtitleDao(): SubtitleDao

    companion object {
        @Volatile
        private var INSTANCE: SubtitleDatabase? = null

        fun getInstance(context: android.content.Context): SubtitleDatabase {
            return INSTANCE ?: synchronized(this) {
                val database = Room.databaseBuilder(
                    context.applicationContext,
                    SubtitleDatabase::class.java,
                    "subtitle-manager-db"
                ).build() ?: throw IllegalStateException("Cannot create database")
                INSTANCE = database
                database
            }
        }
    }
}
