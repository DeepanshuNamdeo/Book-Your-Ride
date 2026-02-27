package com.android.bookyourride.di

import com.android.bookyourride.data.repository.booking.BookingRepository
import com.android.bookyourride.data.repository.booking.BookingRepositoryImpl
import com.android.bookyourride.data.repository.history.HistoryRepository
import com.android.bookyourride.data.repository.history.HistoryRepositoryImpl
import com.android.bookyourride.data.repository.location.LocationRepository
import com.android.bookyourride.data.repository.location.LocationRepositoryImpl
import com.android.bookyourride.data.repository.weather.WeatherRepository
import com.android.bookyourride.data.repository.weather.WeatherRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindBookingRepository(impl: BookingRepositoryImpl): BookingRepository

    @Binds
    abstract fun bindLocationRepository(impl: LocationRepositoryImpl): LocationRepository

    @Binds
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    abstract fun bindHistoryRepository(impl: HistoryRepositoryImpl): HistoryRepository
}
