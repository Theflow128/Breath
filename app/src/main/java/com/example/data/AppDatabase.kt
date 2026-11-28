package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [BreathPreset::class], version = 3, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun presetDao(): PresetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE breathing_presets ADD COLUMN orderIndex INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE breathing_presets SET orderIndex = id - 1 WHERE orderIndex = 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE breathing_presets SET title = 'Квадратное дыхание' WHERE title = 'Квадратное дыхание (4-4-4-4)'")
                db.execSQL("UPDATE breathing_presets SET title = 'Расслабление' WHERE title = '4-7-8 Расслабление'")
                db.execSQL("UPDATE breathing_presets SET title = 'Успокаивающее' WHERE title = 'Успокаивающее 4-6'")
                db.execSQL("UPDATE breathing_presets SET title = 'Когерентное' WHERE title = 'Когерентное 5-5'")
                db.execSQL("UPDATE breathing_presets SET title = 'Энергизирующее' WHERE title = 'Энергизирующее 4-2-2-0'")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "breathing_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            db.execSQL("INSERT INTO breathing_presets (id, title, inhaleSec, holdInhaleSec, exhaleSec, holdExhaleSec, sessionMinutes, isDefault, orderIndex) VALUES (1, 'Квадратное дыхание', 4, 4, 4, 4, 5, 0, 0)")
                            db.execSQL("INSERT INTO breathing_presets (id, title, inhaleSec, holdInhaleSec, exhaleSec, holdExhaleSec, sessionMinutes, isDefault, orderIndex) VALUES (2, 'Расслабление', 4, 7, 8, 0, 5, 0, 1)")
                            db.execSQL("INSERT INTO breathing_presets (id, title, inhaleSec, holdInhaleSec, exhaleSec, holdExhaleSec, sessionMinutes, isDefault, orderIndex) VALUES (3, 'Успокаивающее', 4, 0, 6, 0, 10, 0, 2)")
                            db.execSQL("INSERT INTO breathing_presets (id, title, inhaleSec, holdInhaleSec, exhaleSec, holdExhaleSec, sessionMinutes, isDefault, orderIndex) VALUES (4, 'Когерентное', 5, 0, 5, 0, 10, 0, 3)")
                            db.execSQL("INSERT INTO breathing_presets (id, title, inhaleSec, holdInhaleSec, exhaleSec, holdExhaleSec, sessionMinutes, isDefault, orderIndex) VALUES (5, 'Энергизирующее', 4, 2, 2, 0, 3, 0, 4)")
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

