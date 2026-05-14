package com.fitai.fitai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fitai.fitai.data.model.Workout


@Database(entities = [Workout::class], version = 1, exportSchema = false)
abstract class FitAIDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDao

    companion object {
        @Volatile
        private var INSTANCE: FitAIDatabase? = null

        fun getDatabase(context: Context): FitAIDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FitAIDatabase::class.java,
                    "fitai_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
