package com.android.bookyourride.data.local

import android.content.Context
import androidx.room.Room
import com.android.bookyourride.data.local.dao.BookingDao
import com.android.bookyourride.data.local.dao.LocationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "book_your_ride_database"
        ).build()
    }

    @Provides
    fun provideLocationDao(appDatabase: AppDatabase): LocationDao {
        return appDatabase.locationDao()
    }

    @Provides
    fun provideBookingDao(appDatabase: AppDatabase): BookingDao {
        return appDatabase.bookingDao()
    }
}
