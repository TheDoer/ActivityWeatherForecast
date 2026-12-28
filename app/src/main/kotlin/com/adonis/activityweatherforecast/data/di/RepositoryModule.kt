package com.adonis.activityweatherforecast.data.di

import com.adonis.activityweatherforecast.data.repository.CityRepositoryImpl
import com.adonis.activityweatherforecast.data.repository.FavoritesRepositoryImpl
import com.adonis.activityweatherforecast.data.repository.ForecastRepositoryImpl
import com.adonis.activityweatherforecast.domain.repository.CityRepository
import com.adonis.activityweatherforecast.domain.repository.FavoritesRepository
import com.adonis.activityweatherforecast.domain.repository.ForecastRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCityRepository(impl: CityRepositoryImpl): CityRepository

    @Binds
    @Singleton
    abstract fun bindForecastRepository(impl: ForecastRepositoryImpl): ForecastRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository
}
