package com.northfield.mortiseid.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EstateWalkthroughEntity::class,
        FurniturePieceEntity::class,
        AiInspectionLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class MortiseDatabase : RoomDatabase() {
    abstract fun walkthroughDao(): EstateWalkthroughDao
    abstract fun pieceDao(): FurniturePieceDao
    abstract fun aiLogDao(): AiInspectionLogDao

    companion object {
        @Volatile
        private var instance: MortiseDatabase? = null

        fun getInstance(context: Context): MortiseDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MortiseDatabase::class.java,
                    "mortise_id.db",
                ).build().also { instance = it }
            }
        }
    }
}
