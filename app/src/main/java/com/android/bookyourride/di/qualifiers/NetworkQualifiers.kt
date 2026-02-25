package com.android.bookyourride.di.qualifiers

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MockClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AqiClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class GeocodingClient
