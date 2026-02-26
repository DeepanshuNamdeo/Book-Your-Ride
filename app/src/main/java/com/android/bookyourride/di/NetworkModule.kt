package com.android.bookyourride.di

import com.android.bookyourride.data.remote.aqi.AqiApiService
import com.android.bookyourride.data.remote.booking.BookingApiService
import com.android.bookyourride.data.remote.geocoding.GeocodingApiService
import com.android.bookyourride.di.network.MockInterceptor
import com.android.bookyourride.di.qualifiers.AqiClient
import com.android.bookyourride.di.qualifiers.Geolocation
import com.android.bookyourride.di.qualifiers.MockClient
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // General dependencies
    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideMockInterceptor(): MockInterceptor = MockInterceptor()

    // Mock API client
    @Provides
    @Singleton
    @MockClient
    fun provideMockOkHttpClient(mockInterceptor: MockInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(mockInterceptor)
            .build()
    }

    @Provides
    @Singleton
    @MockClient
    fun provideMockRetrofit(@MockClient okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://mock.api/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // AQI API client
    @Provides
    @Singleton
    @AqiClient
    fun provideAqiRetrofit(gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.waqi.info/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    @Geolocation
    fun provideGeocodingRetrofit(gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.bigdatacloud.net/data/")
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    // API Service providers
    @Provides
    @Singleton
    fun provideApiService(@MockClient retrofit: Retrofit): BookingApiService {
        return retrofit.create(BookingApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAqiApiService(@AqiClient retrofit: Retrofit): AqiApiService {
        return retrofit.create(AqiApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGeocodingApiService(@Geolocation retrofit: Retrofit): GeocodingApiService {
        return retrofit.create(GeocodingApiService::class.java)
    }
}
