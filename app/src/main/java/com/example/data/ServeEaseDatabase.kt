package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ProviderProfileEntity::class,
        ServiceEntity::class,
        AvailabilitySlotEntity::class,
        BookingEntity::class,
        BookingStatusHistoryEntity::class,
        ReviewEntity::class,
        NotificationEntity::class,
        ComplaintEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ServeEaseDatabase : RoomDatabase() {
    abstract fun dao(): ServeEaseDao

    companion object {
        @Volatile
        private var INSTANCE: ServeEaseDatabase? = null

        fun getInstance(context: Context): ServeEaseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ServeEaseDatabase::class.java,
                    "serveease.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
