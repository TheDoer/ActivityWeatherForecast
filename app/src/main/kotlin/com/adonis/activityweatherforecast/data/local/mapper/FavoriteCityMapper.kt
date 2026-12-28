package com.adonis.activityweatherforecast.data.local.mapper

import com.adonis.activityweatherforecast.data.local.entity.FavoriteCityEntity
import com.adonis.activityweatherforecast.domain.model.City

fun FavoriteCityEntity.toCity(): City = City(
    id = id,
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
)

fun City.toFavoriteCityEntity(): FavoriteCityEntity = FavoriteCityEntity(
    id = id,
    name = name,
    country = country,
    admin1 = admin1,
    latitude = latitude,
    longitude = longitude,
)
