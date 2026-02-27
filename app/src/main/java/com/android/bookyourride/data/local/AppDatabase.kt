package com.android.bookyourride.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.android.bookyourride.data.local.dao.BookingDao
import com.android.bookyourride.data.local.dao.LocationDao
import com.android.bookyourride.data.local.entity.BookingEntity
import com.android.bookyourride.data.local.entity.LocationEntity

@Database(entities = [LocationEntity::class, BookingEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao
    abstract fun bookingDao(): BookingDao
}
