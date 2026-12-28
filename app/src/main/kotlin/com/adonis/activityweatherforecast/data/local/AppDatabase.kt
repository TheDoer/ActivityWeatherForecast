package com.adonis.activityweatherforecast.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.adonis.activityweatherforecast.data.local.dao.FavoriteCityDao
import com.adonis.activityweatherforecast.data.local.entity.FavoriteCityEntity

@Database(
    entities = [FavoriteCityEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteCityDao(): FavoriteCityDao
}
