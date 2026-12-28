package com.adonis.activityweatherforecast.data.di

import android.content.Context
import androidx.room.Room
import com.adonis.activityweatherforecast.data.local.AppDatabase
import com.adonis.activityweatherforecast.data.local.dao.FavoriteCityDao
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "activity_weather_forecast.db"
        ).build()

    @Provides
    @Singleton
    fun provideFavoriteCityDao(database: AppDatabase): FavoriteCityDao =
        database.favoriteCityDao()
}
